# Evidence Graph 多 Agent 闭环原型

实现日期：2026-10-26。本说明记录当前可运行原型及边界。
[设计方案](evidence_multi_agent_design.md) 描述更完整的研究计划；其中完整语义审查、
所有实验消融与生产缺陷修复仍待开发。本次没有模型效果或覆盖率提升的实验结果。

## 当前架构

`--agent-architecture multi --evidence-mode gate` 创建三个真实的 OpenHands SDK
Agent/Conversation：`analyst`、`implementer`、`challenger`。每个角色具有独立系统
提示、会话 ID、事件与持久化目录；第一版使用相同基础模型。

| 角色/组件 | 当前职责与权限 |
| --- | --- |
| analyst | 实际读取源码/文档；提交冻结的关键断言义务；诊断失败；将义务映射到实际 AST 断言 |
| implementer | 正式候选测试的唯一 Agent 编辑者；按诊断或断言缺口执行一次受限编辑 |
| challenger | 提交针对某项义务的局部源码变异提案；不能自行声明观测或编辑正式源码 |
| 控制器 | 确定下一角色，执行验证和挑战，检查版本与预算，决定结束 |
| 工具 | 固定 Maven 命令、Java AST 解析、受限编辑、探针和隔离副本执行、原始产物保存 |

角色通过 `collaboration` 工具提交结构化结果。任务完成后会话自动暂停；没有通用
终端、其他文件编辑器或内建 finish 工具。工具执行器检查当前角色、任务阶段和
版本；角色不能通过口头同意绕过验证。各角色仍共享部分证据和模型知识，并不
保证错误相互独立。

实现入口：

- [协作状态与义务](../src/cogpath/multi_agent.py)。
- [Java 断言 AST 分析](../src/cogpath/assertion_analysis.py)。
- [SDK 会话与执行控制器](../evaluation/agent_baselines/multi_agent_worker.py)。
- [显式加载的角色提示](../evaluation/agent_baselines/multi_agent_prompts.py)。

提示由 worker 显式加载并记录 SHA-256，不经过原 CogPath TOML allow-list。
默认 `--agent-architecture single` 保留原来的单 Agent 路径。

## 当前闭环

1. analyst 提交 1–8 个关键义务：前提、动作、预期关系、依据 ID 和精确引用。
2. implementer 创建初始测试；已有非空测试先由控制器验证。
3. 每次成功编辑之后，控制器运行固定 Maven 验证。失败进入诊断—修复链；
   环境与超时问题保留阻塞，不据此修改 expected。
4. 测试通过后，analyst 将义务映射到 AST 中真实存在的断言；缺失映射触发实现任务。
5. 没有当前挑战结果的义务交给 challenger。控制器在隔离副本中执行其提案。
6. 若变异仍通过测试，记录 `blind_spot`（该变异未被发现），向 implementer 派发
   定向任务。新版本重新验证、重新映射后，自动重跑同一挑战。
7. 当前版本的所有关键义务均满足已实现规则后，worker 才报告 completed。
   宿主仍独立运行最终 Maven，并重新检查图和协作状态。

正式候选验证后，控制器还读取新鲜且类别无歧义的 JaCoCo CSV，将行/分支计数、
执行 ID 与报告哈希保存为 coverage 节点，供后续角色分析。缺失、过期、失败执行
或歧义报告单独标记，不伪造覆盖数。当前没有新增覆盖率阈值或完成所有分支的
停止规则；completed 表示选定断言义务的操作条件满足，不表示最大覆盖率。

`blind_spot` 是对指定变异的漏检观测，不能单独证明变异非等价或测试语义错误。
行为解释仍由 Agent 提出，原始观测由执行工具提供。

### 依据与断言检查

义务集合接受后不能被删除或降级。每个依据 ID 必须指向当前文件的实际读取结果，
引用文本必须存在。`documented` 要求引用文档文件或 JavaDoc 注释；直接从实现
推导的关系标记为 `source_inference`，当前策略会以 specification_unresolved
结束，不把它自动升级为规范。

AST 解析使用 javalang 0.13.0，支持范围是其 Java 8 语法和原型识别的 JUnit
独立断言语句。支持常见 `assertEquals/assertTrue/assertFalse/assertThrows` 等，
记录测试方法、行区间、源码偏移和测试内容哈希。忽略注释/字符串里的伪断言，
拒绝识别到的常量断言、自比较和堆栈行号无法区分的重叠断言映射。

