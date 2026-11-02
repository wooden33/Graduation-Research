# ABWS 新实验项目调研与替换建议

调研日期：2026-10-11。查阅当前数据集、论文 RQ1 表、subject adapter，以及
候选项目的官方源码、发布标签和 POM。没有构建候选、测量 CC、生成测试或
运行模型评估；下面的收益判断是待验证的研究假设。

下载更新：四个优先项目已取得发布标签源码，位于 `benchmark-subjects/`。
具体版本、来源、完整提交号与模块信息见
[候选项目清单](../evaluation/candidate_projects/README.md) 和
[sources.lock.json](../evaluation/candidate_projects/sources.lock.json)。
SnakeYAML 现已固定为官方 Codeberg 发布版 2.7；下文 snapshot 描述保留为
初次调研记录。下载检查未验证构建或实验可运行性。

适配更新（2026-10-19）：四项目的独立评估构建、单个手写测试、JaCoCo 和
CogPath 覆盖解析已通过；11 个候选类均能构建 CFG。manifest 与 OpenHands
已接入项目元数据，后者仅做了准备及 stub 编排验证，没有运行付费生成。
详见上述候选项目清单。JaCoCo 方法复杂度检查发现只有 6/11 个候选类的
方法最大 CC 超过 10，试验清单保留其他类作为低复杂度控制，不将它们混称
为原论文筛选口径下的复杂类。

## 1. 推荐结论

优先加入 **Commons Configuration、networknt JSON Schema Validator、
java-diff-utils、SnakeYAML**。这些项目增加配置状态、schema 组合、补丁状态
和解析状态机等场景，适合研究“何时切片”，并提供无需切片的对照任务。
Commons Geometry 与 Commons Validator 可作为补充。

想让结果更有说服力，可以让基准更贴近方法解决的问题；但不能保证新项目
有更高覆盖或更大领先幅度。正式样本要在看到 ABWS 相对收益前锁定。用于
调阈值的 pilot 项目与最终报告项目应分开，否则选项目和调策略会相互泄漏。

## 2. 现有数据集的偏重

`evaluation/data/class_list.csv` 有 130 类、14 个项目。其中 Math 30 类、Lang
17 类，合计 47/130，约 36.2%。这些任务数量超过其他单个领域；新增项目
可以减少数值与通用工具代码对任务组成的主导，而无需根据胜负筛项目。

原数据集仍有价值：保留 JacksonXml、JacksonDatabind、Jsoup、Collections
等作为原基准锚点。Collections 与 JacksonXml 在原 RQ1 表中并非 CogPath
领先，恰好可以用于检查新策略是否真的解决弱点；不建议因为它们结果不好
就从最终数据集中移除。

建议先新增独立扩展集，再决定替换比例。若总预算必须固定，可以减少 Math
和 Lang 的任务数量，按复杂度、源码规模及依赖状态分层抽样，而不是整包
删除。旧集和新集分别报告，避免数据组成变化被误认为算法进步。

## 3. 优先候选与已核对源码

### A. Apache Commons Configuration 2.15.1

- 固定版本：官方 `rel/commons-configuration-2.15.1` 标签。
- 代表类：`CombinedConfiguration`、`ConfigurationInterpolator`、
  `tree.InMemoryNodeModel`。以上源码均已核对存在。
- 机制：配置添加与组合、节点模型、属性插值以及状态失效/重建。
- 假设：某些分支取决于先前配置操作和协作者状态，源码局部谓词不足以
  构造测试；切片可能帮助寻找初始化与调用顺序。
- 拒绝切片任务：局部类型转换、简单属性查找或当前生成已持续改善覆盖。
- 接入：单 Maven 模块；发布 POM 设置 source/target 1.8，测试依赖 JUnit
  Jupiter。这只证明源码目标版本，不证明当前 JDK 8 能完整构建全部插件。
  文件型/数据库型 configuration 应先限定为内存配置或本地 fixture。

