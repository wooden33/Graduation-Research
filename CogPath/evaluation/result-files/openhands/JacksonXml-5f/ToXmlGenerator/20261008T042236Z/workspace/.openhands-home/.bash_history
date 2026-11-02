        gen.setNextName(new QName("bd2"));
        gen.writeNumber(new BigDecimal("2.50"));
        gen.setNextIsUnwrapped(false);

        gen.setNextName(new QName("bd3"));
        gen.writeNumber(new BigDecimal("3.50"));
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("bd1="));
        assertTrue(out.contains("<bd3>3.50</bd3>"));
    }

    @Test
    public void testWriteBigDecimalPlain() throws IOException {
        createGenerator();
        gen.enable(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN);
        gen.setNextName(new QName("root"));
        gen.writeStartObject();

        gen.setNextIsAttribute(true);
        gen.setNextName(new QName("bd1"));
        gen.writeNumber(new BigDecimal("1.50"));

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.setNextName(new QName("bd2"));
        gen.writeNumber(new BigDecimal("2.50"));
        gen.setNextIsUnwrapped(false);

        gen.setNextName(new QName("bd3"));
        gen.writeNumber(new BigDecimal("3.50"));
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("bd1=\"1.50\""));
        assertTrue(out.contains("<bd3>3.50</bd3>"));
    }

    @Test
    public void testWriteBigDecimalPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("bd"));
        gen.writeNumber(new BigDecimal("1.25"));
        gen.close();
        assertTrue(xml().contains("<bd>1.25</bd>"));
    }

    @Test
    public void testWriteBigDecimalNull() throws IOException {
        createGenerator();
        gen.setNextName(new QName("bd"));
        gen.writeNumber((BigDecimal) null);
        gen.close();
        assertTrue(xml().contains("<bd"));
    }

    @Test
    public void testWriteBigDecimalMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeNumber(new BigDecimal("1.0"));
            fail();
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteBigIntegerVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();

        gen.setNextIsAttribute(true);
        gen.setNextName(new QName("bi1"));
        gen.writeNumber(BigInteger.TEN);

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.setNextName(new QName("bi2"));
        gen.writeNumber(BigInteger.ONE);
        gen.setNextIsUnwrapped(false);

        gen.setNextName(new QName("bi3"));
        gen.writeNumber(BigInteger.valueOf(42));
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("bi1=\"10\""));
        assertTrue(out.contains("<bi3>42</bi3>"));
    }

    @Test
    public void testWriteBigIntegerPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("bi"));
        gen.writeNumber(BigInteger.valueOf(3));
        gen.close();
        assertTrue(xml().contains("<bi>3</bi>"));
    }

    @Test
    public void testWriteBigIntegerNull() throws IOException {
        createGenerator();
        gen.setNextName(new QName("bi"));
        gen.writeNumber((BigInteger) null);
        gen.close();
        assertTrue(xml().contains("<bi"));
    }

    @Test
    public void testWriteBigIntegerMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeNumber(BigInteger.ONE);
            fail();
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteNumberString() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        gen.writeNumber("12345");
        gen.close();
        assertEquals("<a>12345</a>", xml());
    }

    /*
    /**********************************************************
    /* flush / close
    /**********************************************************
     */

    @Test
    public void testFlush() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        gen.writeString("v");
        gen.flush();
        gen.close();
        assertTrue(xml().contains("<a>v</a>"));
    }

    @Test
    public void testCloseAutoClosesJsonContent() throws IOException {
        // open an object and array, do not close them; close() should auto-close
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.writeFieldName("items");
        gen.writeStartArray();
        gen.writeString("a");
        gen.close();
        String out = xml();
        assertTrue(out.contains("</root>"));
    }

    @Test
    public void testFlushDisabled() throws IOException {
        // disable FLUSH_PASSED_TO_STREAM to cover the false branch
        createGenerator();
        gen.disable(JsonGenerator.Feature.FLUSH_PASSED_TO_STREAM);
        gen.setNextName(new QName("a"));
        gen.writeString("v");
        gen.flush();
        gen.close();
        assertTrue(xml().contains("<a>v</a>"));
    }

    @Test
    public void testCloseAutoCloseTargetDisabled() throws IOException {
        createGenerator();
        gen.disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);
        gen.disable(JsonGenerator.Feature.AUTO_CLOSE_JSON_CONTENT);
        gen.setNextName(new QName("a"));
        gen.writeString("v");
        gen.close();
        assertTrue(xml().contains("<a>v</a>"));
    }

    @Test
    public void testEnableStdFeature() throws IOException {
        createGenerator();
        gen.enable(JsonGenerator.Feature.QUOTE_NON_NUMERIC_NUMBERS);
        assertTrue(gen.isEnabled(JsonGenerator.Feature.QUOTE_NON_NUMERIC_NUMBERS));
    }
}
JAVAEOF