对较新 Java 语法、fluent assertion、动态测试、复杂自定义断言等没有静默回退到
字符串匹配的完成路径。不支持的语法或没有可用映射时会保留不足/错误结果。
前提满足、目标调用与断言的语义关系目前仍需模型解释与独立审查，未被自动证明。
JavaDoc 的存在和精确引用也不保证对其解释正确。

### 隔离挑战

challenger 提供 `obligation_id/old_text/new_text/rationale`。变异仅能替换已配置
目标生产 Java 文件内唯一匹配的片段；纯注释/空白变更会被拒绝。没有允许 Agent
任意指定命令或改写正式生产文件的入口。

执行器复制工作模块，在副本中给目标断言语句包裹一个 Java block 并添加唯一
stderr 标记，保持其条件执行结构和原有源码行号，然后运行：

1. **未变异的探针基线**：必须实际通过并观察到标记，确认断言在该执行中到达。
2. **变异执行**：应用源码替换后执行相同测试和探针。

只有当前目标测试方法产生 AssertionError 类失败，且堆栈行号对应目标断言，
才计为 `detected`。单纯编译失败、运行异常、超时、skipped 或未观察到探针均为
`inconclusive`。基线通过、变异通过且探针到达时记录 `blind_spot`。

Maven 可能把标记收进 Surefire XML，执行器同时读取匹配且新鲜的 XML；这些
报告会被复制到隔离工作区之外，与完整命令输出一起记录哈希。缺失或被篡改的
挑战产物不能支持最终完成检查。

## 运行入口与预算

先在独立 Python 3.12+ OpenHands 环境中安装显式依赖：

```bash
cd CogPath
uv pip install --python /path/to/openhands-env/bin/python \
  -r evaluation/agent_baselines/requirements-multi-agent.txt
```

配置 [evidence_multi_agent.json](../evaluation/experiments/studies/evidence_multi_agent.json)
提供 `single_gate` 和 `multi_adaptive` 两个实施预览变体。它们的结束义务不同，
不能作为已控制所有变量的角色/图结构消融，也没有实现设计中的全部五组实验。

只解析配置，不调用模型：

```bash
python evaluation/agent_baselines/evidence_study.py \
  --study evaluation/experiments/studies/evidence_multi_agent.json \
  --variant multi_adaptive --resolve-only
```

仅准备一个真实项目工作区，不需要模型凭据、SDK、Docker 或 Maven：

```bash
python evaluation/agent_baselines/evidence_study.py \
  --study evaluation/experiments/studies/evidence_multi_agent.json \
  --variant multi_adaptive --project JacksonXml-5f --class StaxUtil \
  --prepare-only --run-dir /tmp/cogpath-multi-agent-prepare
```

运行目录必须不存在。准备模式写入任务、图基线、解析后的 study 和
`multi-agent-config.json`，不创建 Agent 会话或运行挑战。

实际运行会调用模型和 Maven，需要原 runner 的模型 profile、容器与项目构建环境：

```bash
python evaluation/agent_baselines/evidence_study.py \
  --study evaluation/experiments/studies/evidence_multi_agent.json \
  --variant multi_adaptive --project JacksonXml-5f --class StaxUtil \
  --model-profile deepseek-v4.1-flash \
  --openhands-python /path/to/openhands-env/bin/python
```

也可直接使用 runner 的 `--agent-architecture multi --evidence-mode gate`。
当前仅支持 rules 分类和 baseline/cogpath workflow，ABWS/Jev 组合会明确拒绝，
避免其额外模型调用落到未计量的路径。

`--max-iterations` 在多 Agent 模式下是所有角色共享的逻辑 LLM completion 上限，
默认 study 为 24，不是每个角色各 24 轮。角色 SDK 客户端关闭自动重试，费用和
token 按角色分别保存并汇总；不可用的用量不伪造为测量结果。

`--collaboration-max-validations` 默认 12，包含正式候选和挑战基线/变异的 worker
内构建调用；`--collaboration-max-challenges` 默认 3。worker 的总时间包含角色、
验证和挑战，其构建超时按剩余时间收紧。宿主最终验证是单独固定的阶段，继续
受 `--maven-timeout-seconds` 控制，不包含在 worker 的 12 次/600 秒预算中。

