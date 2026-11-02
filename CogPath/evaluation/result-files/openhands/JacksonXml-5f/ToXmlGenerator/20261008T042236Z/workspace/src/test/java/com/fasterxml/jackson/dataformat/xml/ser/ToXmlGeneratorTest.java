package com.fasterxml.jackson.dataformat.xml.ser;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;

import javax.xml.namespace.QName;

import org.junit.Test;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import com.fasterxml.jackson.dataformat.xml.util.DefaultXmlPrettyPrinter;

import static org.junit.Assert.*;

/**
 * Tests for {@link ToXmlGenerator} exercising the various write paths,
 * branches and error cases.
 */
public class ToXmlGeneratorTest
{
    private final XmlFactory FACTORY = new XmlFactory();

    private StringWriter writer;
    private ToXmlGenerator gen;

    private ToXmlGenerator createGenerator() throws IOException {
        writer = new StringWriter();
        gen = (ToXmlGenerator) FACTORY.createGenerator(writer);
        return gen;
    }

    private String xml() {
        return writer.toString();
    }

    private void writeSimpleString(String field, String value) throws IOException {
        gen.setNextName(new QName(field));
        gen.writeStartObject();
        gen.writeStringField("x", value);
        gen.writeEndObject();
    }

    /*
    /**********************************************************
    /* Basic configuration / lifecycle
    /**********************************************************
     */