wc -l /tmp/tg_part7.java
cd /workspace && cat /tmp/tg_part1.java /tmp/tg_part2.java /tmp/tg_part3.java /tmp/tg_part4.java /tmp/tg_part5.java /tmp/tg_part6.java /tmp/tg_part7.java > src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && wc -l src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && grep -c "@Test" src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && mvn clean package -Dtest=ToXmlGeneratorTest -q 2>&1 | tail -80
cd /workspace && sed -n '1,60p' target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt
cd /workspace && cat > /tmp/Probe.java <<'EOF'
import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import javax.xml.namespace.QName;
import java.io.*;
public class Probe {
  public static void main(String[] a) throws Exception {
    XmlFactory f = new XmlFactory();
    StringWriter w = new StringWriter();
    ToXmlGenerator g = (ToXmlGenerator) f.createGenerator(w);
    g.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
    g.initGenerator();
    g.setNextName(new QName("a"));
    g.writeStartObject();
    g.writeFieldName("x");
    g.writeString("b");
    g.writeEndObject();
    g.close();
    System.out.println("OUT=["+w.toString()+"]");
  }
}
EOF

javac -cp "target/classes:$(find ~/.m2 -name 'jackson-core-2.9*.jar' | head -1):$(find ~/.m2 -name 'woodstox-core-5.0.3.jar' | head -1):$(find ~/.m2 -name 'stax2-api-3.1.4.jar' | head -1)" -d /tmp /tmp/Probe.java && java -cp "/tmp:target/classes:$(find ~/.m2 -name 'jackson-core-2.9*.jar' | head -1):$(find ~/.m2 -name 'jackson-annotations-2.9*.jar'|head -1):$(find ~/.m2 -name 'woodstox-core-5.0.3.jar' | head -1):$(find ~/.m2 -name 'stax2-api-3.1.4.jar' | head -1)" Probe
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
pwd && ls && git log --oneline -5 2>/dev/null | head -20
ls target/surefire-reports/ 2>/dev/null | head -50; echo "---"; ls target/jacoco/ 2>/dev/null
cat target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt | head -80
wc -l src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java; grep -c "@Test" src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cat target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt | tail -100
grep -n "public void test\|private \|protected " src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
sed -n '220,260p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
find src/main -name ToXmlGenerator.java; wc -l src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
sed -n '377,530p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
sed -n '1080,1180p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
grep -n "setNextIsAttribute\|setNextIsUnwrapped\|setNextIsCData\|_nextIsAttribute\|_nextIsUnwrapped\|_nextIsCData\|_verifyValueWrite\|_handleStartObject\|writeFieldName" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | head -60
sed -n '400,575p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
find / -name "ToXmlGeneratorTest.java" 2>/dev/null | grep -v workspace; echo "---"; git --no-pager log --oneline -5 -- src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
grep -rn "setNextIsAttribute\|writeFieldName" src/test/java/ | grep -v ToXmlGeneratorTest | head -30
ls src/test/java/com/fasterxml/jackson/dataformat/xml/ser/; echo "==="; grep -rln "setNextIsAttribute\|writeStartObject" src/test/java/ | head
grep -rn "setNextIsAttribute\|setNextName" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/*.java | grep -v ToXmlGenerator.java
sed -n '160,220p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/XmlBeanSerializerBase.java
grep -oP 'testcase name="\K[^"]+(?=" classname="com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest")' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml | head; echo "=== failures/errors ==="; python3 - <<'EOF'
import xml.etree.ElementTree as ET
t=ET.parse('target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml')
r=t.getroot()
for tc in r.iter('testcase'):
    for child in tc:
        if child.tag in ('failure','error'):
            print(tc.get('name'), '::', child.tag, '::', (child.get('message') or '')[:80])
            break
EOF

awk '/<testcase name="[^"]*" classname="com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest"/{name=$0; sub(/.*name="/,"",name); sub(/" classname.*/,"",name)} /<failure|<error/{print name}' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml
grep -oP '^test\w+\(com\.fasterxml\.jackson\.dataformat\.xml\.ser\.ToXmlGeneratorTest\)' target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt | sed 's/(.*//'
sed -n '520,680p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
grep -n "initGenerator\|_xmlWriter\|_stax2Emulation\|_initialized\|writeStartElement\|XMLStreamWriter" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | head -40
sed -n '230,330p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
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
cd /workspace && ls target/surefire-reports/ 2>/dev/null | head -20 && echo "---" && ls src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && grep -o 'tests="[0-9]*" errors="[0-9]*"[^>]*failures="[0-9]*"' target/surefire-reports/TEST-*.xml 2>/dev/null; echo "==="; ls target/jacoco/ 2>/dev/null
cd /workspace && grep -o 'testcase name="[^"]*"[^>]*>[^<]*<\(error\|failure\)' target/surefire-reports/TEST-*.xml | sed 's/\[CDATA\[//' | head -60
cd /workspace && grep -B2 -A6 '<error\|<failure' target/surefire-reports/TEST-*.xml | grep -o 'name="[^"]*"\|message="[^"]*"' | head -80
cd /workspace && wc -l src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && grep -n "writeFieldName\|writeStartObject\|createGenerator\|XmlFactory\|void test" src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java | head -80
cd /workspace && sed -n '24,60p;153,220p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && sed -n '377,470p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && find . -name ToXmlGenerator.java -not -path '*/target/*' | head; echo "==="; grep -n "handleMissingName\|writeFieldName\|writeString(\|public void writeString\|setNextIsAttribute\|_nextIsAttribute\|_nextName\|writeStartObject" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | head -60
cd /workspace && sed -n '570,620p;500,570p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n "handleMissingName\|Can not write\|expecting field name\|_writeContext.writeValue" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | head -40
cd /workspace && python3 -c "
import re
x=open('target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml').read()
for m in re.finditer(r'<testcase name=\"([^\"]+)\"[^>]*>\s*<(error|failure)', x):
    print(m.group(2), m.group(1))
