# Workflow 与 Agent 的错误分类架构

实现日期：2026-10-12。第一版已接入简单错误分类与修复提示分流。
完整长期方案见 [修复设计](jev_test_repair_design.md)。本版本没有实现多维根因
诊断、Jev 二次动作决策、oracle 自动修复或语义级修改守卫。

## 1. 共享分类与动作

两条路径使用 `src/cogpath/failure_classification.py` 的 `FailureClassifier`。
`rules` 模式无需网络；`jev` 模式调用本地 `/v1/systemone` 的 Choice 问题，
验证选项、概率范围、分布总和及最高概率选项。默认 rules，启用 Jev 需显式配置。
分类判断的是错误类型，不能把它解释为根因证明或修复成功概率。

| 分类 | 修复建议动作 | 第一版处理 |
| --- | --- | --- |
| compile | repair_api | 局部修正类型、导入与 API 使用 |
| assertion | inspect_oracle | 核对 setup 与期望依据，不根据 actual 直接改 expected |
| runtime | repair_setup | 检查异常及对象状态、fixture、mock |
| timeout | inspect_timeout | 排查阻塞或 setup，不直接延长时限或跳过测试 |
| environment | defer | 保留未解决状态，workflow 不发送给代码修复模型 |
| unknown | inspect_evidence | 检查证据后进行有界修复 |

建议动作由代码映射，不是 Jev 单独选择动作。明确的命令超时/环境证据优先于
模型输出，记录 model_category 与 rule_override。断言失败不代表 oracle 错误，
运行异常不代表生产代码缺陷。

## 2. Workflow

```mermaid
flowchart TD
    A[validate_test 临时插入候选] --> B[执行配置命令]
    B -->|通过| C[保留候选]
    B -->|失败| D[保存失败候选和输出]
    D --> E[共享规则或 Jev 分类]
    E --> F[恢复原测试文件]
    F --> G{是否为环境问题?}
    G -->|是| H[deferred_test_runs 与日志]
    G -->|否| I[逐条构造含分类和动作建议的修复提示]
    I --> J[生成一个替换测试并重新验证]
    J --> A
```

`Cogpath.__init__` 根据配置创建分类器，日志位于结果目录
`<report-stem>_repair.jsonl`。`validate_test` 保存完整 stdout/stderr 到失败条目，
分类输入使用有界片段；可读取与本次执行时间及目标测试类匹配的 Surefire XML。
失败时 `finally` 恢复测试文件，分类服务故障也不丢失已入队的原候选。

`build_prompt_for_fixing` 不再清空队列。`fix_failed_tests` 逐条处理失败，
每轮每条最多一次生成，使用一个替换候选；空响应或生成异常保留原条目。
environment 进入 deferred 列表并记录事件。新的失败候选重新分类。
traditional/MCTS 仍决定原模板选用；两个模板均加入分类动作及保留测试意图
要求。第一版这些语义要求通过提示表达，并没有证明修复未弱化断言。

待处理环境问题可能让后续 coverage 命令失败；本版本不自动修复构建环境，
也不把 defer 视为一次成功修复。候选返回的覆盖字段仍是此前测量值，最终
阶段由现有 coverage 路径更新，不能用候选 PASS 的字段声称新增覆盖。

配置键（默认值）：

| 键 | 默认 |
| --- | --- |
| failure_classification_policy | rules |
| failure_classification_endpoint | http://127.0.0.1:8008 |
| failure_classification_model | kev-latest |
| failure_classification_timeout_seconds | 30 |

默认值由 `config_validation.py` 注入，现有 `config.ini` 不需要编辑。Jev 标签
增加 `_jevrepair`。独立 manifest `evaluation/experiments/studies/jev_repair.yaml`
提供 rules/jev 两组；BRG、BS、修复模板保持相同。该对照只能研究当前简化策略，
不是长期设计中所有能力的完整评估。预览（不执行类）：

```bash
# 在 CogPath/evaluation 下
python experiment.py resolve --study experiments/studies/jev_repair.yaml \
  --variant jev --model deepseek-v4.1-flash
```

## 3. OpenHands Agent

```mermaid
flowchart TD
    A[Agent 编辑生成测试] --> B[validate_and_classify_tests 工具]
    B --> C[固定 Maven 命令执行]
    C --> D[新鲜 Surefire 与命令输出]
    D --> E[共享 FailureClassifier]
    E --> F[Observation: exit_code / evidence / classification]
    F --> A
    A --> G[会话结束后的宿主 Maven 验证]
    G --> H[最终失败分类与 run.json]
```