来源：[发布 POM](https://github.com/apache/commons-configuration/blob/rel/commons-configuration-2.15.1/pom.xml)、
[CombinedConfiguration](https://github.com/apache/commons-configuration/blob/rel/commons-configuration-2.15.1/src/main/java/org/apache/commons/configuration2/CombinedConfiguration.java)。

### B. networknt JSON Schema Validator 2.0.4

- 固定版本：`2.0.4`，Git tree 对应 commit
  `2ad25293fe9f28a43867b2e57fabb0a01f68317f`。
- 代表类：`com.networknt.schema.keyword.AnyOfValidator`、`RefValidator`、
  `UnevaluatedPropertiesValidator`；此版本包路径是 `schema.keyword`。
- 机制：组合 schema、引用、execution context、错误集合与 annotation。
- 特别适合 ABWS 的例子：`UnevaluatedPropertiesValidator.validate` 读取
  其他 keyword 留下的 annotation，改变并恢复 failFast 状态，然后决定
  哪些属性要继续验证；这是实际存在的跨组件状态依赖。
- 拒绝切片任务：简单类型/常量校验，或测试问题只来自构建与 API 误用。
- 接入：单 Maven 模块，POM 为 Java 8、JUnit 5.11.3、JaCoCo 0.8.12。
  优先固定 2.x：官方说明 3.x 需要 Java 17 与 Jackson 3。先使用本地 schema
  与内存 JSON，避免远程 `$ref` 与可选 GraalJS 增加环境因素。

来源：[项目说明](https://github.com/networknt/json-schema-validator)、
[2.0.4 POM](https://github.com/networknt/json-schema-validator/blob/2.0.4/pom.xml)、
[UnevaluatedPropertiesValidator](https://github.com/networknt/json-schema-validator/blob/2.0.4/src/main/java/com/networknt/schema/keyword/UnevaluatedPropertiesValidator.java)、
[AnyOfValidator](https://github.com/networknt/json-schema-validator/blob/2.0.4/src/main/java/com/networknt/schema/keyword/AnyOfValidator.java)。

### C. java-diff-utils 4.17

- 固定版本：`java-diff-utils-parent-4.17`。
- 代表类：`patch.Patch`、`algorithm.myers.MyersDiff`；源码已核对存在。
- 机制：原始/目标 chunk、delta 位置、patch/apply/restore 和 diff 路径。
- 假设：输入前置条件较明确、无需服务依赖，适合先排除环境噪声，再测量
  切片是否减少无效输入探索。可以对插入/删除/替换及空序列分别构造目标。
- 拒绝切片任务：直接边界条件，或普通生成已经覆盖的简单 delta 行为。
- 接入：父工程有 `java-diff-utils` 与 `java-diff-utils-jgit` 两模块；先选
  核心模块，保留 reactor 父 POM。source/target 1.8、JUnit Jupiter。
  它的规模较小，pilot 中普通方法可能很快接近覆盖上限；不能假定切片
  一定提升，也不能将全部类都称作高复杂度任务。

来源：[项目功能](https://github.com/java-diff-utils/java-diff-utils)、
[4.17 POM](https://github.com/java-diff-utils/java-diff-utils/blob/java-diff-utils-parent-4.17/pom.xml)、
[Patch](https://github.com/java-diff-utils/java-diff-utils/blob/java-diff-utils-parent-4.17/java-diff-utils/src/main/java/com/github/difflib/patch/Patch.java)。

### D. SnakeYAML

- 代表类：`scanner.ScannerImpl`、`composer.Composer`，源码均已核对存在。
- 机制：token/事件状态、anchor 与 alias、递归对象组合、LoaderOptions。
- 假设：通过前面的解析步骤构造状态，可能比直接调用内部方法更有效；
  切片能否指出这些步骤是值得检验的问题。
- 拒绝切片任务：由 LoaderOptions 限制产生的不可达目标，或调用序列已经
  清晰的简单 YAML 输入；不能靠修改安全限制/生产源码提高覆盖。
- 版本状态：本次查阅 GitHub snapshot
  `7b8b171c0dbfa8af665c24a63d91f2b185b8701b`，POM 为 `2.8-SNAPSHOT`，
  GitHub tags API 未列出标签。正式实验需再核对官方发布源码与 release
  标签，不能将此 snapshot 称为稳定版。项目 POM 指向 Codeberg SCM。
- 接入：POM 主源码 target 为 8，JUnit 4；存在 module-info 的 release 9
  编译步骤，不能仅按 target 8 推断 JDK 8 构建兼容。建议先验证 JDK 17
  构建，并固定具体版本。优先 Composer，ScannerImpl 较大，后者放入压力集。

来源：[固定 snapshot POM](https://github.com/snakeyaml/snakeyaml/blob/7b8b171c0dbfa8af665c24a63d91f2b185b8701b/pom.xml)、
[Composer](https://github.com/snakeyaml/snakeyaml/blob/7b8b171c0dbfa8af665c24a63d91f2b185b8701b/src/main/java/org/yaml/snakeyaml/composer/Composer.java)。

## 4. 补充与暂缓候选

| 项目 | 代表目标 | 用途与限制 |
| --- | --- | --- |
| Commons Geometry 1.0 | `RegionBSPTree2D`、`AbstractBSPTree` | 几何树/区域操作与浮点精度状态；可平衡 Math 的数值任务，但多模块依赖、内部节点与精度构造更复杂。官方稳定标签为 `rel/commons-geometry-1.0`，不是新发布项目 |
| Commons Validator 1.11.0 | `UrlValidator`、`DomainValidator` | options、schemes、域名协作者和格式检查；适合低成本控制组。部分逻辑是局部条件，不应预设 BS 会有很大收益；DomainValidator 有较大静态数据表 |
| JSqlParser | visitor/deparser 中的手写逻辑 | SQL AST 状态值得研究，但不要以巨大的生成 parser 为主。4.9 是最后的 JDK 8 兼容线；5.1+ 构建要求 JDK 17 toolchain，现代分支需验证 CFG 支持 |
| ProjectTest Java 子集 | 按已发布元数据选择项目 | 可提供另一公开基准锚点；官方实验要求 Java 17，不是零成本替换，需核对实际样本是否有足够状态依赖 |

来源：[Geometry 发布源码](https://github.com/apache/commons-geometry/tree/rel/commons-geometry-1.0)、
[Validator POM](https://github.com/apache/commons-validator/blob/rel/commons-validator-1.11.0/pom.xml)、
[JSqlParser Java 版本表](https://github.com/JSQLParser/JSqlParser#java-version)、
[ProjectTest](https://github.com/YiboWANG214/ProjectTest)。

不建议第一批选择完整 Spring、Hibernate、Netty 或依赖外部服务的项目。
它们可能引入线程、容器、数据库或生命周期噪声，当前预算与原 CogPath
测试入口未必能区分构建失败和切片决策失败；不是认为这些项目缺少价值。

## 5. 面向 ABWS 的样本与实验设计

建议新优先项目每个选 5–8 个**符合规则的实际类任务**作为扩展集，最终数目
取决于源码筛选。保留四个原基准锚点（例如 JacksonXml、JacksonDatabind、
Jsoup、Collections）各 5–8 个任务，形成约 40–64 任务的预算草案；此数量
是设计建议，不是已经收集的数据。

采样前先定义特征与排除条件：

1. 确認 build、测试与覆盖报告可复现；失败原因必须留下记录。
2. 计算方法 CC，而不沿用“源码行数大就是复杂”的假设。主复杂任务可延续
   CC > 10，同时另列低 CC 控制组；这两个组分别报告。
3. 对复杂组记录状态字段、控制与数据依赖、跨方法初始化和源码规模，分层
   抽样。同一项目给各方法完全相同的目标。
4. 排除生成源码、网络服务必需任务、对外部数据库必需任务等，规则提前
   固定；尽量保留真实但困难的纯本地任务。
5. pilot/阈值开发集与最终 test 项目分开；若调阈值，按项目留出，避免同一
   类或紧密相邻方法泄漏到两边。

ABWS 最有说服力的结果可以是**接近的覆盖率下更少调用、更低总成本**。
只要求覆盖率提高会忽略正确拒绝 BS 的价值。

至少报告四种政策：no BS、原 fixed、always BS、ABWS（保持 BRG/repair
等相同）。配对采用同一类、模型和预算、独立干净工作区，多次运行。若已
支持状态快照，在相同停滞状态分别继续 BS/no BS，更能检验决策本身；原
整轮记录包含生成与修复，不能当成 BS 的因果收益。

覆盖、有效测试、断言/变异质量、实际切片调用、生成模型 token、Jev CPU
耗时和总墙钟时间应分别统计。阈值敏感性必须在全部预定任务上报告，不能
仅展示有优势的项目；不因 ABWS 输给 fixed 就事后替换 test 项目。

## 6. 当前接入前必须明确的工作

研究中的候选不是现成可运行 subject：

- 当前 `subject_config.py` 与 Agent runner 依赖 Defects4J 目录及源码映射。
  新项目需要明确 repo/revision/module/source/test/command/report 的元数据。
- OpenHands task 目前写死 JUnit 4，新 Jupiter 项目必须调整测试框架配置；
  原 CogPath 已有 `junit_version`，但仍要检查项目具体依赖与模板。
- JaCoCo 不一定在 `target/jacoco/jacoco.csv`；很多项目默认在
  `target/site/jacoco`，multi-module 还要处理模块路径。
- Apache POM 有对原完整测试套件的覆盖门槛。单类生成实验须用独立评估
  profile 保持 instrumentation/report，但避免用原套件门槛判定所有生成
  测试失败；所有方法使用同一 profile，保留源码与原构建配置。
- 原测试/fixture 需分别处理。保留必要资源，生成覆盖只计入生成测试；
  若允许 Agent 查看原测试，各对照需一致，并另设无原测试条件。
- 运行目标可先考虑统一 JDK 17 构建、Java 8 风格源码，但当前 image 与
  CFG 对新语法的兼容未验证，不能宣称已解决。

本次只完成调研与建议；没有替换现有数据集，也没有预先调整论文数字。
