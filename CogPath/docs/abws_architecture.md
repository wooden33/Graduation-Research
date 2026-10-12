# ABWS：Adaptive Backward Slicing

实现与测试记录整理日期：2026-10-11。

ABWS 第一阶段只研究一个问题：**什么时候调用 Backward Slicing？**
引入 ABWS Controller（代码类名 `ABWSController`），以本地 Jev 兼容的 Kev 模型决策替代
原 CogPath 的固定停滞阈值。没有训练收益预测器，也没有完成成对覆盖收益实验。

## 1. 两条接入路径

```mermaid
flowchart TB
    subgraph Workflow[原 CogPath workflow]
        Generation[原测试生成] --> State[覆盖 / 停滞 / 失败 / 历史状态]
        State --> Controller[ABWS Controller]
        Controller --> Jev[本地 Kev / Jev Noul API]
        Jev --> Decision{概率达到阈值?}
        Decision -->|是| BS[原 generate_tests_by_slice]
        Decision -->|否| Validate[原验证与修复]
        BS --> Validate
        Validate --> Coverage[原覆盖更新与停止规则]
        Coverage --> Generation
    end
    subgraph Agent[OpenHands Agent]
        Main[默认 CLI Agent + ABWS 工具] --> Tool[adaptive_backward_slice]
        Tool --> Measurement[从 JaCoCo / Surefire 读取实际状态]
        Measurement --> Controller
        Decision -->|工具路径：是| Slicer[原 LLMBackwardSlicer + SDK 模型适配器]
        Slicer --> Observation[结构化切片 / 前置条件 / test_hint]
        Decision -->|工具路径：否| Observation
        Observation --> Main
    end
```

图中 Controller 是两条路径共用的组件类型，各运行持有独立实例与日志。
两条路径的状态来源和调度语义不同，不能混合为一个对照实验。

命名约定：新自适应策略及控制器统一称为 ABWS；底层 Backward Slicing
分析仍称为 BS。旧类名 `AdaptiveSlicingController` 保留为兼容别名，
`use_backward_slice`、`slicing_policy=jev` 和 `adaptive_backward_slice`
等现有配置与工具接口继续使用原名称。原论文和历史固定策略仍使用 BS。

| 组件 | 实现 | 职责 |
| --- | --- | --- |
| 控制器 | [adaptive_slicing.py](../src/cogpath/adaptive_slicing.py) | HTTP 请求、概率校验、阈值决策、事件记录、最近五轮历史 |
| 决策提示 | [adaptive_slicing.toml](../src/cogpath/prompt_templates/slicer_templates/adaptive_slicing.toml) | 描述切片作用、成本、失败反馈和剩余预算的判断语境 |
| workflow 触发点 | [cogpath.py](../src/cogpath/cogpath.py) | 在原 BS 位置采集状态，执行获准的 BS，记录完整轮次结果 |
| OpenHands 工具 | [abws_tool.py](../evaluation/agent_baselines/abws_tool.py) | 验证项目内 Java 路径、读取测量状态、调用控制器、按需调用原切片器 |
| Agent worker | [openhands_sdk_worker.py](../evaluation/agent_baselines/openhands_sdk_worker.py) | 注册类型化工具，添加到默认 CLI Agent，保存工具用量 |
| 单类 Agent runner | [openhands_runner.py](../evaluation/agent_baselines/openhands_runner.py) | `--workflow abws`、容器网络/挂载、任务提示、最终独立 Maven 测量 |
| 对照 manifest | [abws.yaml](../evaluation/experiments/studies/abws.yaml) | `fixed` 与 `abws` 仅改变 slicing policy，BRG/BS/repair 保持一致 |

## 2. Jev 服务与决策语义

服务独立安装在 `/mnt/data1/ljh/apps/kev`，配置说明为该目录的
`LOCAL_SETUP.md`。当前模型为 `jaredpalmer/kev-0.8b@v1.0`，CPU 推理；
本次已运行实例的 OpenHands SDK 为 1.21.0。