"
cd /workspace && grep -oE '<testcase name="[^"]*"' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml > /tmp/all.txt; grep -oE 'testcase name="[^"]*"[^>]*>(<error|<failure)' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml | grep -oE 'name="[^"]*"'
cd /workspace && awk '/<testcase/{name=$0} /<(error|failure)/{print substr(name, index(name,"name=\""))}' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml | sed 's/name="//;s/".*//' | sort
cd /workspace && sed -n '110,155p;240,377p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && grep -A5 'testInitGenerator111\|testInitGeneratorDeclaration"' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml | head -30
cd /workspace && sed -n '1120,1135p;1210,1240p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n "initGenerator\|WRITE_XML_DECLARATION\|_xmlWriter.writeStartDocument" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java; echo "==="; sed -n '/public void initGenerator/,/^    }/p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n "_formatFeatures\|formatFeatures" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | head; echo "==="; grep -rn "class XmlFactory" src/main/java/ ; echo "==="; grep -n "_formatFeatures\|setFormatFeatures\|super(" src/main/java/com/fasterxml/jackson/dataformat/xml/XmlFactory.java | head
cd /workspace && sed -n '470,720p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && sed -n '405,450p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && sed -n '720,960p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && perl -0777 -i -pe 's/(gen\.setNextIsAttribute\(true\);\n(\s*))gen\.setNextName\(new QName\("([^"]+)"\)\);/$1gen.writeFieldName("$3");/g' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && grep -n 'setNextIsAttribute(true)' -A1 src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && grep -n 'setNextIsUnwrapped(true)' -A3 src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && perl -0777 -i -pe 's/(gen\.setNextIsUnwrapped\(true\);\n(\s*))gen\.setNextName\(new QName\("(b2|n2|i2|l2|d2|f2|bd2|bi2)"\)\);/$1gen.writeFieldName("$3");/g' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && grep -n 'writeFieldName("b2"\|writeFieldName("i2"\|writeFieldName("bi2"' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && grep -n 'setNextName(new QName("b3"\|setNextName(new QName("n3"\|setNextName(new QName("i3"\|setNextName(new QName("l3"\|setNextName(new QName("d3"\|setNextName(new QName("f3"\|setNextName(new QName("bd3"\|setNextName(new QName("bi3"\|setNextName(new QName("bd' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && sed -n '1020,1145p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && perl -0777 -i -pe 's/(\n(\s*))gen\.setNextName\(new QName\("(b3|n3|i3|l3|d3|f3|bd3|bi3)"\)\);/$1gen.writeFieldName("$3");/g' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && grep -n 'writeFieldName("b3"\|writeFieldName("bi3"\|writeFieldName("bd3"\|\bwriteFieldName("n3"' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && sed -n '397,477p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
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
cd /workspace && ls && echo "---" && ls target/surefire-reports/ 2>/dev/null | head -20
cd /workspace && wc -l src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && ls target/jacoco/ 2>/dev/null
cd /workspace && grep -E 'testcase|<failure|<error' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml | grep -B1 -E '<failure|<error' | head -80
cd /workspace && grep -n 'testWriteRawValueSerializableUnsupported\|testWriteStringCharArrayUnwrapped\|testInitGeneratorDeclarationAndPretty\|testWriteRepeatedFieldName\|testInitGenerator111\|testWriteRawVariants\|testWriteBinaryUnwrapped\|testWriteRawUTF8Unsupported\|testWriteUTF8Unsupported\|testInitGeneratorDeclaration\b\|testWriteStringCharArrayUnwrappedCData' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && find . -name ToXmlGenerator.java -not -path '*/target/*'
cd /workspace && grep -n 'initGenerator\|writeRawUTF8String\|writeUTF8String\|writeUTF8\|writeRepeatedFieldName\|writeString(char\|writeBinary\|_finishWriteString\|writeRawValue\|writeRaw(' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n '_reportUnsupportedOperation\|_stax2Emulation\|checkNextIsUnwrapped\|void writeString(String' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n 'writeStartObject\|_reportUnsupportedOperation' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | head; echo ---; sed -n '1224,1250p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n '_reportUnsupportedOperation' -A8 src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | grep -A8 'void _reportUnsupportedOperation\|protected.*_reportUnsupported'
cd /workspace && grep -rn '_reportUnsupportedOperation' src/main/java/ | grep -i 'void\|protected\|private'
cd /workspace && grep -rn '_reportUnsupportedOperation' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ | grep -v 'writeRaw\|writeUTF8\|writeString' ; echo ---; grep -rn 'UnsupportedOperation' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && sed -n '1,60p' target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt | grep -A15 'testInitGeneratorDeclaration\b'
cd /workspace && grep -A15 'name="testInitGeneratorDeclaration"' target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml
cd /workspace && grep -n 'testWriteStringCharArrayUnwrapped\b' -A14 target/surefire-reports/TEST-com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.xml | head -20
cd /workspace && grep -rn '<?xml' src/test/java | head -20
cd /workspace && cat > /tmp/Scratch.java <<'EOF'
import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import javax.xml.namespace.QName;
import java.io.StringWriter;
public class Scratch {
  public static void main(String[] a) throws Exception {
    StringWriter w = new StringWriter();
    ToXmlGenerator g = (ToXmlGenerator) new XmlFactory().createGenerator(w);
    g.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
    g.initGenerator();
    g.setNextName(new QName("a"));
    g.writeStartObject();
    g.writeStringField("x","b");
    g.writeEndObject();
    g.close();
    System.out.println("OUT=["+w.toString()+"]");
  }
}
EOF

