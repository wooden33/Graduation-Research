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
 * Direct tests for {@link ToXmlGenerator} exercising its output paths
 * (attribute, unwrapped, pretty-printed, plain element, raw), lifecycle
 * and configuration methods.
 */
public class ToXmlGeneratorTest
{
    private final QName NAME = new QName("", "value");
    private final QName WRAPPER = new QName("", "Wrapper");

    private ToXmlGenerator gen(Writer w) throws IOException {
        return new XmlFactory().createGenerator(w);
    }

    private ToXmlGenerator prettyGen(Writer w) throws IOException {
        ToXmlGenerator g = gen(w);
        g.setPrettyPrinter(new DefaultXmlPrettyPrinter());
        return g;
    }

    /*
    /**********************************************************
    /* Life-cycle: initGenerator
    /**********************************************************
     */

    @Test
    public void testInitGeneratorNoDeclaration() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.initGenerator();
        g.initGenerator(); // no-op: covers _initialized short-circuit
        g.setNextName(NAME);
        g.writeString("x");
        g.close();
        assertTrue(sw.toString().contains("x"));
    }

    /*
    /**********************************************************
    /* Wrapped values
    /**********************************************************
     */

    @Test
    public void testStartFinishWrappedValue() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.startWrappedValue(WRAPPER, NAME);
        g.writeString("abc");
        g.finishWrappedValue(WRAPPER, NAME);
        g.close();
        assertTrue(sw.toString().contains("Wrapper"));
    }

    @Test
    public void testStartFinishWrappedValueNoWrapper() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.startWrappedValue(null, NAME);
        g.writeString("abc");
        g.finishWrappedValue(null, NAME);
        g.close();
        assertTrue(sw.toString().contains("abc"));
    }

    @Test
    public void testStartFinishWrappedValuePretty() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = prettyGen(sw);
        g.startWrappedValue(WRAPPER, NAME);
        g.writeString("abc");
        g.finishWrappedValue(WRAPPER, NAME);
        g.close();
        assertTrue(sw.toString().contains("Wrapper"));
    }

    /*
    /**********************************************************
    /* Structural output
    /**********************************************************
     */

    @Test
    public void testWriteStartEndArrayPlain() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(new QName("array"));
        g.writeStartArray();
        g.writeString("x");
        g.writeEndArray();
        g.close();
    }

    @Test
    public void testWriteStartEndObjectPlain() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(new QName("root"));
        g.writeStartObject();
        g.writeStringField("a", "b");
        g.writeEndObject();
        g.close();
        assertTrue(sw.toString().contains("root"));
    }

    /*
    /**********************************************************
    /* Text value output variants
    /**********************************************************
     */

    @Test
    public void testWriteStringPretty() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = prettyGen(sw);
        g.setNextName(NAME);
        g.writeString("v");
        g.close();
        assertTrue(sw.toString().contains("v"));
    }

    @Test
    public void testWriteStringElementCData() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.setNextIsCData(true);
        g.writeString("v");
        g.close();
        assertTrue(sw.toString().contains("CDATA"));
    }

    @Test
    public void testWriteStringElementPlain() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.writeString("v");
        g.close();
        assertTrue(sw.toString().contains(">v<"));
    }

    @Test
    public void testWriteStringSerializableString() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.writeString(new SerializedString("v"));
        g.close();
        assertTrue(sw.toString().contains("v"));
    }

    /*
    /**********************************************************
    /* Raw output
    /**********************************************************
     */

    @Test
    public void testWriteRawValueString() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(new QName("raw"));
        g.writeRawValue("<x/>");
        g.close();
        assertTrue(sw.toString().contains("<x/>"));
    }

    @Test
    public void testWriteRawValueSubstring() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(new QName("raw"));
        g.writeRawValue("xx<y/>yy", 2, 4);
        g.close();
        assertTrue(sw.toString().contains("<y/>"));
    }

    @Test
    public void testWriteRawValueChars() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(new QName("raw"));
        g.writeRawValue("<z/>".toCharArray(), 0, 4);
        g.close();
        assertTrue(sw.toString().contains("<z/>"));
    }

    /*
    /**********************************************************
    /* Base64 / binary
    /**********************************************************
     */

    @Test
    public void testWriteBinaryNull() throws Exception {
        ToXmlGenerator g = gen(new StringWriter());
        g.setNextName(NAME);
        g.writeBinary(Base64Variants.getDefaultVariant(), null, 0, 0);
        g.close();
    }

    @Test
    public void testWriteBinaryPretty() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = prettyGen(sw);
        g.setNextName(NAME);
        g.writeBinary(Base64Variants.getDefaultVariant(), new byte[] {1, 2, 3}, 0, 3);
        g.close();
        assertTrue(sw.toString().length() > 0);
    }

    @Test
    public void testWriteBinaryPlain() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.writeBinary(Base64Variants.getDefaultVariant(), new byte[] {1, 2, 3}, 0, 3);
        g.close();
        assertTrue(sw.toString().contains("value"));
    }

    /*
    /**********************************************************
    /* Booleans, null
    /**********************************************************
     */

    @Test
    public void testWriteBooleanPretty() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = prettyGen(sw);
        g.setNextName(NAME);
        g.writeBoolean(true);
        g.close();
        assertTrue(sw.toString().contains("true"));
    }

    @Test
    public void testWriteBooleanPlain() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.writeBoolean(false);
        g.close();
        assertTrue(sw.toString().contains("false"));
    }

    /*
    /**********************************************************
    /* Numbers
    /**********************************************************
     */

    @Test
    public void testWriteBigDecimalNull() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.writeNumber((BigDecimal) null);
        g.close();
    }

    @Test
    public void testWriteNumberString() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.writeNumber("123");
        g.close();
        assertTrue(sw.toString().contains("123"));
    }

    @Test
    public void testVerifyValueWriteExpectName() throws Exception {
        ToXmlGenerator g = gen(new StringWriter());
        g.setNextName(new QName("root"));
        g.writeStartObject();
        try {
            // object context expects a field name; a value write is illegal
            g.writeString("v");
            fail("Should have thrown");
        } catch (JsonGenerationException e) {
            // expected
        }
        g.close();
    }

    /*
    /**********************************************************
    /* flush / close
    /**********************************************************
     */

    @Test
    public void testFlush() throws Exception {
        StringWriter sw = new StringWriter();
        ToXmlGenerator g = gen(sw);
        g.setNextName(NAME);
        g.writeString("v");
        g.flush();
        // disable then flush is a no-op
        g.disable(JsonGenerator.Feature.FLUSH_PASSED_TO_STREAM);
        g.flush();
        g.close();
        assertTrue(sw.toString().contains("v"));
    }

}
