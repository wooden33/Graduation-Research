Create a JUnit 4 test suite for the Java class under test.

Project: Csv-16f
Focal class: src/main/java/org/apache/commons/csv/CSVParser.java
Required test file: src/test/java/org/apache/commons/csv/CSVParserTest.java
Test class name: CSVParserTest

Goal: maximize line and branch coverage of the focal class with executable tests.
Work only in the required test file. Do not modify production sources, pom.xml,
build scripts, or other existing tests. Inspect the focal class and relevant
project APIs, then create the initial test suite promptly; avoid broad searches
through unrelated files. Add focused tests for distinct behaviors and edge cases.
Run the following command from this project root to compile and execute your
test and generate JaCoCo coverage, then inspect the focal class row in
target/jacoco/jacoco.csv and revise tests to cover feasible missed branches:

    mvn clean package -Dtest=CSVParserTest

Do not claim success unless the command completes successfully. Keep the final
test self-contained and compatible with this project's existing dependencies.
