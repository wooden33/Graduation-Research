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
cd /workspace && ls && cat pom.xml | head -80
cd /workspace && wc -l src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && grep -n "public \|protected \|private " src/main/java/com/fasterxml/jackson/dataformat/xml/ser/ToXmlGenerator.java
cd /workspace && ls src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ 2>/dev/null; ls src/test/java/com/fasterxml/jackson/dataformat/xml/ | head; grep -rn "class XmlTestUtil" src/test/java | head
cd /workspace && ls src/test/java/com/fasterxml/jackson/dataformat/xml/ser/ && echo "---" && ls src/test/java/com/fasterxml/jackson/dataformat/xml/ && echo "---HELPERS---" && find src/test -name "XmlTestUtil.java" -o -name "XmlFactory.java" | head
cd /workspace && find src/test -type f | head -50 && echo "---MAIN XML---" && ls src/main/java/com/fasterxml/jackson/dataformat/xml/
cd /workspace && sed -n '80,220p' pom.xml
cd /workspace && grep -n "public XMLStreamWriter createXMLStreamWriter\|public JsonGenerator createGenerator\|XmlFactory(" src/main/java/com/fasterxml/jackson/dataformat/xml/XmlFactory.java | head -30
cd /workspace && grep -n "createGenerator\|_createGenerator\|ToXmlGenerator" src/main/java/com/fasterxml/jackson/dataformat/xml/XmlFactory.java
cd /workspace && sed -n '236,300p' src/main/java/com/fasterxml/jackson/dataformat/xml/XmlMapper.java
exit