`failure_tool.py` 定义具体 Action/Observation 和 SDK tool。Action 不允许 Agent
伪造日志、退出码、命令或路径；工具执行固定的
`mvn clean package -Dtest=<configured test class>`，命令超时终止其进程组。
成功执行无需分类，失败才分类；分类协议故障返回 is_error，并保留实际失败
证据，不能当作某种错误类型。只读报告分类不会运行额外生成模型。

worker 注册工具并记录 validation_calls/decision_calls；runner 复制工具、配置，
只读挂载 CogPath src。`--failure-classification-policy jev` 使用 host 网络访问
宿主 loopback 服务，rules 模式保留原 bridge 网络（ABWS 本来使用 host）。
修复续跑继承原策略与服务配置，修复任务已取消以删除失败测试达成通过的建议。

首次生成和续跑任务均要求通过该工具执行验证。Agent 仍有终端，调用调度由
提示驱动，当前没有强制工具调用守卫；实际工具日志/计数才是是否遵循流程的
证据。宿主最终 Maven 失败也使用相同分类器，结果进入 run.json 的
`final_failure_classification` / `failure_classification_error`，独立于 Agent 调用。

Agent 启用示例（会生成测试和执行 Maven，本文未运行）：

```bash
# 在 CogPath 下
python evaluation/agent_baselines/openhands_runner.py \
  --project JacksonXml-5f --class StaxUtil --workflow cogpath \
  --failure-classification-policy jev \
  --openhands-python /tmp/cogpath-uv-tools/openhands/bin/python
```

工具和宿主分类事件在 `repair-decisions.jsonl`，worker 用量在 summary 中，
最终元数据包含 failure_classification 配置和 failure_classification_usage。
最终宿主分类调用的实际响应/用量在事件日志，不包含在 worker 调用计数中。

## 4. 验证与边界

本次在 CogPath 下运行以下检查：

```bash
PYTHONPATH=src python3 evaluation/failure_classification_selftest.py
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-uv-tools/openhands/bin/python \
  evaluation/agent_baselines/failure_tool_selftest.py
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  evaluation/agent_baselines/failure_runner_selftest.py
```

共享/workflow selftest 6 项：规则与新鲜报告、临时 HTTP Jev Choice 协议与无效
响应、真实方法的回滚/提示注入、队列保留/defer、生成与修复提示范围、配置与标签。SDK selftest
3 项：实际 SDK 注册/调用、进程组超时及服务故障、通过与环境错误。runner
selftest 1 项：真实 initial/repair 编排，Docker/Maven/分类结果使用 stub，检查
挂载、工具配置、续跑继承与最终分类元数据。

另对一条合成 cannot-find-symbol 编译错误调用实际本地 Jev：返回 compile，
动作 repair_api，概率 0.5716，延迟约 880 ms。这只验证实际接口链路，不是
准确率、修复质量或成本收益实验。未调用付费生成模型，未运行真实 Maven、
Docker 或评估数据集。

其他实际检查命令（路径为本机解释器，从 CogPath 下执行）：

```bash
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -m compileall \
  -q -x 'version\.py' src/cogpath evaluation/agent_baselines/failure_tool.py \
  evaluation/agent_baselines/openhands_runner.py \
  evaluation/agent_baselines/openhands_sdk_worker.py
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -c \
  'import cogpath.config_validation, cogpath.run_label, cogpath.provenance, cogpath.failure_classification; from cogpath.config_loader import get_settings; s=get_settings(); assert "Repair constraints" in s.failed_test_prompt.user; assert "Repair constraints" in s.failed_test_prompt_with_MCTS.user; print("Core imports and both repair templates loaded")'
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  evaluation/abws_selftest.py
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-uv-tools/openhands/bin/python \
  evaluation/agent_baselines/abws_tool_selftest.py
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -c \
  'from cogpath.failure_classification import FailureClassifier, failure_evidence; r=FailureClassifier(policy="jev").classify(failure_evidence(stdout="[ERROR] COMPILATION ERROR: ExampleTest.java cannot find symbol method missingMethod()",exit_code=1)); print({k:r[k] for k in ("category","model_category","action","latency_ms","probabilities")})'
# 从 CogPath/evaluation 下执行：
PYTHONPATH=../src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  experiment.py resolve --study experiments/studies/jev_repair.yaml \
  --variant jev --model deepseek-v4.1-flash
PYTHONPATH=../src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  -m cogpath_eval.selftest
```

上述检查通过：新增 6+3+1 项、ABWS 5+4 项、结果解析 10 项通过且 1 项因缺少
匹配的 golden raw tree 跳过。resolve 提示 solver_model/report_filepath 为空的
既有配置警告；SDK 提示 Authlib 弃用和测试会话使用内存存储，不影响本次检查。
根目录 `git diff --check` 通过；检查根目录及 paper/CogPath 状态，未编辑
config.ini、subject 或论文。临时项目自动清理；未 staging/提交已有修改或产物。