- 地址：`http://127.0.0.1:8008`。
- 路由：`POST /v1/systemone`。
- 默认别名：`kev-latest`（服务也接受 `jev-latest`）。
- 请求类型：`noul`，问题名为 `use_backward_slicing`。
- 决策：`P(Yes) >= threshold_percent / 100` 时执行 BS。
- 默认阈值 50，即 0.5，是未校准的初始政策，不是已验证的最优阈值。

概率是模型判断输出，不是经过校准的覆盖收益概率。该接口不生成自然语言
理由；日志里的 `decision_basis` 说明阈值规则，不能当成模型解释。
第一阶段没有显式经济效用函数、历史训练或反事实收益估计。

控制器使用 stdlib HTTP 客户端，仅对自身禁用继承的代理设置。无额外 Jev SDK
依赖。请求超时、HTTP 错误、缺少字段、错误类型、非有限值和越界概率都会
记录为错误；workflow 中错误中止该次运行，不静默回退旧规则。OpenHands
工具将错误作为 `is_error` observation 返回，Agent 可以处理反馈，日志保留
错误；本次没有真实决策的调用不能被解释为一次拒绝切片。

## 3. 原 workflow 中改变了什么

原规则是 `no_coverage_increase >= 0.6 * no_coverage_increase_iterations`。
`slicing_policy=fixed` 默认保留该行为，不访问 Jev 服务。
`slicing_policy=jev` 在每个有 BS 的运行轮次于原触发点询问 Jev，允许提前
切片或跳过已经停滞的轮次。

决策仍发生在普通生成之后、候选测试验证之前，使用的是此前已经测量的
覆盖结果；新候选数量不是有效测试数量。保留原 BRG、测试生成、验证、修复、
切片后额外测试生成和退出条件。切片器只增加可选模板注入与延迟配置导入，
用于 SDK 复用，其分析逻辑和模板保持原样。

输入包含当前行/分支覆盖、未覆盖计数、已探索路径数、连续停滞次数、剩余
轮次、最近验证通过/失败统计、失败原因和最近五轮完整执行结果。workflow
不重新分析源码以构造状态，也没有为 Jev 运行 CFG 或新切片。

记录包含：

- `decision`：输入状态、概率、阈值、旧规则本来会怎样决策、原始响应和延迟。
- `slice_invocation`：实际进入切片调用，失败调用也留下记录。
- `iteration_outcome`：完整轮次覆盖变化、验证数量、token 和耗时。

文件为 `<report-stem>_abws.jsonl`，位于已有报告输出目录。切片 token 继续计入
原轮次总 token；Jev 延迟单独记录，其服务资源成本未换算为生成模型费用。
整轮覆盖变化包含生成、BS 和修复，**不能归因为 BS 单独的效果**。

## 4. 配置与 workflow 使用

| 配置键 | 默认值 | 说明 |
| --- | --- | --- |
| `slicing_policy` | `fixed` | `fixed` / `jev` |
| `slicing_decision_endpoint` | `http://127.0.0.1:8008` | Jev API base URL |
| `slicing_decision_model` | `kev-latest` | 服务模型别名 |
| `slicing_decision_threshold_percent` | `50` | 0..100 的整数阈值 |
| `slicing_decision_timeout_seconds` | `30` | 每次决策超时 |

Jev policy 要求 CogPath 模式且 `use_backward_slice=true`。旧配置不需要修改。
ABWS 的默认结果标签增加 `_abws_t50`，不会与旧 `_bs` 目录混淆；精确模型和
端点等参数仍需查看已解析配置与决策日志。

在 `CogPath/evaluation/` 下预览配置，不启动评估：

```bash
python experiment.py resolve --study experiments/studies/abws.yaml \
  --variant abws --model deepseek-v4.1-flash
python experiment.py run --study experiments/studies/abws.yaml \
  --variant abws --model deepseek-v4.1-flash --dry-run --limit 1
```

实际运行继续使用 manifest runner 的单类/数据集预算控制；本次未启动全量
130 类评估，也未改变已发表论文中的数字。

## 5. OpenHands Agent 接入