CP=$(cat target/classpath.txt 2>/dev/null); if [ -z "$CP" ]; then mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt >/dev/null 2>&1; CP=$(cat target/classpath.txt); fi
javac -cp "target/classes:$CP" -d /tmp /tmp/Scratch.java && java -cp "/tmp:target/classes:$CP" Scratch
cd /workspace && CP=$(cat target/classpath.txt); ls -la target/classes/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.class 2>/dev/null; javac -cp "target/classes:$CP" -d /tmp /tmp/Scratch.java 2>&1 | head; java -cp "/tmp:target/classes:$CP" Scratch 2>&1 | head
cd /workspace && mvn -v 2>&1 | head -5; echo ---; ls $JAVA_HOME/bin 2>/dev/null | head; echo "JAVA_HOME=$JAVA_HOME"; which mvn
cd /workspace && CP=$(cat target/classpath.txt); /opt/java/openjdk/bin/javac -cp "target/classes:$CP" -d /tmp /tmp/Scratch.java && /opt/java/openjdk/bin/java -cp "/tmp:target/classes:$CP" Scratch
cd /workspace && cat > /tmp/Scratch2.java <<'EOF'
import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import javax.xml.namespace.QName;
import java.io.StringWriter;
public class Scratch2 {
  static void p(String s) throws Exception {
    StringWriter w = new StringWriter();
    ToXmlGenerator g = (ToXmlGenerator) new XmlFactory().createGenerator(w);
    if (s.equals("rep")) {
      g.setNextName(new QName("root")); g.writeStartObject();
      g.writeFieldName("a"); g.writeString("x");
      g.writeRepeatedFieldName(); g.writeString("y");
      g.writeEndObject();
    } else if (s.equals("unw")) {
      g.setNextName(new QName("root")); g.writeStartObject();
      g.setNextIsUnwrapped(true); g.writeString("xyz");
      g.writeEndObject();
    }
    g.close();
    System.out.println(s+" OUT=["+w.toString()+"]");
  }
  public static void main(String[] a) throws Exception { p("rep"); p("unw"); }
}
EOF

