# 当前 OpenHands Agent 架构

当前错误分类与验证工具已接入 initial/repair worker，详见
[Workflow 与 Agent 错误分类架构](jev_failure_classification.md)。以下默认工具集
描述为历史快照；当前还注册 `validate_and_classify_tests`。

此文保留原 `baseline` / `cogpath` 接入的架构快照。新增方案已命名为
**ABWS（Adaptive Backward Slicing）**，当前控制器及 `--workflow abws`
工具接入请阅读 [ABWS 架构](abws_architecture.md)。以下“没有接入切片器”等
描述仅适用于原两种 workflow。ABWS repair 已修正 workflow 标签继承。

本文记录 CogPath 项目中已经实现的 OpenHands 测试生成适配器，依据
`evaluation/agent_baselines/openhands_runner.py` 和
`evaluation/agent_baselines/openhands_sdk_worker.py`，整理日期为 2026-10-10。
本文是源码架构说明，没有运行实验或重新验证历史覆盖率数据。

## 1. 定位与边界

当前系统是一个**面向单个 Java 类的 Agent 测试生成原型**：宿主 runner
复制 Maven 项目，容器中的 OpenHands Agent 探索代码、生成测试并执行修复，
随后宿主 runner 独立执行 Maven 并提取 JaCoCo/Surefire 指标。

- 一个 worker 创建一个 `get_default_cli_agent(llm)` 和一个 `Conversation`。
- `baseline` 与 `cogpath` 使用同一个 Agent 实现，区别在任务提示。
- BRG、BS 是 `cogpath` 提示中的推理阶段，当前没有独立的 BRG/BS Agent。
- 当前没有调用原版 CogPath 的 CFG 枚举、路径选择、constraint solver 或
  backward slicer；不能将这个原型视为论文算法的完整 Agent 化实现。
- worker 使用字符串工作区路径创建本地 SDK 会话；Docker 由宿主 runner
  启动。当前没有使用 Agent Server、RemoteConversation 或 DockerWorkspace。
- 适配器没有数据集批量循环，也未接入 130 类的 manifest 实验流程。

## 2. 组件与部署

```mermaid
flowchart TB
    Input[项目 / 目标类 / 模型 profile / workflow] --> Runner
    subgraph Host[宿主机]
        Runner[openhands_runner.py]
        Index[类源码映射 JSON]
        Original[原始 Defects4J 项目]
        Artifacts[运行目录与项目副本]
        Final[最终 Maven 测量]
        Metrics[JaCoCo / Surefire 指标与 run.json]
        Runner --> Index
        Original -->|复制| Artifacts
        Runner --> Final
        Final --> Metrics
    end
    subgraph Container[一次性 Java 8 Maven 容器]
        Worker[openhands_sdk_worker.py]
        Conversation[本地 Conversation]
        Agent[默认 OpenHands CLI Agent]
        Tools[终端 / 文件编辑 / 任务跟踪等默认工具]
        Project[/workspace 项目副本]
        Worker --> Conversation
        Conversation --> Agent
        Agent --> Tools
        Tools --> Project
    end
    Runner -->|docker run| Worker
    Artifacts -->|bind mount| Project
    Agent --> LLM[SDK LLM 客户端]
    LLM --> Proxy[LiteLLM Proxy 或 profile 指定端点]
    Proxy --> Provider[模型服务]
    Conversation --> Events[事件 JSONL / 会话 state / SDK summary]
    Events --> Artifacts
    Project -->|宿主机读取同一副本| Final
```

| 组件 | 实现位置 | 职责 |
| --- | --- | --- |
| 单类 runner | [openhands_runner.py](../evaluation/agent_baselines/openhands_runner.py) | 路径解析、项目复制、任务构造、容器启动、超时、最终测量、结果汇总 |
| SDK worker | [openhands_sdk_worker.py](../evaluation/agent_baselines/openhands_sdk_worker.py) | 模型配置、创建 Agent/Conversation、事件记录、会话执行与状态摘要 |
| 类映射 | `evaluation/defects4j-codefiles/<project>-codefiles.json` | 在 exact/fuzzy/no-test 三组映射中查找目标类 |
| 模型配置 | `src/cogpath/model_profiles.ini` 与本地覆盖文件 | 提供模型 ID、端点、凭据来源及 LiteLLM 参数 |
| Proxy 部署 | [ops/litellm-proxy/](../ops/litellm-proxy/) | 模型请求路由与集中用量记录 |
| Maven 项目副本 | `<run-dir>/workspace/` | Agent 编辑与执行的项目，也是最终测量对象 |