## 产物与续跑

```text
<run-dir>/
  multi-agent-config.json
  multi-agent-summary.json       # 状态、总/分角色调用、预算、当前检查、提示哈希
  tasks.jsonl                    # 已派发任务与结构化结果
  assertions.json                # 义务和各版本 AST 映射审查
  agents/<role>/events.jsonl
  agents/<role>/state/
  challenges/<id>/workspace/      # 探针与变异副本
  challenges/<id>/baseline/       # 原始输出、保存的报告与局部证据图
  challenges/<id>/mutant/
  evidence-graph.json             # collaboration 扩展及关联节点
  openhands.jsonl                 # 带角色来源的合并事件
  openhands-summary.json
  run.json                       # 独立最终验证与协作检查
```

图的基础 schema 保持兼容，新增 `collaboration.schema_version=1` 扩展。
当前直接存储断言义务，没有单独实现设计中的全部 intent/observation 节点与多维状态。

`--repair-run-dir` 继承原架构、证据策略和挑战预算配置。沿用前次图与原始挑战
产物，历史挑战 workspace 不重复复制；新 worker 创建新的角色会话和本次预算。
它不是恢复三个角色的旧 Conversation。旧版本审查和挑战不能授权新版本完成。

completed 需要当前执行通过、冻结义务有文档依据、当前 AST 映射齐全、每项有
当前版本且产物完整的 detected 挑战。其他结果包括 budget_exhausted、
specification_unresolved、insufficient_evidence、environment_blocked、error。
宿主还要求 worker 正常完成与独立最终检查通过，不会仅凭 Maven 退出 0 接受任务。

这些是操作规则。没有实现 Java 语义级断言强度守卫、通用前提/数据流证明、
等价变异体证明或生产代码修复。不能据此声称根因正确或测试 oracle 语义正确。
未变异探针运行通过也不是对所有输入的插桩语义等价证明。

## 本次验证与尚未执行的工作

在 `CogPath/` 下，实际使用临时 SDK 环境进行离线检查：

```bash
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-evidence-sdk/bin/python \
  evaluation/agent_baselines/multi_agent_selftest.py
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  evaluation/agent_baselines/multi_agent_runner_selftest.py
```

以上分别通过 8 项检查，以及 7 项 runner 检查（其中 3 项新增、4 项继承）。
还在 `CogPath/` 运行了以下回归与静态检查：

```bash
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  evaluation/evidence_graph_selftest.py
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  evaluation/failure_classification_selftest.py
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-evidence-sdk/bin/python -m unittest discover \
  -s evaluation/agent_baselines -p 'evidence_*selftest.py' -v
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-evidence-sdk/bin/python -m unittest discover \
  -s evaluation/agent_baselines -p 'failure_*selftest.py' -v
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -m compileall -q \
  -x 'version\.py' src/cogpath evaluation/agent_baselines
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -c \
  'import cogpath.config_validation, cogpath.run_label, cogpath.provenance, cogpath.multi_agent, cogpath.assertion_analysis'
```

上述四组回归分别通过 9、6、7、4 项检查。在 `CogPath/evaluation/` 运行
`/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -m cogpath_eval.selftest`，
结果为 10 项通过、1 项因缺少 golden rawtree 跳过。仓库根目录的
`git diff --check` 通过。没有运行 CogPath 的付费 LLM 评估 harness。

SDK 检查使用三个真实 Conversation、脚本化模型响应和 stub Maven 输出，覆盖
弱断言漏检—补强—同一挑战重跑、全局预算、角色权限、冻结义务、过期任务、
skipped 探针、产物篡改、依据升级拒绝和 SDK 总入口。runner 检查使用临时项目
与 stub Docker/Maven，覆盖准备、配置、续跑继承和宿主拒绝缺失协作证据。

另外用 `javac/java` 编译并执行临时 Java 示例（简化的 JUnit API 替身），验证
探针保留条件执行和失败行号。此项不是 Maven/JUnit 集成实验，也不是基准评估。

尚未运行真实模型、真实 Maven/PIT、Docker 或数据集修复/覆盖评估；真实项目仅
运行 prepare-only。外部独立评价、正式对照与多次重复的效果/成本实验仍待执行。
SDK 的既有 Authlib 弃用警告不作为实验结果。论文与历史结果未修改。
