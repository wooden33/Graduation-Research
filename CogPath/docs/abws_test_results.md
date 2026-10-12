# ABWS 第一阶段测试记录

日期：2026-10-11。此记录区分接口/集成测试与实际测试生成结果，不构成
ABWS 优于原固定 workflow 的实验结论。

## 1. 已完成的检查

| 检查 | 结果 | 范围 |
| --- | --- | --- |
| `evaluation/abws_selftest.py` | 5 项通过 | 临时 HTTP 服务、协议、阈值、异常、固定策略、真实主循环方法的 stub 检查 |
| `evaluation/agent_baselines/abws_tool_selftest.py` | 4 项通过 | SDK 注册、原切片器复用、批准/拒绝、缓存、路径/测量校验、独立用量统计 |
| `evaluation/abws_runner_selftest.py` | 1 项通过 | 真实 manifest/config 写入与完成检查，子进程 stub |
| `python -m cogpath_eval.selftest` | 10 项通过，1 项跳过 | 现有结果解析与聚合检查；缺少可匹配的 golden raw tree，未执行该项 |
| 源码 compileall 与 stdlib import | 通过 | 排除裸版本文件 `version.py` |
| ABWS manifest resolve / 单类 dry-run | 通过 | `slicing_policy=jev`，标签含 `_abws_t50`，dry-run 实际运行 0 类 |
| OpenHands `--workflow abws --prepare-only` | 通过 | StaxUtil 项目副本、任务与 ABWS 配置元数据 |
| Jev 服务 `verify_service.py` | 通过 | TypeSafe SDK、HTTP 422 校验、loopback、资源采样 |

验证命令均从 `CogPath/` 执行，除明确列出的例外：

```bash
PYTHONPATH=src python3 evaluation/abws_selftest.py
LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-uv-tools/openhands/bin/python \
  evaluation/agent_baselines/abws_tool_selftest.py
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python evaluation/abws_runner_selftest.py
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -m compileall \
  -q -x 'version\.py' src/cogpath
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -c \
  'import cogpath.config_validation, cogpath.run_label, cogpath.provenance, cogpath.adaptive_slicing'
# 在 CogPath/evaluation/ 下：
PYTHONPATH=../src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  -m cogpath_eval.selftest
# 与项目目录无关：
/mnt/data1/ljh/apps/kev/.venv/bin/python /mnt/data1/ljh/apps/kev/verify_service.py
```

测试中的合成报告、模型 stub 和临时 HTTP 服务不代表真实覆盖实验。初次 SDK
测试发现 Observation 需要具体类型、Agent 工具需要初始化，已修正并通过。
初次单类运行还发现浅拷贝 LLM 共享 private metrics，已改为新建客户端，并
增加独立 metrics 测试。

## 2. Jev 的实际决策

从项目运行 `evaluation/abws_live_smoke.py`，使用生产 ABWS 决策提示，三个
合成状态均调用真实本地 Kev API，阈值为 0.5：

| 合成状态 | P(slice) | ABWS | 旧固定规则 | HTTP 延迟 |
| --- | ---: | --- | --- | ---: |
| 最近覆盖改善 | 0.4133 | 不切片 | 不切片 | 1230.0 ms |
| 有效测试连续停滞两轮 | 0.4678 | 不切片 | 切片 | 1150.4 ms |
| 连续停滞且主要是编译失败 | 0.4082 | 不切片 | 切片 | 1166.6 ms |

产物：`result-files/abws-smoke/20261011-local-controller/summary.json` 与
`decisions.jsonl`。这证明控制器会减少某些状态下的**调用建议**，不能证明
省略的切片不必要。有益的切片也可能被默认阈值拒绝。

独立服务验证脚本使用其自带的、更直接陈述 BS 用处的提示，得到 Noul=0.8522
与 Choice=Yes。这与 ABWS 状态提示的结果不能直接比较；它说明提示与状态
定义需要固定并校准，而不能把通用服务 smoke 的 Yes 当成 ABWS 准确性证据。

