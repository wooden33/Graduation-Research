Repair the generated test suite for JacksonXml-5f::ToXmlGenerator.

The existing test file is src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java. The last Maven run executed 94 tests
and reported 4 assertion failures and 7 errors. The
failing methods are: testWriteRawValueSerializableUnsupported, testWriteStringCharArrayUnwrapped, testInitGeneratorDeclarationAndPretty, testWriteRepeatedFieldName, testInitGenerator111, testWriteRawVariants, testWriteBinaryUnwrapped, testWriteRawUTF8Unsupported, testWriteUTF8Unsupported, testInitGeneratorDeclaration, testWriteStringCharArrayUnwrappedCData.

Work only in src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java. Do not edit production files, pom.xml, or other tests. Do
not create scratch Java programs, investigate repository history, or browse
unrelated source. Use the existing Surefire report and the listed test methods
to make the smallest corrections needed. If a method tests an operation that
ToXmlGenerator explicitly does not support, remove that test method. Preserve
passing tests. Run `mvn clean package -Dtest=ToXmlGeneratorTest` within your first
three tool actions. If it still fails, inspect only the new failing methods,
make one focused correction, and rerun Maven. Once Maven passes, report the
line and branch coverage for ToXmlGenerator from target/jacoco/jacoco.csv. Do not
add more tests after the first successful run.
