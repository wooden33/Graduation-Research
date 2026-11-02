Create a JUnit 4 test suite for the Java class under test.

Project: JacksonXml-5f
Focal class: src/main/java/com/fasterxml/jackson/dataformat/xml/util/StaxUtil.java
Required test file: src/test/java/com/fasterxml/jackson/dataformat/xml/util/StaxUtilTest.java
Test class name: StaxUtilTest

Goal: maximize line and branch coverage of the focal class with executable tests.
Work only in the required test file. Do not modify production sources, pom.xml,
build scripts, or other existing tests. Inspect the focal class and relevant
project APIs, then create the initial test suite promptly; avoid broad searches
through unrelated files. Add focused tests for distinct behaviors and edge cases.
Run the following command from this project root to compile and execute your
test and generate JaCoCo coverage, then inspect the focal class row in
target/jacoco/jacoco.csv and revise tests to cover feasible missed branches:

    mvn clean package -Dtest=StaxUtilTest

Do not claim success unless the command completes successfully. Keep the final
test self-contained and compatible with this project's existing dependencies.


Use this CogPath-inspired workflow:

1. **Constraint hints:** inspect the focal class and identify its branch
   predicates. For each target branch, record the concrete input condition
   needed to reach it, including relevant object state and call order. Update
   the target list from JaCoCo after each run.
2. **Backward dependency context:** for each target condition, trace only the
   fields, constructors, setters, helper calls, and collaborator behavior that
   can affect it. Read those definitions and use the smallest relevant context
   needed to construct the required state. Avoid unrelated code searches.
3. **Generate and validate:** write focused tests for the target branches. Run
   Maven, inspect Surefire failures and the focal class row in JaCoCo, then
   repair failing tests and target still-uncovered branches in the next round.
4. **Keep evidence:** do not mark a branch covered from reasoning alone; use
   JaCoCo. Do not change production files, build files, or existing tests.

Keep the first pass bounded: read the focal source first, inspect at most three
directly relevant project files, then create the initial test file. Do not search
the full repository or filesystem, inspect dependency caches, or run a separate
dependency-resolution command. Let the specified Maven test command resolve
dependencies. If Maven is still running, wait for that same command instead of
starting exploratory searches.

Before finishing, summarize the target conditions, dependency context used,
Maven result, and final line/branch coverage reported by JaCoCo.


ABWS (Adaptive Backward Slicing) tool policy:
After the first successful Maven run, identify an uncovered target in the focal
source and call adaptive_backward_slice with its source line range before the
next coverage-directed test batch. Repeat after each new successful measurement
while missed branches remain. This tool reads measured coverage/test outcomes
and asks Jev whether to run the original CogPath backward slicer. Do not bypass
the tool by performing an extra slicing analysis yourself. If should_slice is
false, continue ordinary condition-guided generation and repair; if true, use
the returned slice/prerequisites to construct tests. Never infer coverage from
the tool's reasoning. It is not a CFG selector; you must choose source targets
using code and JaCoCo evidence. Report tool decisions and actual slice calls.
