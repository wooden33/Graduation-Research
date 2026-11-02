# OpenHands Evidence Graph 实验

本实现将带来源和版本的证据图接入现有 **Java 单类测试生成与有效性修复**
实验。它支持证据记录、假设检查、有条件的测试编辑以及独立最终验证。
尚未将任务转换为生产代码缺陷修复，没有新增定位/修复效果实验结果。

下一阶段的 [测试意图、断言分析与多 Agent 闭环设计](evidence_multi_agent_design.md)
定义三个角色、断言义务、可执行挑战、调度和实验方案。可选多 Agent 原型已接入，
命令和能力边界见 [多 Agent 运行说明](evidence_multi_agent_runtime.md)。本文原有
`off/observe/gate` study 仍是单 Agent 对照，默认架构不变。

## 实验入口

配置为 [evidence_graph.json](../evaluation/experiments/studies/evidence_graph.json)，
由 [evidence_study.py](../evaluation/agent_baselines/evidence_study.py) 消费。
每次只处理一个明确指定的类，不隐式启动批量评估。
这是 OpenHands 适配器的独立 study，不由原 CogPath `experiment.py` 调度。

| variant | evidence mode | 能力与行为 |
| --- | --- | --- |
| baseline | off | 保留现有默认 CLI Agent 和工具；不创建证据图 |
| observe | observe | SDK Agent 使用证据工具和固定验证工具，记录未满足义务的修改，但不阻止 |
| gate | gate | 与 observe 使用相同工具；阻止证据不足的失败修复和无有效验证的结束 |

主要对照是 **observe vs gate**。baseline 与 observe 还改变了工具和提示，
不能把两者差异单独归因为图结构。尚未提供平面证据记忆、去除反证等消融。
JSON 中声明相同 workflow、分类策略、轮数与超时；解析结果写入
`study-resolved.json` 和 `run.json.experiment`，Proxy study/variant 标签同步区分。
命令行不能覆盖 study 声明的因素。

在 `CogPath/` 下，仅解析配置：

```bash
python evaluation/agent_baselines/evidence_study.py --variant gate --resolve-only
```

仅复制项目和生成任务/空图，不需要模型凭据、OpenHands、Docker 或 Maven：

```bash
python evaluation/agent_baselines/evidence_study.py \
  --variant gate --project JacksonXml-5f --class StaxUtil \
  --prepare-only --run-dir /tmp/cogpath-evidence-prepare
```

运行目录必须不存在。实际单类运行会调用模型和 Maven，需原 runner 的
模型 profile、Docker、网络、JDK/Maven 环境。observe/gate 使用 Python 3.12+
独立环境中的 `openhands-sdk`，不需要导入 `openhands_cli`；本次 SDK 检查版本为
1.21.0。off 模式保留原 CLI 依赖。

```bash
python evaluation/agent_baselines/evidence_study.py \
  --variant gate --project JacksonXml-5f --class StaxUtil \
  --model-profile deepseek-v4.1-flash \
  --openhands-python /path/to/openhands-env/bin/python
```

也可在现有 runner 上组合 `--evidence-mode observe|gate` 与
`--workflow baseline|cogpath|abws`。默认 `--evidence-mode off`，原有实验行为不变。
ABWS 仍有原来的切片模型和本地 Jev 服务依赖，不属于本 study 的默认配置。

## 图与来源

核心是 stdlib-only 的
[evidence_graph.py](../src/cogpath/evidence_graph.py)，
SDK 接口在 [evidence_tool.py](../evaluation/agent_baselines/evidence_tool.py)。

| node kind | 来源 | 内容 |
| --- | --- | --- |
| source | 文件读取 | 路径、行区间、原文、文件 SHA-256、工作区版本 |
| validation | 固定命令执行 | 命令、退出码、超时、最新 focal Surefire 统计、原始日志文件与哈希 |
| test_failure | 新鲜失败报告 | 测试名、异常类型、消息、堆栈，关联 validation |
| hypothesis | 模型推断 | 陈述、候选路径、所引证据 ID、修复应使 focal suite 通过的机制预测 |
| patch | 受限编辑器 | 测试 diff、修改前后版本、假设及门控检查结果 |

`observed_in`、`modified_by`、`validated_by` 记录执行与修改关系。
Agent 可以显式添加 `supports`、`contradicts`、`data_depends_on`、
`control_depends_on`、`calls`；这些边标记为 **model_inference**。
当前没有动态数据依赖/控制依赖采集器，也不把模型生成的切片提升为已验证依赖。

工作区版本是所有受观察文件的内容清单哈希，排除 `.git`、`target`、`.m2`、
`.openhands-home`、`__pycache__`、`.gradle`。源码、构建配置及其他测试基线受到检查。
当前检查范围是 runner 的工作模块，候选多模块项目不意味着全仓库版本追踪。
环境、外部依赖和随机性不在内容哈希的证明范围内。

## 门控规则与分析闭环

工具 `evidence_graph` 提供 `list_files`、`read_source`、`state`、`hypothesize`、
`relate`、`retract`、`assess`、`edit_test`、`finish`。
验证必须经过原 `validate_and_classify_tests`；Action 不接受伪造的执行结果。