CP=$(cat target/classpath.txt); /opt/java/openjdk/bin/javac -cp "target/classes:$CP" -d /tmp /tmp/Scratch2.java && /opt/java/openjdk/bin/java -cp "/tmp:target/classes:$CP" Scratch2
cd /workspace && CP=$(cat target/classpath.txt); /opt/java/openjdk/bin/javac -cp "target/classes:$CP" -d /tmp /tmp/Scratch2.java && /opt/java/openjdk/bin/java -cp "/tmp:target/classes:$CP" Scratch2
cd /workspace && cat > /tmp/Scratch3.java <<'EOF'
import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import javax.xml.namespace.QName;
import java.io.StringWriter;
public class Scratch3 {
  static StringWriter w; static ToXmlGenerator g;
  static void init() throws Exception {
    w = new StringWriter();
    g = (ToXmlGenerator) new XmlFactory().createGenerator(w);
  }
  public static void main(String[] a) throws Exception {
    init();
    g.setNextName(new QName("root")); g.writeStartObject();
    g.writeFieldName("a"); g.setNextIsUnwrapped(true); g.writeString("xyz");
    g.writeEndObject(); g.close();
    System.out.println("unwStr=["+w.toString()+"]");

    init();
    g.setNextName(new QName("root")); g.writeStartObject();
    g.writeFieldName("a"); g.setNextIsUnwrapped(true); g.setNextIsCData(true); g.writeString("cdata".toCharArray(),0,5);
    g.writeEndObject(); g.close();
    System.out.println("unwCData=["+w.toString()+"]");

    init();
    g.setNextName(new QName("root")); g.writeStartObject();
    g.writeFieldName("a"); g.setNextIsUnwrapped(true);
    g.writeBinary(com.fasterxml.jackson.core.Base64Variants.getDefaultVariant(), new byte[]{1,2,3},0,3);
    g.writeEndObject(); g.close();
    System.out.println("unwBin=["+w.toString()+"]");

    init();
    g.setNextName(new QName("root")); g.writeStartObject();
    g.writeRaw("<a/>"); g.writeRaw("xx<a/>yy",2,5); g.writeRaw("xx<a/>yy".toCharArray(),2,5); g.writeRaw('!');
    g.writeEndObject(); g.close();
    System.out.println("raw=["+w.toString()+"]");

    init();
    g.setNextName(new QName("root")); g.writeStartObject();
    g.writeFieldName("a"); g.setNextIsAttribute(true); g.writeRawValue("v");
    g.writeEndObject(); g.close();
    System.out.println("rawValAttr=["+w.toString()+"]");
  }
}
EOF