选择 `--workflow abws` 后，worker 在默认 CLI Agent 的工具集加入
`adaptive_backward_slice`。Agent 提供目标源码行区间和最多三个项目内 Java
依赖文件，工具自行读取 JaCoCo/Surefire，并用 Jev 判断是否执行原切片器。
获准时通过 `SDKSliceInvoker` 调用 OpenHands LLM 客户端，复用原 BS 提示、
渲染、分析和结果解析，返回 slice、prerequisites、test_hint。测试编辑与
执行由主 Agent 完成，不由工具生成或修改文件。

同一覆盖报告、目标和源码上下文重复调用会复用结果，避免重复决策和切片。
工具状态只反映调用时看到的测量；如果 Agent 在两次工具调用之间执行多轮
Maven，不能恢复中间停滞历史。工具比较项 `fixed_would_slice` 用观察到的
两次停滞作参考，并不声称精确重演原 CogPath 固定 workflow。

任务提示要求首次成功执行 Maven 后、下一批覆盖导向测试前调用工具。
**目前工具调用调度依然由 Agent 决定，提示没有强制保证调用。** 这与原
workflow 每轮强制询问 Controller 不同。日志与 summary 中的决策次数是
评估是否遵循流程的证据。CFG/path selector 与 BRG 工具尚未接入 Agent。

容器仍只挂载项目副本、运行目录与只读 Python 环境；ABWS 额外只读挂载
`CogPath/src` 到 `/cogpath-src`。由于 Jev 服务仅绑定宿主 loopback，ABWS
使用 Linux Docker `--network host`。文件隔离保留，容器不再有原 bridge
网络的边界。最终 Maven 仍在宿主运行，需要宿主 JDK/Maven。

在 `CogPath/` 下运行单类（会调用生成模型）：

```bash
python evaluation/agent_baselines/openhands_runner.py \
  --project JacksonXml-5f --class StaxUtil --workflow abws \
  --openhands-python /tmp/cogpath-uv-tools/openhands/bin/python \
  --max-iterations 12 --timeout-seconds 600 --maven-timeout-seconds 180
```

`--prepare-only` 只复制项目和写任务，不调用服务。repair 继承原 workflow
和 ABWS 配置，创建新会话，仍只做有效性修复。切片 token/metrics 单独记录在
summary 的 `abws` 与 `run.json` 的 `abws_usage`，原 `agent_usage` 不包含
切片子调用，计算总量时要另加 slice_tokens，避免把两个字段重复计数。

## 6. 验证与结论边界

控制器 selftest 使用临时 HTTP 服务覆盖请求协议、阈值边界、无效响应、
传输失败、代理绕过、固定策略、配置与标签。另提取真实 `Cogpath.run`
方法并用生成/执行 stub 检查触发和 token 记账，不依赖付费模型或 Java。

OpenHands selftest 在实际 SDK 中检查工具注册、会话初始化、路径与报告
校验、重复调用缓存；用 stub 模型检查批准时调用原切片器、拒绝时不调用。
它使用合成 JaCoCo/Surefire 文件，不是测试覆盖率实验。

```bash
# 从 CogPath/ 运行
PYTHONPATH=src python3 evaluation/abws_selftest.py
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-uv-tools/openhands/bin/python \
  evaluation/agent_baselines/abws_tool_selftest.py
```

真实本地 Jev 合成状态 smoke：三个状态的 P(slice) 分别为 0.4133（最近
覆盖改善）、0.4678（有效测试停滞）、0.4082（编译失败）。阈值 0.5 下均
拒绝，旧规则对后两个状态触发；HTTP 延迟为 1150–1230 ms。这只证明接口
接通且决策会不同，不能证明避免了“不必要”调用，尤其有效测试停滞也被拒绝。
结果保存在 `result-files/abws-smoke/20261011-local-controller/`。

单类 Agent 试运行及后续结果见 [ABWS 测试记录](abws_test_results.md)。在成对
实验、重复运行和阈值校准之前，不声称覆盖改善、成本节约或决策准确率。