1. 检查源码，创建初始测试，然后验证。已有非空测试须先验证再编辑。
2. 失败时提出根因/测试问题假设，引用最新当前版本 validation 和候选文件的
   实际读取证据，并写出具体机制及 focal suite 应通过的预测。
3. `assess` 返回缺少的义务。Agent 用额外源码读取或实际验证补充证据。
   每次读取最多 200 行；工具执行器不会把模型自述当作执行观测。
4. gate 仅在当前失败被引用、候选源码仍匹配、假设为当前版本且没有反证时
   允许失败修复。环境/超时及分类服务错误要求继续分析，不能获得修复许可。
5. 每批修改后必须验证再继续编辑。补丁关联假设；若验证失败，则增加
   `contradicts` 边，表示“本次修复使 focal suite 通过”的预测未成立。
   这不证明该根因解释完全错误；Agent 应检查新证据并撤回或替换假设。
6. 结束要求当前版本有稳定执行、退出码 0、新鲜且匹配测试类的 Surefire 报告、
   至少一个实际执行的非 skipped 测试、零失败/错误，以及完好的原始日志产物。
   源码或构建文件改变也会使结束检查失败。

门控模式的可编辑目标只有配置的测试文件，没有通用 shell、文件编辑器或 MCP
入口，因此常规工具调用不能绕过编辑检查。SDK 内建 `think`/`finish` 保留；
即便直接调用内建 finish，worker 仍独立检查图状态，不满足时返回失败。
宿主 runner 最后重新执行 Maven，记录独立 `host_final` validation，并在 gate
模式将图的最终检查纳入退出码。进程超时/异常仍是失败，不会被图解释为成功。

**充分性目前是结构化行动义务，不是根因正确性证明或校准概率。**
源码引用与失败引用的存在不证明因果关系；预测的自然语言语义未被自动证明。
保留断言意图、不删测试等要求仍依靠提示与后续审查，没有 Java AST 语义守卫。
通过 focal suite 也不代表全套回归通过、没有过拟合或补丁语义正确。

## 产物与续跑

```text
<run-dir>/
  evidence-graph.json          # nodes / edges / decisions / protected baseline
  evidence-artifacts/*.json   # 完整命令输出、报告摘要与执行参数
  evidence-config.json        # 实际运行的容器路径和证据策略（prepare-only 不生成）
  evidence_tool.py            # 工具快照（prepare-only 不生成）
  study-resolved.json         # 使用 study 入口时生成
  openhands.jsonl             # SDK 实际事件
  openhands-summary.json      # worker 的图状态与验证计数
  run.json                    # 图摘要、最终义务、原有测试/覆盖/用量指标
```

图保留完整历史，查询当前版本时不沿用其他源码版本的 validation。
证据原始产物丢失或哈希改变会使相应当前 validation 不足以支持行动。
图维护没有额外模型调用；Agent 多执行的分析/验证仍有耗时和 token 成本。
图摘要提供节点/边数、验证数、决策数、被阻止的编辑数与撤回假设数。
被阻止次数描述策略行为，不能作为正确性改进的替代指标。

续跑通过原 runner，继承原 evidence mode 和 study；每次从最新运行复制图及
原始证据至本次 repair 目录，不改写原图。工作区继续复用，旧版本证据保持历史身份。

```bash
python evaluation/agent_baselines/openhands_runner.py \
  --project JacksonXml-5f --class StaxUtil --model-profile deepseek-v4.1-flash \
  --repair-run-dir /path/to/initial-run \
  --openhands-python /path/to/openhands-env/bin/python
```

根 `run.json.latest_evidence_graph` 指向最新续跑图；根目录原始图保持不变。
从同一初始目录继续多次时，证据继承最近一次 repair。

## 本次验证

新增离线 selftest 共 16 项（核心 9、runner 4、SDK 工具 1、SDK 会话 2）。
另外检查原失败分类与 Agent 接入、结果解析、语法和核心导入。

在 `CogPath/` 下，使用已有 Python 3.11 环境运行核心/runner 检查：

```bash
PYTHONPATH=src python evaluation/evidence_graph_selftest.py
PYTHONPATH=src python evaluation/agent_baselines/evidence_runner_selftest.py
```

SDK 在独立临时 Python 3.12 环境 `/tmp/cogpath-evidence-sdk` 安装，未更改
CogPath 的依赖约束。使用真实 SDK 工具注册、Action/Observation 和会话循环，
只替换模型响应、Docker/Maven 子进程；没有调用模型服务：

```bash
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-evidence-sdk/bin/python \
  evaluation/agent_baselines/evidence_tool_selftest.py
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-evidence-sdk/bin/python \
  evaluation/agent_baselines/evidence_worker_selftest.py
```

真实项目只执行了 JacksonXml-5f / StaxUtil 的 `gate --prepare-only`，产物在
`/tmp/cogpath-evidence-preview-8b82jlgr/case`；图为空、2043 个受保护文件，
study/策略/任务均已生成。未运行真实 Agent 修复、Docker、Maven 或数据集评估，
没有更新论文或历史覆盖结果。SDK 有既有 Authlib 弃用警告。