CP=$(cat target/classpath.txt); /opt/java/openjdk/bin/javac -cp "target/classes:$CP" -d /tmp /tmp/Scratch3.java && /opt/java/openjdk/bin/java -cp "/tmp:target/classes:$CP" Scratch3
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
cd /workspace && mvn clean package -Dtest=ToXmlGeneratorTest 2>&1 | tail -80
cd /workspace && sed -n '600,700p;800,850p;1150,1200p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n "initGenerator\|WRITE_XML_1_1\|WRITE_XML_DECLARATION" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java | head -40
cd /workspace && sed -n '185,230p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java && echo "---RAWSER---" && grep -n "writeRawValue(SerializableString\|writeRaw(SerializableString\|public void writeRaw" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && sed -n '749,810p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n "writeRepeatedFieldName" src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java && sed -n '380,440p' src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && sed -n '1,80p' target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt 2>/dev/null | head -120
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
cd /workspace && ls && cat src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java | head -100
cd /workspace && ls target/surefire-reports/ 2>/dev/null && echo "---" && cat target/surefire-reports/*ToXmlGeneratorTest.txt 2>/dev/null | head -120
cd /workspace && wc -l src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java && grep -n "testWriteRawValueSerializableUnsupported\|testWriteStringCharArrayUnwrapped\|testInitGeneratorDeclarationAndPretty\|testWriteRepeatedFieldName\|testInitGenerator111\|testWriteRawVariants\|testWriteBinaryUnwrapped\|testWriteRawUTF8Unsupported\|testWriteUTF8Unsupported\|testInitGeneratorDeclaration\b\|testWriteStringCharArrayUnwrappedCData" src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && sed -n '108,145p;198,212p;455,485p;535,555p;625,650p;720,735p' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java | cat -n
cd /workspace && awk 'NR>=106 && NR<=146 {printf "%d: %s\n", NR, $0}' src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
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
cd /workspace && ls && find . -name "ToXmlGeneratorTest.java" -path "*xml*" 2>/dev/null
cd /workspace && find . -name "*ToXmlGeneratorTest*.txt" 2>/dev/null; ls target/surefire-reports/ 2>/dev/null | head -50
cd /workspace && cat target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt
cd /workspace && grep -n "testWriteRawValueSerializableUnsupported\|testWriteStringCharArrayUnwrapped\|testWriteRepeatedFieldName\|testWriteRawVariants\|testWriteBinaryUnwrapped\|testWriteRawUTF8Unsupported\|testWriteUTF8Unsupported\|testWriteStringCharArrayUnwrappedCData" src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGeneratorTest.java
cd /workspace && mvn clean package -Dtest=ToXmlGeneratorTest 2>&1 | tail -40
cd /workspace && grep -h "Tests run" target/surefire-reports/com.fasterxml.jackson.dataformat.xml.ser.ToXmlGeneratorTest.txt; head -1 target/jacoco/jacoco.csv; grep "ToXmlGenerator" target/jacoco/jacoco.csv
exit
