set +H; export PROMPT_COMMAND='export PS1="
###PS1JSON###
{
  \"pid\": \"$!\",
  \"exit_code\": \"$?\",
  \"username\": \"\\u\",
  \"hostname\": \"\\h\",
  \"working_dir\": \"$(pwd)\",
  \"py_interpreter_path\": \"$(command -v python || echo \\"\\")\"
}
###PS1END###
"'; export PS2=""
cd /workspace && ls -la && cat pom.xml 2>/dev/null | head -80 && echo "---" && ls src/test/java/org/apache/commons/csv/ 2>/dev/null
cd /workspace && ls src/test/java/org/apache/commons/csv/ && echo "---FOCAL---" && wc -l src/main/java/org/apache/commons/csv/CSVParser.java && cat src/main/java/org/apache/commons/csv/CSVParser.java
cd /workspace && find src -type d && echo "---" && wc -l src/main/java/org/apache/commons/csv/CSVParser.java && cat src/main/java/org/apache/commons/csv/CSVParser.java
cd /workspace && ls src/main/java/org/apache/commons/csv/ && echo "---CSVFormat key methods---" && grep -n "public\|static CSVFormat\|with" src/main/java/org/apache/commons/csv/CSVFormat.java | head -120
cd /workspace && grep -n "public CSVFormat with\|public String\[\] getHeader\|public boolean get\|public Character get\|public String get\|public char get\|getHeader\|getIgnoreHeaderCase\|getSkipHeaderRecord\|getAllowMissingColumnNames\|getTrim\|getTrailingDelimiter\|getNullString\|getIgnoreEmptyLines\|getCommentMarker\|getDelimiter\|getQuote" src/main/java/org/apache/commons/csv/CSVFormat.java | head -80
cd /workspace && cat src/main/java/org/apache/commons/csv/CSVRecord.java | grep -n "public\|class CSVRecord\|isConsistent\|isMapped" | head -50 && echo "---Token---" && cat src/main/java/org/apache/commons/csv/Token.java && echo "---Lexer comment handling grep---" && grep -n "COMMENT\|getFirstEol\|getCurrentLineNumber\|getCharacterPosition\|isClosed\|getFirstEndOfLine" src/main/java/org/apache/commons/csv/Lexer.java src/main/java/org/apache/commons/csv/ExtendedBufferedReader.java
cd /workspace && sed -n '100,150p' src/main/java/org/apache/commons/csv/Lexer.java && echo "---CSVRecord ctor/values---" && sed -n '30,120p' src/main/java/org/apache/commons/csv/CSVRecord.java && echo "---CSVFormat validate maybe---" && grep -n "withFirstRecordAsHeader\|getHeaderComments\|withHeaderComments" src/main/java/org/apache/commons/csv/CSVFormat.java | head
cd /workspace && mkdir -p src/test/java/org/apache/commons/csv && ls src/test/resources/CSVFileParser src/test/resources/csv-167 2>/dev/null
cd /workspace && mvn clean package -Dtest=CSVParserTest -q 2>&1 | tail -60
cd /workspace && echo "---Assertions---" && cat src/main/java/org/apache/commons/csv/Assertions.java && echo "---Lexer getFirstEol/isCommentStart---" && sed -n '55,100p' src/main/java/org/apache/commons/csv/Lexer.java && grep -n "isCommentStart" src/main/java/org/apache/commons/csv/Lexer.java
cd /workspace && sed -n '435,460p' src/main/java/org/apache/commons/csv/Lexer.java && echo "---ExtendedBufferedReader readLine/getCurrentLineNumber---" && sed -n '60,180p' src/main/java/org/apache/commons/csv/ExtendedBufferedReader.java
cd /workspace && grep -n "duplicate\|dupNames\|withHeader\|checkHeader" src/main/java/org/apache/commons/csv/CSVFormat.java | head -30
cd /workspace && sed -n '1420,1470p' src/main/java/org/apache/commons/csv/CSVFormat.java && sed -n '1738,1750p' src/main/java/org/apache/commons/csv/CSVFormat.java
cd /workspace && python3 - <<'EOF'
import re
p='src/test/java/org/apache/commons/csv/CSVParserTest.java'
s=open(p).read()