服务采样：RSS 约 5663 MiB，请求期间采样峰值 5677.3 MiB，CPU 峰值约
599.4%（约六个逻辑核），空闲采样 0%。这是短时请求采样，不是长上下文或
加载峰值。模型使用 CPU FP32；未更换驱动或模型环境。

## 3. 真实报告回放：OpenHands 工具链路

仅读取既有工作区：
`evaluation/result-files/openhands/JacksonXml-5f/ToXmlGenerator/20261009-cogpath-agent-r2/workspace/`。
从它的 JaCoCo XML 选取未覆盖分支所在源码第 73 行，用真实覆盖/Surefire
状态和真实 Jev 执行 `adaptive_backward_slice`。

| 路径 | 结果 |
| --- | --- |
| 默认阈值 0.5 | P(slice)=0.3663，拒绝，0 次切片；重试记录的决策耗时 808.4 ms |
| 阈值 0 的批准路径检查 | 同样 P(slice)=0.3663，实际调用原 `LLMBackwardSlicer` 一次，返回 JSON 切片/前置条件/test_hint |
| 实际切片模型用量 | 9534 prompt tokens + 515 completion tokens = 10049 tokens |
| 实际切片耗时 | 2.937 秒 |

阈值 0 仅验证完整批准链路，不是调整后的研究政策。回放没有写测试或重跑
Maven，**没有产生新的覆盖数字**。不能把这次切片的 token 数视为默认政策
已经实现的净节约，因为切片的测试收益未知，Jev 也有资源开销。

首次切片请求出现 502。只在重试进程设置本地端点的 NO_PROXY 后成功；首次
失败的决策/工具日志保留于 `20261011-openhands-tool-live/`。成功产物位于
`result-files/abws-smoke/20261011-openhands-tool-live-r2/`。

重试的实际命令（`CogPath/` 下）：

```bash
NO_PROXY=127.0.0.1,localhost,172.20.0.1 \
  no_proxy=127.0.0.1,localhost,172.20.0.1 \
  LITELLM_LOCAL_MODEL_COST_MAP=True OPENHANDS_SUPPRESS_BANNER=1 \
  PYTHONPATH=src /tmp/cogpath-uv-tools/openhands/bin/python \
  evaluation/agent_baselines/abws_tool_live_smoke.py \
  --workspace /mnt/data1/ljh/code/Graduation-Research/CogPath/evaluation/result-files/openhands/JacksonXml-5f/ToXmlGenerator/20261009-cogpath-agent-r2/workspace \
  --source src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java \
  --class ToXmlGenerator \
  --output /mnt/data1/ljh/code/Graduation-Research/CogPath/result-files/abws-smoke/20261011-openhands-tool-live-r2 \
  --exercise-approved-path
```

## 4. 自主 OpenHands 单类运行：未完成测试生成

运行了 `JacksonXml-5f::StaxUtil`，模型 profile 为 `deepseek-v4.1-flash`，
ABWS 默认阈值 0.5，上限 12 个 SDK iteration、600 秒 Agent 时间、180 秒
最终 Maven 时间。源码读取后 Agent 持续探索目录/API/依赖，耗尽 12 步，
未创建测试文件。任务提示中的快速生成与工具调用要求未被保证执行。

- Agent 退出码 1，Maven 退出码 1；Maven 明确报告没有执行测试。
- 决策调用 0，切片调用 0；不能解释为 Jev 拒绝了切片。
- JaCoCo 与 Surefire 目标报告不存在，没有有效覆盖结果。
- 主 Agent 记录 137009 prompt + 1945 completion = 138954 tokens。
- 运行时已正确注册 `adaptive_backward_slice`，失败发生在进入决策阶段前。

产物：`result-files/abws-smoke/20261011-openhands-staxutil/`。该运行是修复
metrics 共享问题前的记录，`abws_usage.slice_metrics` 错误反映了主 Agent
用量；实际 `slice_tokens=0`、`slice_calls=0`。保留原始证据，不重写历史值。

