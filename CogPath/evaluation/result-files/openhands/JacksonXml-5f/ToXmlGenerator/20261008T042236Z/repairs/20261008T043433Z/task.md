Repair the generated test suite for JacksonXml-5f::ToXmlGenerator.

The existing test file is src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java. The last Maven run executed 94 tests
and reported 4 assertion failures and 7 errors. The
failing methods are: testWriteRawValueSerializableUnsupported, testWriteStringCharArrayUnwrapped, testInitGeneratorDeclarationAndPretty, testWriteRepeatedFieldName, testInitGenerator111, testWriteRawVariants, testWriteBinaryUnwrapped, testWriteRawUTF8Unsupported, testWriteUTF8Unsupported, testInitGeneratorDeclaration, testWriteStringCharArrayUnwrappedCData.

Work only in src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java. Do not edit production files, pom.xml, or other tests. Do
not create scratch Java programs, investigate repository history, or browse
unrelated source. Use the existing Surefire report and listed method names. Do
not inspect production implementations. First remove or correct only the listed
failing test methods; preserve every passing method. This is a validity repair
step, so report the number of removed tests. Run
`mvn clean package -Dtest=ToXmlGeneratorTest` immediately after the edit. If it still
fails, fix only the newly reported failing methods and rerun Maven. Once Maven
passes, report line and branch coverage for ToXmlGenerator from
target/jacoco/jacoco.csv. Do not add tests.