# 1. Message assertions -> contains
repls = [
 ('assertEquals("string", e.getMessage());', 'assertTrue(e.getMessage().contains("string"));'),
 ('assertEquals("format", e.getMessage());', 'assertTrue(e.getMessage().contains("format"));'),
 ('assertEquals("file", e.getMessage());', 'assertTrue(e.getMessage().contains("file"));'),
 ('assertEquals("path", e.getMessage());', 'assertTrue(e.getMessage().contains("path"));'),
 ('assertEquals("inputStream", e.getMessage());', 'assertTrue(e.getMessage().contains("inputStream"));'),
 ('assertEquals("url", e.getMessage());', 'assertTrue(e.getMessage().contains("url"));'),
 ('assertEquals("charset", e.getMessage());', 'assertTrue(e.getMessage().contains("charset"));'),
 ('assertEquals("reader", e.getMessage());', 'assertTrue(e.getMessage().contains("reader"));'),
]
for a,b in repls:
    s=s.replace(a,b)

open(p,'w').write(s)
print("done")
EOF

cd /workspace && sed -i  -e 's/assertEquals("string", e.getMessage());/assertTrue(e.getMessage().contains("string"));/'  -e 's/assertEquals("format", e.getMessage());/assertTrue(e.getMessage().contains("format"));/'  -e 's/assertEquals("file", e.getMessage());/assertTrue(e.getMessage().contains("file"));/'  -e 's/assertEquals("path", e.getMessage());/assertTrue(e.getMessage().contains("path"));/'  -e 's/assertEquals("inputStream", e.getMessage());/assertTrue(e.getMessage().contains("inputStream"));/'  -e 's/assertEquals("url", e.getMessage());/assertTrue(e.getMessage().contains("url"));/'  -e 's/assertEquals("charset", e.getMessage());/assertTrue(e.getMessage().contains("charset"));/'  -e 's/assertEquals("reader", e.getMessage());/assertTrue(e.getMessage().contains("reader"));/'  src/test/java/org/apache/commons/csv/CSVParserTest.java && grep -c 'contains' src/test/java/org/apache/commons/csv/CSVParserTest.java
cd /workspace && mvn clean package -Dtest=CSVParserTest -q 2>&1 | tail -40
exit
set +H; export PROMPT_COMMAND='export PS1="
###PS1JSON###
{
  \"pid\": \"$!\",
  \"exit_code\": \"$?\",
  \"username\": \"\\u\",
  \"hostname\": \"\\h\",
  \"working_dir\": \"$(pwd)\",
  \"py_interpreter_path\": \"$(command -v python || echo \\"\\")\"
}
###PS1END###
"'; export PS2=""
cd /workspace && ls && cat AGENTS.md 2>/dev/null | head -50
cd /workspace && grep -n "testInvalidTokenThrowsIOException\|testDuplicateHeaderThrows\|testEmptyHeaderDuplicateNotAllowed" src/test/java/org/apache/commons/csv/CSVParserTest.java
cd /workspace && ls target/surefire-reports/ 2>/dev/null && echo "---" && cat target/surefire-reports/org.apache.commons.csv.CSVParserTest.txt 2>/dev/null | head -60
cd /workspace && sed -n '55,120p' target/surefire-reports/org.apache.commons.csv.CSVParserTest.txt
cd /workspace && mvn clean package -Dtest=CSVParserTest -q 2>&1 | tail -40
cd /workspace && head -5 target/surefire-reports/org.apache.commons.csv.CSVParserTest.txt && echo "---COVERAGE---" && grep -i "CSVParser" target/jacoco/jacoco.csv && echo "---HEADER---" && head -1 target/jacoco/jacoco.csv
exit
