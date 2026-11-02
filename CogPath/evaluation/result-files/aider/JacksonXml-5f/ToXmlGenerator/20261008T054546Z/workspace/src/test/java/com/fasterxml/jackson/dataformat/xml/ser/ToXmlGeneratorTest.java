package com.fasterxml.jackson.dataformat.xml.ser;

import java.io.StringWriter;

import javax.xml.stream.XMLStreamWriter;

import org.junit.Test;

import com.ctc.wstx.stax.WstxOutputFactory;
import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.util.BufferRecycler;

import static org.junit.Assert.*;

public class ToXmlGeneratorTest
{
    private final WstxOutputFactory _xmlFactory = new WstxOutputFactory();

    private ToXmlGenerator _generator(StringWriter sw) throws Exception
    {
        XMLStreamWriter xmlWriter = _xmlFactory.createXMLStreamWriter(sw);
        IOContext ctxt = new IOContext(new BufferRecycler(), sw, false);
        return new ToXmlGenerator(ctxt, 0, 0, null, xmlWriter);
    }

    private String _write(ToXmlGenerator gen, StringWriter sw) throws Exception
    {
        gen.close();
        return sw.toString();
    }

    // Feature enum tests

    @Test
    public void testFeatureDefaults() {
        assertEquals(0, ToXmlGenerator.Feature.collectDefaults());
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_DECLARATION.enabledByDefault());
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_1_1.enabledByDefault());
    }

    @Test
    public void testFeatureMasks() {
        int mask = ToXmlGenerator.Feature.WRITE_XML_DECLARATION.getMask();
        assertTrue(ToXmlGenerator.Feature.WRITE_XML_DECLARATION.enabledIn(mask));
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_1_1.enabledIn(mask));
    }

    // Configuration tests

    @Test
    public void testEnableDisableConfigure() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        gen.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
        assertTrue(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        gen.disable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        gen.configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
        assertTrue(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        gen.configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, false);
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
    }

    @Test
    public void testFormatFeaturesOverride() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        assertEquals(0, gen.getFormatFeatures());
        int mask = ToXmlGenerator.Feature.WRITE_XML_DECLARATION.getMask();
        gen.overrideFormatFeatures(mask, mask);
        assertEquals(mask, gen.getFormatFeatures());
        gen.overrideFormatFeatures(0, mask);
        assertEquals(0, gen.getFormatFeatures());
    }

    @Test
    public void testGetOutputTargetAndBuffered() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        assertNotNull(gen.getOutputTarget());
        assertEquals(-1, gen.getOutputBuffered());
        assertTrue(gen.canWriteFormattedNumbers());
    }

    // XML declaration tests

    @Test
    public void testWriteXmlDeclaration() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
        gen.initGenerator();
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<?xml version='1.0'"));
    }

    @Test
    public void testWriteXml11Declaration() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.enable(ToXmlGenerator.Feature.WRITE_XML_1_1);
        gen.initGenerator();
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("version='1.1'"));
    }

    // Basic output tests

    @Test
    public void testWriteStringElement() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.setNextName(new javax.xml.namespace.QName("name"));
        gen.writeString("value");
        String xml = _write(gen, sw);
        assertEquals("<name>value</name>", xml);
    }

    @Test
    public void testWriteStringAttribute() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        gen.setNextName(new javax.xml.namespace.QName("attr"));
        gen.setNextIsAttribute(true);
        gen.writeString("value");
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertEquals("<root attr=\"value\"></root>", xml);
    }

    @Test
    public void testWriteStringUnwrapped() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        gen.setNextName(new javax.xml.namespace.QName("ignored"));
        gen.setNextIsUnwrapped(true);
        gen.writeString("text");
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertEquals("<root>text</root>", xml);
    }

    @Test
    public void testWriteStringCData() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.setNextName(new javax.xml.namespace.QName("name"));
        gen.setNextIsCData(true);
        gen.writeString("value");
        String xml = _write(gen, sw);
        assertEquals("<name><![CDATA[value]]></name>", xml);
    }

    @Test
    public void testWriteNumbersAndBoolean() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        gen.setNextName(new javax.xml.namespace.QName("i"));
        gen.writeNumber(42);
        gen.setNextName(new javax.xml.namespace.QName("l"));
        gen.writeNumber(1234567890123L);
        gen.setNextName(new javax.xml.namespace.QName("d"));
        gen.writeNumber(3.5);
        gen.setNextName(new javax.xml.namespace.QName("b"));
        gen.writeBoolean(true);
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<i>42</i>"));
        assertTrue(xml, xml.contains("<l>1234567890123</l>"));
        assertTrue(xml, xml.contains("<d>3.5</d>"));
        assertTrue(xml, xml.contains("<b>true</b>"));
    }

    @Test
    public void testWriteNull() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        gen.setNextName(new javax.xml.namespace.QName("nil"));
        gen.writeNull();
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertEquals("<root><nil/></root>", xml);
    }

    @Test
    public void testWriteBinary() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        gen.setNextName(new javax.xml.namespace.QName("data"));
        gen.writeBinary(new byte[] { 1, 2, 3 });
        String xml = _write(gen, sw);
        assertTrue(xml, xml.startsWith("<data>"));
        assertTrue(xml, xml.endsWith("</data>"));
    }

    // Error / edge case tests

    @Test
    public void testMissingNameFails() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        try {
            gen.writeString("value");
            fail("Should not pass");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("No element/attribute name"));
        }
    }

    @Test
    public void testWriteEndObjectWithoutStartFails() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        try {
            gen.writeEndObject();
            fail("Should not pass");
        } catch (JsonGenerationException e) {
            // expected
        }
    }

    @Test
    public void testSetNextNameIfMissing() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generator(sw);
        assertTrue(gen.setNextNameIfMissing(new javax.xml.namespace.QName("first")));
        assertFalse(gen.setNextNameIfMissing(new javax.xml.namespace.QName("second")));
        gen.writeString("value");
        String xml = _write(gen, sw);
        assertEquals("<first>value</first>", xml);
    }
}
