package com.fasterxml.jackson.dataformat.xml.ser;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamWriter;

import org.junit.Test;

import com.ctc.wstx.stax.WstxOutputFactory;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.util.BufferRecycler;
import com.fasterxml.jackson.dataformat.xml.util.DefaultXmlPrettyPrinter;

import static org.junit.Assert.*;

public class ToXmlGeneratorTest
{
    private final static QName NAME = new QName("name");

    private ToXmlGenerator _generatorFor(StringWriter sw) throws Exception
    {
        XMLStreamWriter xsw = new WstxOutputFactory().createXMLStreamWriter(sw);
        IOContext ctxt = new IOContext(new BufferRecycler(), sw, false);
        return new ToXmlGenerator(ctxt, 0, 0, null, xsw);
    }

    private String _write(ToXmlGenerator gen, StringWriter sw) throws Exception {
        gen.close();
        return sw.toString();
    }

    /*
    /**********************************************************
    /* Feature enum tests
    /**********************************************************
     */

    @Test
    public void testFeatureDefaults() {
        assertEquals(0, ToXmlGenerator.Feature.collectDefaults());
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_DECLARATION.enabledByDefault());
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_1_1.enabledByDefault());
    }

    @Test
    public void testFeatureMasks() {
        ToXmlGenerator.Feature f1 = ToXmlGenerator.Feature.WRITE_XML_DECLARATION;
        ToXmlGenerator.Feature f2 = ToXmlGenerator.Feature.WRITE_XML_1_1;
        assertEquals(1, f1.getMask());
        assertEquals(2, f2.getMask());
        assertTrue(f1.enabledIn(f1.getMask()));
        assertFalse(f1.enabledIn(f2.getMask()));
    }

    /*
    /**********************************************************
    /* Configuration tests
    /**********************************************************
     */

    @Test
    public void testEnableDisableConfigure() throws Exception {
        ToXmlGenerator gen = _generatorFor(new StringWriter());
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
        ToXmlGenerator gen = _generatorFor(new StringWriter());
        assertEquals(0, gen.getFormatFeatures());
        int mask = ToXmlGenerator.Feature.WRITE_XML_DECLARATION.getMask();
        gen.overrideFormatFeatures(mask, mask);
        assertEquals(mask, gen.getFormatFeatures());
        // override with same value: no change
        gen.overrideFormatFeatures(mask, mask);
        assertEquals(mask, gen.getFormatFeatures());
        // clear
        gen.overrideFormatFeatures(0, mask);
        assertEquals(0, gen.getFormatFeatures());
    }

    @Test
    public void testCanWriteFormattedNumbers() throws Exception {
        ToXmlGenerator gen = _generatorFor(new StringWriter());
        assertTrue(gen.canWriteFormattedNumbers());
    }

    /*
    /**********************************************************
    /* XML declaration tests
    /**********************************************************
     */

    @Test
    public void testWriteXmlDeclaration() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
        gen.initGenerator();
        gen.setNextName(NAME);
        gen.writeString("value");
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<?xml version='1.0'"));
        assertTrue(xml, xml.contains("<name>value</name>"));
    }

    @Test
    public void testWriteXml11Declaration() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.enable(ToXmlGenerator.Feature.WRITE_XML_1_1);
        gen.initGenerator();
        gen.setNextName(NAME);
        gen.writeString("value");
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("version='1.1'"));
    }

    @Test
    public void testInitGeneratorIdempotent() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
        gen.initGenerator();
        gen.initGenerator();
        gen.setNextName(NAME);
        gen.writeString("value");
        String xml = _write(gen, sw);
        // only one declaration
        assertEquals(xml.indexOf("<?xml"), xml.lastIndexOf("<?xml"));
    }

    /*
    /**********************************************************
    /* Name handling tests
    /**********************************************************
     */

    @Test
    public void testSetNextNameIfMissing() throws Exception {
        ToXmlGenerator gen = _generatorFor(new StringWriter());
        assertTrue(gen.setNextNameIfMissing(NAME));
        assertFalse(gen.setNextNameIfMissing(new QName("other")));
    }

    @Test
    public void testMissingNameFails() throws Exception {
        ToXmlGenerator gen = _generatorFor(new StringWriter());
        try {
            gen.writeString("value");
            fail("Should not pass");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("No element/attribute name"));
        }
    }

    /*
    /**********************************************************
    /* Output method tests
    /**********************************************************
     */

    @Test
    public void testWriteAttribute() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.writeStartObject();
        // Need to bind namespace URI before using it for an attribute
        gen.getStaxWriter().setPrefix("t", "urn:test");
        gen.writeFieldName("attr");
        gen.setNextName(new QName("urn:test", "attr"));
        gen.setNextIsAttribute(true);
        gen.writeString("attrValue");
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("attr=\"attrValue\""));
    }

    @Test
    public void testWriteUnwrapped() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.writeStartObject();
        gen.setNextName(new QName("child"));
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("child");
        gen.writeString("raw");
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("raw"));
        assertFalse(xml, xml.contains("<child>"));
    }

    @Test
    public void testWriteCData() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.setNextIsCData(true);
        gen.writeString("cdata");
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<![CDATA[cdata]]>"));
    }

    @Test
    public void testWriteNumbersAndBoolean() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.writeStartObject();
        gen.setNextName(new QName("i"));
        gen.writeFieldName("i");
        gen.writeNumber(42);
        gen.setNextName(new QName("l"));
        gen.writeFieldName("l");
        gen.writeNumber(123L);
        gen.setNextName(new QName("d"));
        gen.writeFieldName("d");
        gen.writeNumber(1.5);
        gen.setNextName(new QName("f"));
        gen.writeFieldName("f");
        gen.writeNumber(2.5f);
        gen.setNextName(new QName("bd"));
        gen.writeFieldName("bd");
        gen.writeNumber(new BigDecimal("3.14"));
        gen.setNextName(new QName("bi"));
        gen.writeFieldName("bi");
        gen.writeNumber(new BigInteger("100"));
        gen.setNextName(new QName("b"));
        gen.writeFieldName("b");
        gen.writeBoolean(true);
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<i>42</i>"));
        assertTrue(xml, xml.contains("<l>123</l>"));
        assertTrue(xml, xml.contains("<d>1.5</d>"));
        assertTrue(xml, xml.contains("<f>2.5</f>"));
        assertTrue(xml, xml.contains("<bd>3.14</bd>"));
        assertTrue(xml, xml.contains("<bi>100</bi>"));
        assertTrue(xml, xml.contains("<b>true</b>"));
    }

    @Test
    public void testWriteNull() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.writeNull();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<name"));
    }

    @Test
    public void testWriteBinary() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.writeBinary(new byte[] { 1, 2, 3 });
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<name>"));
    }

    @Test
    public void testWriteRaw() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.writeStartObject();
        gen.writeRaw("<raw/>");
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<raw/>"));
    }

    @Test
    public void testWriteRawValue() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setNextName(NAME);
        gen.writeRawValue("<inner/>");
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<name><inner/></name>"));
    }

    /*
    /**********************************************************
    /* Structural / error tests
    /**********************************************************
     */

    @Test
    public void testWriteEndObjectWithoutStart() throws Exception {
        ToXmlGenerator gen = _generatorFor(new StringWriter());
        try {
            gen.writeEndObject();
            fail("Should not pass");
        } catch (JsonGenerationException e) {
            // expected
        }
    }

    @Test
    public void testWriteEndArrayWithoutStart() throws Exception {
        ToXmlGenerator gen = _generatorFor(new StringWriter());
        try {
            gen.writeEndArray();
            fail("Should not pass");
        } catch (JsonGenerationException e) {
            // expected
        }
    }

    @Test
    public void testPrettyPrinter() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator gen = _generatorFor(sw);
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(NAME);
        gen.writeStartObject();
        gen.setNextName(new QName("child"));
        gen.writeFieldName("child");
        gen.writeString("value");
        gen.writeEndObject();
        String xml = _write(gen, sw);
        assertTrue(xml, xml.contains("<name>"));
        assertTrue(xml, xml.contains("<child>value</child>"));
    }
}
