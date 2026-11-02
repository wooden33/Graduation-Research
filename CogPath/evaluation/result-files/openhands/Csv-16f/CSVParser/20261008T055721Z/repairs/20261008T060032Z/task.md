Repair the generated test suite for Csv-16f::CSVParser.

The existing test file is src/test/java/org/apache/commons/csv/CSVParserTest.java. The last Maven run executed 56 tests
and reported 3 assertion failures and 0 errors. The
failing methods are: testInvalidTokenThrowsIOException, testDuplicateHeaderThrows, testEmptyHeaderDuplicateNotAllowed.

Work only in src/test/java/org/apache/commons/csv/CSVParserTest.java. Do not edit production files, pom.xml, or other tests. Do
not create scratch Java programs, investigate repository history, or browse
unrelated source. Use the existing Surefire report and listed method names. Do
not inspect production implementations. First remove or correct only the listed
failing test methods; preserve every passing method. This is a validity repair
step, so report the number of removed tests. Run
`mvn clean package -Dtest=CSVParserTest` immediately after the edit. If it still
fails, fix only the newly reported failing methods and rerun Maven. Once Maven
passes, report line and branch coverage for CSVParser from
target/jacoco/jacoco.csv. Do not add tests.