工具集合由外部 OpenHands CLI 的 `get_default_cli_agent` 决定，项目 worker
没有显式注册自己的工具。具体工具和默认提示会随安装版本变化，不能仅凭
本文认定工具集合已固定。

## 3. 初始运行流程

1. `_find_class` 从项目源码映射 JSON 定位类；当前 runner 不读取
   `evaluation/data/class_list.csv`。
2. `_subject_paths` 定位项目、源码和测试文件，处理 Gson/JXPath 的布局例外。
3. 复制项目到独立 `workspace/`，忽略 `.git`、`target`、编译产物等。
4. 写入 `task.md`。`--prepare-only` 到这里写出 `run.json` 并退出，不调用模型。
5. 解析模型 profile，生成不含 `api_key` 字段的 `model-profile.json`，
   并复制 worker 脚本到运行目录。
6. 启动 Maven/Java 8 容器，worker 创建 `LLM`、默认 CLI Agent 和 Conversation。
7. `conversation.send_message(task)` 后调用 `conversation.run()`。
   Agent 根据反馈自主选择读文件、编辑测试和执行命令。
8. Agent 退出或超时后，宿主机在同一项目副本中执行
   `mvn clean package -Dtest=<Class>Test`。
9. 提取目标类的 JaCoCo 行/分支计数与 Surefire 测试结果，写入 `run.json`。

## 4. 两种 workflow

| workflow | 提示要求 | 实现约束 |
| --- | --- | --- |
| `baseline`（默认） | 检查目标类及相关 API，生成 JUnit 4 测试，执行 Maven，依据覆盖和失败反馈改进 | 流程由 Agent 自主决定 |
| `cogpath` | 记录分支条件与对象状态，追踪相关字段/构造器/辅助调用，生成、执行、修复并保留测量证据 | 通过任务提示引导，没有外部状态机保证各阶段执行 |

`cogpath` 还要求首次生成前最多检查三个直接相关项目文件，并禁止全库搜索、
依赖缓存探索及独立依赖解析命令。这些是提示约束，当前代码没有逐项校验。
只修改目标测试、保持生产源码和构建文件不变，也主要依赖提示；项目副本
以可写方式挂载，没有实现只允许编辑目标文件的硬性访问控制。

原版 CogPath 的覆盖停滞计数、`beta=0.6` 的 BS 触发规则、路径访问历史以及
行覆盖率停止目标没有接入这个 worker。不能把 OpenHands 的 iteration
直接对应到 CogPath 一轮“生成—验证—修复—覆盖更新”。

## 5. 隔离、模型调用与环境依赖

默认镜像是 `maven:3.9.9-eclipse-temurin-8`。容器以宿主 UID/GID 运行，
不挂载原始 subject 或宿主 Maven 缓存；挂载关系如下：

| 宿主资源 | 容器位置 | 权限 |
| --- | --- | --- |
| 项目副本 | `/workspace` | 可写 |
| 本次运行目录 | `/run-data` | 可写，包含日志、配置和 worker |
| OpenHands Python 环境与 Python runtime | 对应宿主绝对路径 | 只读 |

当前实现使用 Python 3.12 的 site-packages 路径，依赖宿主独立的 OpenHands
安装。它并非一个已经打包所有 Python 依赖的自包含镜像。

runner 通过容器环境传递 `LLM_API_KEY`。worker 创建 LLM 客户端后，从自身
环境移除 `LLM_API_KEY` 与 `DEEPSEEK_API_KEY`，使后续 shell 工具不继承这两个
变量。该措施不等于进程级秘密隔离，也不保证日志中所有内容均已脱敏。

对 `litellm_proxy/` 模型，runner 将端点改为
`http://host.docker.internal:4000`，使用 `cogpath-litellm-proxy` 网络和固定
`172.20.0.1` host 映射。worker 给 Proxy 请求添加 study、variant、model、
run、project、class、component 标签。其他模型使用 profile 指定端点。

**最终 Maven 在宿主机执行**，不在前述容器内，因此需要宿主 Maven/JDK；
Agent 内部与最终测量的 Java/Maven 环境未由 runner 保证一致。

## 6. 预算、退出与测量语义

当前 runner 默认值：SDK iteration 上限 24、Agent 超时 600 秒、最终 Maven
超时 900 秒。worker 自身参数默认 iteration 为 12，但 runner 会传入自己的
值。当前没有 runner 层面的 token 或费用硬上限。

- Agent 超时后，runner 强制移除本次容器，继续尝试最终 Maven 测量。
- worker 正常结束时保存 execution status 和 SDK stats；状态含 `FINISHED`
  返回 0，否则返回 1。异常或中途终止可能没有 summary。