实际命令（`CogPath/` 下）：

```bash
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python \
  evaluation/agent_baselines/openhands_runner.py \
  --project JacksonXml-5f --class StaxUtil --workflow abws \
  --openhands-python /tmp/cogpath-uv-tools/openhands/bin/python \
  --max-iterations 12 --timeout-seconds 600 --maven-timeout-seconds 180 \
  --run-dir /mnt/data1/ljh/code/Graduation-Research/CogPath/result-files/abws-smoke/20261011-openhands-staxutil
```

## 5. 原 CogPath workflow 的实际单类运行

通过 manifest runner 对 `JacksonXml-5f::StaxUtil` 运行了三轮，每轮最多
一次修复，保持 BRG 和 BS 启用，采用 Jev policy、阈值 0.5。所有编辑和 Maven
执行都发生在 run-local 项目副本。

- 核心 CogPath 子进程退出码 0，执行三轮，最终行/分支覆盖均为 **95.0%**。
- 三次 Jev 概率为 0.4119、0.4112、0.4133，全部拒绝，实际切片调用 0。
- 同轨迹记录的旧规则也全部为 false：尚未达到两轮停滞触发点。因此本案例
  **没有证明减少切片调用**，也没有固定策略的独立对照运行。
- 决策延迟为 1278.6、1633.9、2092.0 ms，合计约 5.00 秒。
- 验证记录为 24 次通过、5 次失败；这是跨轮验证次数，不是最终独立测试数。
- controller 每轮一次记录的 iteration_tokens 合计 **17204**，不含 Jev
  服务的本地推理 token。原 run summary 的 tokens_total 为 30200，原因是
  它累加 generation INFO 和已经含 generation 的 fix INFO，存在重复口径；
  本次未修改该历史聚合逻辑，不能把 30200 当成无重复的模型总用量。

完整产物在 `result-files/abws-smoke/20261011-cogpath-staxutil/`。核心运行
完成了生成、执行、修复、三次决策和报告写入，但**runner 将任务标为 failed**：
variant 的空 report_filepath 默认覆盖了单类报告名，核心写出
`JacksonXml-5f_control_test_results.html`，runner 却检查
`StaxUtil_control_test_results.html`。这是本次实际测试发现的报告命名缺陷。

现已修复 runner，使传给子进程的 report_filepath 与完成检查一致；新增
`evaluation/abws_runner_selftest.py` 运行真实 manifest 解析、配置写入和
完成检查，仅 stub 项目复制与生成子进程。原始失败 state/log 保留，未重写
为 completed，也未重复这次付费三轮生成来改变原始记录。

实际命令（`CogPath/` 下）：

```bash
NO_PROXY=127.0.0.1,localhost,172.20.0.1 \
  no_proxy=127.0.0.1,localhost,172.20.0.1 \
  LITELLM_LOCAL_MODEL_COST_MAP=True COGPATH_LLM_MAX_RETRIES=1 \
  /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python evaluation/experiment.py run \
  --study /tmp/abws-workflow-smoke-20261011/study.yaml --variant abws \
  --model deepseek-v4.1-flash --limit 1 --quiet \
  --run-dir /mnt/data1/ljh/code/Graduation-Research/CogPath/result-files/abws-smoke/20261011-cogpath-staxutil
```

临时 study 继承 `experiments/studies/abws.yaml`，只将 maximum_iterations
设置为 3、enable_fixing 设置为 1，并用单行 StaxUtil 数据集。

这些检查验证了实现与实际调用链路；默认阈值的准确性、覆盖收益与成本收益
仍需要成对、多任务、多次运行验证。自主 Agent 的工具调度可靠性也是独立的
待解决问题，不能由工具链路通过推出。

没有启动全量/并行评估，没有编辑论文表格，没有修改共享 `config.ini`。
