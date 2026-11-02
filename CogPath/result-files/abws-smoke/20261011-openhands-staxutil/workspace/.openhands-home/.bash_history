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
ls /workspace && echo "---" && find /workspace -name "StaxUtil.java" -not -path "*/target/*"
cd /workspace && ls src/test/java/com/fasterxml/jackson/dataformat/xml/util/ 2>/dev/null; echo "---junit version---"; grep -n "junit" pom.xml | head; echo "---jackson-core version---"; grep -n -A2 "jackson-core\|<version>" pom.xml | head -40
cd /workspace && sed -n '110,170p' pom.xml; echo "=== JsonParser factory ==="; find ~/.m2 -name "jackson-core*.jar" 2>/dev/null | head
cd /workspace && ls src/test/java/com/fasterxml/jackson/dataformat/xml/ | head -30; echo "==="; grep -rn "XmlMapper\|JsonFactory" src/test/java/com/fasterxml/jackson/dataformat/xml/util/ 2>/dev/null | head
cd /workspace && find src/test -name "*.java" | head -20; echo "=== base test ==="; find src/test -name "XmlTestUtil*" -o -name "*BaseTest*" | head
cd /workspace && find src -type d | head -40; echo "=== all java count ==="; find src -name "*.java" | wc -l; echo "==="; find src -name "*.java" | grep -i test | head
cd /workspace && mvn -q dependency:build-classpath -Dmdep.outputFile=/tmp/cp.txt > /tmp/dep.log 2>&1; echo "exit=$?"; tail -3 /tmp/dep.log; CP=$(cat /tmp/cp.txt 2>/dev/null); echo "CP len ${#CP}"; echo "$CP" | tr ':' '\n' | grep -i "jackson-core\|jackson-annotations"
cd /workspace && ls src/main/java/com/fasterxml/jackson/dataformat/xml/; echo "=== XmlFactory head ==="; sed -n '1,60p' src/main/java/com/fasterxml/jackson/dataformat/xml/XmlFactory.java
mkdir -p /workspace/src/test/java/com/fasterxml/jackson/dataformat/xml/util && echo created
exit