    @Test
    public void testFeatureDefaults() {
        assertEquals(0, ToXmlGenerator.Feature.collectDefaults());
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_DECLARATION.enabledByDefault());
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_1_1.enabledByDefault());
        assertTrue(ToXmlGenerator.Feature.WRITE_XML_DECLARATION.getMask() != 0);
        assertFalse(ToXmlGenerator.Feature.WRITE_XML_DECLARATION.enabledIn(0));
        assertTrue(ToXmlGenerator.Feature.WRITE_XML_DECLARATION.enabledIn(
                ToXmlGenerator.Feature.WRITE_XML_DECLARATION.getMask()));
    }

    @Test
    public void testEnableDisableConfigure() throws IOException {
        createGenerator();
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_1_1));
        assertSame(gen, gen.enable(ToXmlGenerator.Feature.WRITE_XML_1_1));
        assertTrue(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_1_1));
        assertSame(gen, gen.disable(ToXmlGenerator.Feature.WRITE_XML_1_1));
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_1_1));
        assertSame(gen, gen.configure(ToXmlGenerator.Feature.WRITE_XML_1_1, true));
        assertTrue(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_1_1));
        assertSame(gen, gen.configure(ToXmlGenerator.Feature.WRITE_XML_1_1, false));
        assertFalse(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_1_1));
    }

    @Test
    public void testGetFormatFeaturesAndOverride() throws IOException {
        createGenerator();
        assertEquals(0, gen.getFormatFeatures());
        gen.overrideFormatFeatures(0, ToXmlGenerator.Feature.WRITE_XML_1_1.getMask());
        assertEquals(0, gen.getFormatFeatures());
        int mask = ToXmlGenerator.Feature.WRITE_XML_1_1.getMask();
        gen.overrideFormatFeatures(mask, mask);
        assertEquals(mask, gen.getFormatFeatures());
        assertTrue(gen.isEnabled(ToXmlGenerator.Feature.WRITE_XML_1_1));
    }

    @Test
    public void testMiscAccessors() throws IOException {
        createGenerator();
        assertEquals(-1, gen.getOutputBuffered());
        assertTrue(gen.canWriteFormattedNumbers());
        assertNotNull(gen.getOutputTarget());
        assertNotNull(gen.getStaxWriter());
        assertTrue(gen.inRoot());
    }

    @Test
    public void testSetPrettyPrinter() throws IOException {
        createGenerator();
        assertNull(gen.getPrettyPrinter());
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        assertNotNull(gen.getPrettyPrinter());
        gen.setPrettyPrinter(null);
        assertNull(gen.getPrettyPrinter());
    }

    @Test
    public void testInitGeneratorNoDeclaration() throws IOException {
        createGenerator();
        gen.initGenerator();
        writeSimpleString("a", "b");
        assertFalse(xml().contains("<?xml"));
    }

    /*
    /**********************************************************
    /* Extended API
    /**********************************************************
     */

    @Test
    public void testSetNextNameIfMissing() throws IOException {
        createGenerator();
        assertTrue(gen.setNextNameIfMissing(new QName("a")));
        assertFalse(gen.setNextNameIfMissing(new QName("b")));
    }

    @Test
    public void testSetNextNameNullThenWrite() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeString("value");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected: handleMissingName
        }
    }

    @Test
    public void testWriteFieldNameAndRepeated() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.writeFieldName("a");
        gen.writeString("x");
        gen.writeFieldName(new SerializedString("b"));
        gen.writeString("y");
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("<a>x</a>"));
        assertTrue(xml().contains("<b>y</b>"));
    }

    @Test
    public void testWriteFieldNameExpectingValue() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.writeFieldName("a");
        try {
            gen.writeFieldName("b");
            fail("Expected JsonGenerationException");
        } catch (JsonGenerationException e) {
            // expected
        }
    }

    /*
    /**********************************************************
    /* Structural
    /**********************************************************
     */

    @Test
    public void testWriteStartEndObject() throws IOException {
        createGenerator();
        gen.setNextName(new QName("obj"));
        gen.writeStartObject();
        gen.writeEndObject();
        gen.close();
        assertEquals("<obj/>", xml());
    }

    @Test
    public void testWriteEndObjectWithoutStart() throws IOException {
        createGenerator();
        gen.setNextName(new QName("x"));
        try {
            gen._handleEndObject();
            fail("Expected JsonGenerationException");
        } catch (JsonGenerationException e) {
            // expected
        }
    }

    @Test
    public void testWriteStartEndObjectPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("obj"));
        gen.writeStartObject();
        gen.writeFieldName("f");
        gen.writeString("v");
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("<obj>"));
        assertTrue(xml().contains("<f>v</f>"));
    }

    @Test
    public void testWriteStartEndObjectPrettyAttributes() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("obj"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        gen.writeString("v");
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr=\"v\""));
    }

    @Test
    public void testWriteStartArrayAndEnd() throws IOException {
        createGenerator();
        gen.setNextName(new QName("arr"));
        gen.writeStartArray();
        gen.writeString("x");
        gen.writeEndArray();
        gen.close();
        assertTrue(xml().contains("<arr>x</arr>"));
    }

    @Test
    public void testWriteEndArrayMismatch() throws IOException {
        createGenerator();
        gen.setNextName(new QName("x"));
        try {
            gen.writeEndArray();
            fail("Expected JsonGenerationException");
        } catch (JsonGenerationException e) { }
    }

    @Test
    public void testWriteEndObjectMismatch() throws IOException {
        createGenerator();
        gen.setNextName(new QName("x"));
        try {
            gen.writeEndObject();
            fail("Expected JsonGenerationException");
        } catch (JsonGenerationException e) { }
    }

    @Test
    public void testArrayWithPrettyPrinter() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("arr"));
        gen.writeStartArray();
        gen.writeString("x");
        gen.writeEndArray();
        gen.close();
        assertTrue(xml().contains("x"));
    }

    @Test
    public void testWriteStartArrayInner() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.writeFieldName("items");
        gen.writeStartArray();
        gen.writeString("a");
        gen.writeString("b");
        gen.writeEndArray();
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("a"));
        assertTrue(xml().contains("b"));
    }

    @Test
    public void testHandleStartObjectMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeStartObject();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) { }
    }

    /*
    /**********************************************************
    /* Wrapped values & string variants
    /**********************************************************
     */

    @Test
    public void testStartFinishWrappedValue() throws IOException {
        createGenerator();
        gen.startWrappedValue(new QName("wrapper"), new QName("item"));
        gen.writeString("v");
        gen.finishWrappedValue(new QName("wrapper"), new QName("item"));
        gen.close();
        assertTrue(xml().contains("<wrapper>"));
        assertTrue(xml().contains("<item>v</item>"));
    }

    @Test
    public void testStartFinishWrappedValueNullWrapper() throws IOException {
        createGenerator();
        gen.startWrappedValue(null, new QName("item"));
        gen.writeString("v");
        gen.finishWrappedValue(null, new QName("item"));
        gen.close();
        assertTrue(xml().contains("<item>v</item>"));
    }

    @Test
    public void testStartFinishWrappedValuePretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.startWrappedValue(new QName("wrapper"), new QName("item"));
        gen.writeString("v");
        gen.finishWrappedValue(new QName("wrapper"), new QName("item"));
        gen.close();
        assertTrue(xml().contains("<wrapper>"));
    }

    @Test
    public void testWriteStringPlain() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        gen.writeString("hello");
        gen.close();
        assertEquals("<a>hello</a>", xml());
    }

    @Test
    public void testWriteStringAsAttribute() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        gen.writeString("v");
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr=\"v\""));
    }

    @Test
    public void testWriteStringUnwrappedCData() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsUnwrapped(true);
        gen.setNextIsCData(true);
        gen.writeFieldName("a");
        gen.writeString("raw");
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("<![CDATA[raw]]>"));
    }

    @Test
    public void testWriteStringUnwrappedNoCData() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("a");
        gen.writeString("raw");
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("raw"));
        assertFalse(gen.checkNextIsUnwrapped());
    }

    @Test
    public void testCheckNextIsUnwrappedTransitions() throws IOException {
        createGenerator();
        assertFalse(gen.checkNextIsUnwrapped());
        gen.setNextIsUnwrapped(true);
        assertTrue(gen.checkNextIsUnwrapped());
        assertFalse(gen.checkNextIsUnwrapped());
    }

    @Test
    public void testWriteStringCharArray() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        char[] c = "heLLo".toCharArray();
        gen.writeString(c, 2, 2);
        gen.close();
        assertEquals("<a>LL</a>", xml());
    }

    @Test
    public void testWriteStringCharArrayAttribute() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        char[] c = "value".toCharArray();
        gen.writeString(c, 1, 3);
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr=\"alu\""));
    }

    @Test
    public void testWriteStringCharArrayPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("a"));
        char[] c = "pretty".toCharArray();
        gen.writeString(c, 0, 6);
        gen.close();
        assertTrue(xml().contains("pretty"));
    }

    @Test
    public void testWriteStringCharArrayPrettyCData() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("a"));
        gen.setNextIsCData(true);
        char[] c = "pretty".toCharArray();
        gen.writeString(c, 0, 6);
        gen.close();
        assertTrue(xml().contains("pretty"));
    }

    @Test
    public void testWriteStringCharArrayMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        char[] c = "x".toCharArray();
        try {
            gen.writeString(c, 0, 1);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteStringSerializable() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        gen.writeString(new SerializedString("sv"));
        gen.close();
        assertEquals("<a>sv</a>", xml());
    }

    @Test
    public void testWriteStringCDataPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("a"));
        gen.setNextIsCData(true);
        gen.writeString("cd");
        gen.close();
        assertTrue(xml().contains("cd"));
    }

    /*
    /**********************************************************
    /* Raw value output
    /**********************************************************
     */

    @Test
    public void testWriteRawValueString() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        gen.writeRawValue("<b>1</b>");
        gen.close();
        assertEquals("<a><b>1</b></a>", xml());
    }

    @Test
    public void testWriteRawValueStringRange() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        gen.writeRawValue("xx<b>1</b>yy", 2, 8);
        gen.close();
        assertTrue(xml().contains("<b>1</b>"));
    }

    @Test
    public void testWriteRawValueCharArray() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        char[] c = "xx<b>2</b>yy".toCharArray();
        gen.writeRawValue(c, 2, 8);
        gen.close();
        assertTrue(xml().contains("<b>2</b>"));
    }

    @Test
    public void testWriteRawValueAsAttribute() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        gen.writeRawValue("<ignored/>");
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr="));
    }

    @Test
    public void testWriteRawValueRangeAsAttribute() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        gen.writeRawValue("xxvtyy", 2, 1);
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr=\"v\""));
    }

    @Test
    public void testWriteRawValueCharArrayAsAttribute() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        gen.writeRawValue("xxvyy".toCharArray(), 2, 1);
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr=\"v\""));
    }

    @Test
    public void testWriteRawValueMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeRawValue("<a/>");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteRawValueMissingNameRange() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeRawValue("xx<a/>yy", 2, 5);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteRawValueMissingNameCharArray() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeRawValue("xx<a/>yy".toCharArray(), 2, 5);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) { }
    }

    /*
    /**********************************************************
    /* Binary
    /**********************************************************
     */

    @Test
    public void testWriteBinaryPlain() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        byte[] data = new byte[] { 1, 2, 3 };
        gen.writeBinary(Base64Variants.getDefaultVariant(), data, 0, data.length);
        gen.close();
        assertTrue(xml().contains("<a>"));
    }

    @Test
    public void testWriteBinaryAsAttribute() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        byte[] data = new byte[] { 1, 2, 3 };
        gen.writeBinary(Base64Variants.getDefaultVariant(), data, 1, 2);
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr="));
    }

    @Test
    public void testWriteBinaryAsAttributeFullBuffer() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("attr");
        byte[] data = new byte[] { 1, 2, 3 };
        gen.writeBinary(Base64Variants.getDefaultVariant(), data, 0, data.length);
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("attr="));
    }

    @Test
    public void testWriteBinaryPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("a"));
        byte[] data = new byte[] { 1, 2, 3 };
        gen.writeBinary(Base64Variants.getDefaultVariant(), data, 0, data.length);
        gen.close();
        assertTrue(xml().contains("<a>"));
    }

    @Test
    public void testWriteBinaryNull() throws IOException {
        createGenerator();
        gen.setNextName(new QName("a"));
        gen.writeBinary(Base64Variants.getDefaultVariant(), null, 0, 0);
        gen.close();
        assertTrue(xml().contains("<a"));
    }

    @Test
    public void testWriteBinaryMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeBinary(Base64Variants.getDefaultVariant(), new byte[] { 1 }, 0, 1);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) { }
    }

    /*
    /**********************************************************
    /* Boolean / null
    /**********************************************************
     */

    @Test
    public void testWriteBooleanVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("b1");
        gen.writeBoolean(true);

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("b2");
        gen.writeBoolean(false);
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("b3");
        gen.writeBoolean(true);
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("b1=\"true\""));
        assertTrue(out.contains("<b3>true</b3>"));
    }

    @Test
    public void testWriteBooleanPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("b"));
        gen.writeBoolean(true);
        gen.close();
        assertTrue(xml().contains("<b>true</b>"));
    }

    @Test
    public void testWriteBooleanMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeBoolean(true);
            fail();
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteNullVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("n1");
        gen.writeNull();

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("n2");
        gen.writeNull();
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("n3");
        gen.writeNull();
        gen.writeEndObject();
        gen.close();
        assertTrue(xml().contains("<n3/>"));
    }

    @Test
    public void testWriteNullPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("n"));
        gen.writeNull();
        gen.close();
        assertTrue(xml().contains("<n"));
    }

    @Test
    public void testWriteNullMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeNull();
            fail();
        } catch (IllegalStateException e) { }
    }

    /*
    /**********************************************************
    /* Numbers
    /**********************************************************
     */

    @Test
    public void testWriteIntVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("i1");
        gen.writeNumber(1);

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("i2");
        gen.writeNumber(2);
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("i3");
        gen.writeNumber(3);
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("i1=\"1\""));
        assertTrue(out.contains("<i3>3</i3>"));
    }

    @Test
    public void testWriteIntPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("i"));
        gen.writeNumber(5);
        gen.close();
        assertTrue(xml().contains("<i>5</i>"));
    }

    @Test
    public void testWriteIntMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeNumber(1);
            fail();
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteLongVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("l1");
        gen.writeNumber(1L);

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("l2");
        gen.writeNumber(2L);
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("l3");
        gen.writeNumber(3L);
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("l1=\"1\""));
        assertTrue(out.contains("<l3>3</l3>"));
    }

    @Test
    public void testWriteLongPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("l"));
        gen.writeNumber(7L);
        gen.close();
        assertTrue(xml().contains("<l>7</l>"));
    }

    @Test
    public void testWriteLongMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeNumber(1L);
            fail();
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteDoubleVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("d1");
        gen.writeNumber(1.5);

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("d2");
        gen.writeNumber(2.5);
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("d3");
        gen.writeNumber(3.5);
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("d1=\"1.5\""));
        assertTrue(out.contains("<d3>3.5</d3>"));
    }

    @Test
    public void testWriteDoublePretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("d"));
        gen.writeNumber(1.25);
        gen.close();
        assertTrue(xml().contains("<d>1.25</d>"));
    }

    @Test
    public void testWriteDoubleMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeNumber(1.0);
            fail();
        } catch (IllegalStateException e) { }
    }

    @Test
    public void testWriteFloatVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();
        gen.setNextIsAttribute(true);
        gen.writeFieldName("f1");
        gen.writeNumber(1.5f);

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("f2");
        gen.writeNumber(2.5f);
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("f3");
        gen.writeNumber(3.5f);
        gen.writeEndObject();
        gen.close();
        String out = xml();
        assertTrue(out.contains("f1=\"1.5\""));
        assertTrue(out.contains("<f3>3.5</f3>"));
    }

    @Test
    public void testWriteFloatPretty() throws IOException {
        createGenerator();
        gen.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        gen.setNextName(new QName("f"));
        gen.writeNumber(1.5f);
        gen.close();
        assertTrue(xml().contains("<f>1.5</f>"));
    }

    @Test
    public void testWriteFloatMissingName() throws IOException {
        createGenerator();
        gen.setNextName(null);
        try {
            gen.writeNumber(1.0f);
            fail();
        } catch (IllegalStateException e) { }
    }

    /*
    /**********************************************************
    /* BigDecimal / BigInteger / String number
    /**********************************************************
     */

    @Test
    public void testWriteBigDecimalVariants() throws IOException {
        createGenerator();
        gen.setNextName(new QName("root"));
        gen.writeStartObject();

        gen.setNextIsAttribute(true);
        gen.writeFieldName("bd1");
        gen.writeNumber(new BigDecimal("1.50"));

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("bd2");
        gen.writeNumber(new BigDecimal("2.50"));
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("bd3");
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
        gen.writeFieldName("bd1");
        gen.writeNumber(new BigDecimal("1.50"));

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("bd2");
        gen.writeNumber(new BigDecimal("2.50"));
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("bd3");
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
        gen.writeFieldName("bi1");
        gen.writeNumber(BigInteger.TEN);

        gen.setNextIsAttribute(false);
        gen.setNextIsUnwrapped(true);
        gen.writeFieldName("bi2");
        gen.writeNumber(BigInteger.ONE);
        gen.setNextIsUnwrapped(false);

        gen.writeFieldName("bi3");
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