- runner 返回 0 要求 Agent 和最终 Maven 的退出码均为 0。
- 初始运行的 `status=completed` 表示汇总流程到达末尾，不能单独解释为成功。
- Maven 通过、Agent 完成、测试有效性和覆盖率是分别记录的结果。

覆盖解析按 JaCoCo CSV 的 `CLASS == class_name` 筛选并累加计数，没有使用
包名消除同名类歧义。Surefire 解析匹配测试类名，记录 tests/failures/errors/
skipped。最终 Maven 失败时，现有报告也可能被解析；解释指标时必须同时检查
Maven 退出码、报告是否存在和来源，不能将数值单独视为成功证据。

## 7. 运行产物与 repair

默认初始运行目录：

```text
evaluation/result-files/openhands/<project>/<class>/<UTC timestamp>/
├── workspace/                   # 项目副本、测试及 Maven 产物
├── task.md                      # 实际发送的任务
├── model-profile.json           # 模型配置，不写入 api_key 字段
├── openhands_sdk_worker.py      # 本次 worker 快照
├── openhands.jsonl              # callback 逐条记录的 SDK 事件
├── state/                       # SDK 持久化会话数据
├── openhands-summary.json       # 会话状态与 SDK stats
├── agent-worker.log
├── agent-worker.stderr.log
├── final-maven.log
├── run.json                     # 配置、退出码、用量与测量结果
└── repairs/<UTC timestamp>/     # 后续 repair 的独立记录
```

部分文件只在对应阶段正常执行后存在。SDK 用量摘要从
`usage_to_metrics["openhands-agent"]` 提取，Proxy 的集中用量记录是另一个
记录来源；当前 runner 没有在这里合并 Proxy 数据库结果。

`--repair-run-dir` 校验原运行的项目、类和模型 profile，复用原始
`workspace/`，但在 `repairs/` 下生成新任务、事件文件与会话 state。
**这是基于现有文件的新会话，不是恢复旧 Conversation。**

repair 提示要求保留通过测试，删除或局部修正失败测试，不新增测试。
它面向有效性修复，不是新一轮覆盖探索。结束后更新初始 `run.json` 的
repair 历史与最新指标，保留 initial metrics/usage。项目文件会继续变化，
当前没有为每次 repair 保存独立项目快照。

repair 的提示分支取决于原运行的 `workflow`，但新记录及 Proxy 标签使用
本次命令的 `--workflow` 参数。修复 cogpath 运行时应显式传入
`--workflow cogpath`，避免默认 baseline 标签与实际提示不一致。

## 8. 与论文方法的对应及后续接口

| 论文机制 | 当前 Agent 原型 | 后续可接入接口（尚未实现） |
| --- | --- | --- |
| CFG 与未覆盖路径选择 | Agent 阅读源码与覆盖报告 | 返回目标路径、谓词、源码位置的分析工具 |
| Branch Reachability Guidance | 提示要求 Agent 推理输入、状态与调用顺序 | 包装现有 solver，返回路径绑定的条件提示 |
| 覆盖停滞后 Backward Slicing | 提示要求追踪相关依赖，没有停滞触发器 | 控制器判断停滞，调用 slicer 返回相关上下文 |
| 生成与执行反馈修复 | Agent 使用编辑和终端工具 | 明确测试执行、诊断与覆盖结果 Schema |
| 覆盖目标与停止条件 | SDK iteration 与墙钟超时 | 外层控制器管理覆盖、路径历史与模型预算 |

建议保持 Python 分析模块与外层实验控制器，将上述分析封装成 OpenHands
自定义工具或阶段输入。控制器负责需要强制执行的 BRG/BS 策略，Agent 负责
项目探索、测试编辑及执行反馈处理。该方案是设计建议，不是当前实现事实。

## 9. 阅读入口

- [单类适配器使用说明](../evaluation/agent_baselines/README.md)
- [项目 OpenHands 原型说明](../README.md#openhands-agent-prototype)
- [原版 CogPath 主循环](../src/cogpath/cogpath.py)
- [原版提示与路径选择](../src/cogpath/prompt_builder.py)
- [OpenHands SDK 架构](https://docs.openhands.dev/sdk/arch/overview)
- [Conversation 架构](https://docs.openhands.dev/sdk/arch/conversation)
- [自定义工具系统](https://docs.openhands.dev/sdk/arch/tool-system)

外部文档对应查询时的官方主干。当前 runner 未记录 OpenHands SDK/CLI 的
精确版本；进行可复现实验前，需要固定并记录版本、默认工具与提示、模型
参数、运行环境、修复预算和最终测量环境。
