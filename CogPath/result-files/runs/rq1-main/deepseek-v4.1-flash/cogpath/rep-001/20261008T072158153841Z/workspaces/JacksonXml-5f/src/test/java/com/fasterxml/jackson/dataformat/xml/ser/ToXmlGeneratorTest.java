package com.fasterxml.jackson.dataformat.xml.ser;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.util.BufferRecycler;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.namespace.QName;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.util.BufferRecycler;

public class ToXmlGeneratorTest {


    @Test
    public void testFeatureCollectDefaults() {
        assertEquals(0, ToXmlGenerator.Feature.collectDefaults());
    }


    @Test
    public void testFeatureMethods() {
        ToXmlGenerator.Feature f = ToXmlGenerator.Feature.WRITE_XML_DECLARATION;
        assertFalse(f.enabledByDefault());
        assertEquals(1, f.getMask());
        assertTrue(f.enabledIn(1));
        assertFalse(f.enabledIn(0));
        assertFalse(f.enabledIn(2));
    }


    @Test
    public void testFeatureMaskForXml11() {
        ToXmlGenerator.Feature f = ToXmlGenerator.Feature.WRITE_XML_1_1;
        assertEquals(2, f.getMask());
        assertTrue(f.enabledIn(2));
        assertFalse(f.enabledIn(1));
    }


    @Test
    public void testConstructorAndGetOutputTarget() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        assertSame(xmlWriter, gen.getOutputTarget());
        assertEquals(-1, gen.getOutputBuffered());
        assertEquals(0, gen.getFormatFeatures());
    }


    @Test
    public void testOverrideFormatFeatures() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        assertSame(gen, gen.overrideFormatFeatures(1, 1));
        assertEquals(1, gen.getFormatFeatures());
        // no change
        assertSame(gen, gen.overrideFormatFeatures(1, 1));
        assertEquals(1, gen.getFormatFeatures());
        // clear
        assertSame(gen, gen.overrideFormatFeatures(0, 1));
        assertEquals(0, gen.getFormatFeatures());
    }


    @Test
    public void testEnableDisableConfigure() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        assertSame(gen, gen.enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        assertTrue(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        assertSame(gen, gen.disable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        assertSame(gen, gen.configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true));
        assertTrue(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
        assertSame(gen, gen.configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, false));
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_DECLARATION));
    }


    @Test
    public void testCanWriteFormattedNumbersAndInRoot() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        assertTrue(gen.canWriteFormattedNumbers());
        assertTrue(gen.inRoot());
    }


    @Test
    public void testGetStaxWriter() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        assertNotNull(gen.getStaxWriter());
    }


    @Test
    public void testSetNextMethods() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        gen.setNextIsAttribute(true);
        gen.setNextIsUnwrapped(true);
        gen.setNextIsCData(true);
        javax.xml.namespace.QName name = new javax.xml.namespace.QName("ns", "local");
        gen.setNextName(name);
        assertFalse(gen.setNextNameIfMissing(new javax.xml.namespace.QName("other")));
        // reset name to null via a new generator
        ToXmlGenerator gen2 = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        assertTrue(gen2.setNextNameIfMissing(name));
        assertFalse(gen2.setNextNameIfMissing(new javax.xml.namespace.QName("other")));
    }


    @Test
    public void testInitGeneratorNoFeatures() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        gen.initGenerator();
        // calling again should be a no-op due to _initialized
        gen.initGenerator();
        assertEquals("", sw.toString());
    }


    @Test
    public void testConstructDefaultPrettyPrinter() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        com.fasterxml.jackson.core.PrettyPrinter pp = gen._constructDefaultPrettyPrinter();
        assertNotNull(pp);
        assertTrue(pp instanceof com.fasterxml.jackson.dataformat.xml.util.DefaultXmlPrettyPrinter);
    }


    @Test
    public void testSetPrettyPrinterNonXml() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        com.fasterxml.jackson.core.util.MinimalPrettyPrinter pp = new com.fasterxml.jackson.core.util.MinimalPrettyPrinter();
        assertSame(gen, gen.setPrettyPrinter(pp));
        assertNull(gen._xmlPrettyPrinter);
    }


    @Test
    public void testSetPrettyPrinterXml() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        com.fasterxml.jackson.dataformat.xml.util.DefaultXmlPrettyPrinter pp = new com.fasterxml.jackson.dataformat.xml.util.DefaultXmlPrettyPrinter();
        assertSame(gen, gen.setPrettyPrinter(pp));
        assertSame(pp, gen._xmlPrettyPrinter);
    }


    @Test
    public void testCloseWithAutoCloseJsonContentObject() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        gen.close();
        assertTrue(sw.toString().contains("root"));
    }


    @Test
    public void testWriteRawValueWithStax2Emulation() throws Exception {
        java.io.StringWriter sw = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xmlWriter = javax.xml.stream.XMLOutputFactory.newInstance().createXMLStreamWriter(sw);
        com.fasterxml.jackson.core.io.IOContext ioContext = new com.fasterxml.jackson.core.io.IOContext(
            new com.fasterxml.jackson.core.util.BufferRecycler(), null, false);
        ToXmlGenerator gen = new ToXmlGenerator(ioContext, 0, 0, null, xmlWriter);
        gen.setNextName(new javax.xml.namespace.QName("root"));
        gen.writeStartObject();
        try {
            gen.writeRawValue("<raw/>");
            fail("Expected JsonGenerationException");
        } catch (com.fasterxml.jackson.core.JsonGenerationException e) {
            // expected
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

