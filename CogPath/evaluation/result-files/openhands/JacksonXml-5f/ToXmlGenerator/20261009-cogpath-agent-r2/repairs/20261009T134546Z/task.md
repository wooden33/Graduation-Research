Continue the CogPath-inspired test-generation run for JacksonXml-5f::ToXmlGenerator.

The existing test file is src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java. The most recent Surefire report says:
{"errors": 50, "failures": 0, "report_found": true, "skipped": 0, "tests": 72}
These test methods failed:
testWriteFieldNameSerializableString
testWriteRawValueCharsAttribute
testWriteBinaryAttribute
testWriteBooleanMissingName
testWriteStringCharArrayVariants
testWriteStringUnwrappedCData
testWriteStringUnwrappedPlain
testWriteBooleanUnwrapped
testSetNextNameIfMissing
testInitGeneratorWithPrettyPrinter
testWriteStringAttribute
testCloseWithOpenArray
testWriteRepeatedFieldNameError
testWriteDoubleVariants
testInitGeneratorWith11Declaration
testWriteIntVariants
testWriteFieldNameNullNextName
testWriteFloatVariants
testInitGeneratorWithDeclaration
testWriteBigDecimalVariants
testWriteStartEndArrayPretty
testHandleEndObjectEmptyStack
testWriteRawValueSubstringAttribute
testWriteBooleanAttribute
testUnsupportedVariants
testWriteStartEndObjectPretty
testCloseWithOpenObject
testWriteLongVariants
testWriteRepeatedFieldName
testWriteEndObjectError
testWriteBinaryMissingName
testOverrideFormatFeatures
testWriteBigIntegerVariants
testFeatureAccessorsAndConfigure
testWriteFieldNameExpectedValue
testWriteEndObjectPrettyWithAttribute
testWriteRawValueMissingName
testWriteRawValueStringAttribute
testWriteBinaryAttributeEmpty
testCloseWithoutAutoCloseJsonContent
testWriteEndArrayError
testHandleStartObjectMissingName
testWriteStringMissingName
testWriteRawVariants
testWriteBinaryUnwrapped
testInRoot
testWriteFieldNameWithNextName
testWriteStringField
testWriteNullVariants
testWriteBinaryAttributeSubset

The earlier compiler diagnostics (if already resolved, ignore them) were:
No compiler diagnostics were recorded.

Use Surefire as the evidence. Preserve tests that passed. For each listed
failing method, make the smallest correction; if a method is fundamentally
invalid, remove only that method. Do not search dependencies or unrelated
source, and do not change production files, build files, or unrelated tests.
Then run `mvn clean package -Dtest=ToXmlGeneratorTest`. If the suite passes, inspect
JaCoCo and report measured line/branch coverage. Do not add new tests in this
validity-repair continuation.
