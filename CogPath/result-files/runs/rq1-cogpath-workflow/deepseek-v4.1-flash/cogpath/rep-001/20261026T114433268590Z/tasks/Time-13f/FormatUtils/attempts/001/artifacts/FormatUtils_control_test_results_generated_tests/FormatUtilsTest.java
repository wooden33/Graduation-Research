package org.joda.time.format;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class FormatUtilsTest {


    @Test
    public void testAppendPaddedIntegerInt() {
        StringBuffer buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 5, 3);
        assertEquals("005", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 42, 4);
        assertEquals("0042", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 123, 5);
        assertEquals("00123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 1234, 6);
        assertEquals("001234", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 12345, 7);
        assertEquals("0012345", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, -5, 3);
        assertEquals("-005", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, -42, 4);
        assertEquals("-0042", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, -123, 5);
        assertEquals("-00123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, Integer.MIN_VALUE, 12);
        assertEquals("-002147483648", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, Integer.MIN_VALUE, 5);
        assertEquals("-2147483648", buf.toString());
    }


    @Test
    public void testWritePaddedIntegerInt() throws IOException {
        StringWriter out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 5, 3);
        assertEquals("005", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 42, 4);
        assertEquals("0042", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 123, 5);
        assertEquals("00123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 1234, 6);
        assertEquals("001234", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 12345, 7);
        assertEquals("0012345", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, -5, 3);
        assertEquals("-005", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, -42, 4);
        assertEquals("-0042", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, -123, 5);
        assertEquals("-00123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, Integer.MIN_VALUE, 12);
        assertEquals("-002147483648", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, Integer.MIN_VALUE, 5);
        assertEquals("-2147483648", out.toString());
    }


    @Test
    public void testAppendUnpaddedIntegerInt() {
        StringBuffer buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, 5);
        assertEquals("5", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, 42);
        assertEquals("42", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, 123);
        assertEquals("123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, -5);
        assertEquals("-5", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, -42);
        assertEquals("-42", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, -123);
        assertEquals("-123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, Integer.MIN_VALUE);
        assertEquals("-2147483648", buf.toString());
    }


    @Test
    public void testAppendUnpaddedIntegerLong() {
        StringBuffer buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, 5L);
        assertEquals("5", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, 1234567890123L);
        assertEquals("1234567890123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendUnpaddedInteger(buf, Long.MIN_VALUE);
        assertEquals("-9223372036854775808", buf.toString());
    }


    @Test
    public void testWriteUnpaddedIntegerInt() throws IOException {
        StringWriter out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, 5);
        assertEquals("5", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, 42);
        assertEquals("42", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, 123);
        assertEquals("123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, -5);
        assertEquals("-5", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, -42);
        assertEquals("-42", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, -123);
        assertEquals("-123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, Integer.MIN_VALUE);
        assertEquals("-2147483648", out.toString());
    }


    @Test
    public void testWriteUnpaddedIntegerLong() throws IOException {
        StringWriter out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, 5L);
        assertEquals("5", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, 1234567890123L);
        assertEquals("1234567890123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writeUnpaddedInteger(out, Long.MIN_VALUE);
        assertEquals("-9223372036854775808", out.toString());
    }


    @Test
    public void testCalculateDigitCount() {
        assertEquals(1, FormatUtils.calculateDigitCount(0L));
        assertEquals(1, FormatUtils.calculateDigitCount(9L));
        assertEquals(2, FormatUtils.calculateDigitCount(10L));
        assertEquals(2, FormatUtils.calculateDigitCount(99L));
        assertEquals(3, FormatUtils.calculateDigitCount(100L));
        assertEquals(3, FormatUtils.calculateDigitCount(999L));
        assertEquals(4, FormatUtils.calculateDigitCount(1000L));
        assertEquals(4, FormatUtils.calculateDigitCount(9999L));
        assertEquals(5, FormatUtils.calculateDigitCount(10000L));
        assertEquals(10, FormatUtils.calculateDigitCount(1234567890L));
        assertEquals(2, FormatUtils.calculateDigitCount(-5L));
        assertEquals(3, FormatUtils.calculateDigitCount(-42L));
        assertEquals(20, FormatUtils.calculateDigitCount(Long.MIN_VALUE));
    }


    @Test
    public void testParseTwoDigits() {
        assertEquals(0, FormatUtils.parseTwoDigits("00", 0));
        assertEquals(42, FormatUtils.parseTwoDigits("42", 0));
        assertEquals(99, FormatUtils.parseTwoDigits("99", 0));
        assertEquals(34, FormatUtils.parseTwoDigits("1234", 2));
    }


    @Test
    public void testCreateErrorMessage() {
        assertEquals("Invalid format: \"abc\"", FormatUtils.createErrorMessage("abc", 0));
        assertEquals("Invalid format: \"abc\"", FormatUtils.createErrorMessage("abc", -1));
        assertEquals("Invalid format: \"abc\" is too short", FormatUtils.createErrorMessage("abc", 3));
        assertEquals("Invalid format: \"abc\" is too short", FormatUtils.createErrorMessage("abc", 5));
        assertEquals("Invalid format: \"abc\" is malformed at \"bc\"", FormatUtils.createErrorMessage("abc", 1));
    
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('x');
        }
        String longText = sb.toString();
        String result = FormatUtils.createErrorMessage(longText, 1);
        assertTrue(result.startsWith("Invalid format: \""));
        assertTrue(result.contains("..."));
        assertTrue(result.contains("is malformed at"));
    }


    @Test
    public void testAppendPaddedIntegerLong() {
        StringBuffer buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 5L, 3);
        assertEquals("005", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 1234567890123L, 5);
        assertEquals("1234567890123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, 1234567890123L, 20);
        assertEquals("00000001234567890123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, -1234567890123L, 20);
        assertEquals("-00000001234567890123", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, Long.MIN_VALUE, 25);
        assertEquals("-0000009223372036854775808", buf.toString());
    
        buf = new StringBuffer();
        FormatUtils.appendPaddedInteger(buf, Long.MIN_VALUE, 5);
        assertEquals("-9223372036854775808", buf.toString());
    }


    @Test
    public void testWritePaddedIntegerLong() throws IOException {
        StringWriter out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 5L, 3);
        assertEquals("005", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 1234567890123L, 5);
        assertEquals("1234567890123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, 1234567890123L, 20);
        assertEquals("00000001234567890123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, -1234567890123L, 20);
        assertEquals("-00000001234567890123", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, Long.MIN_VALUE, 25);
        assertEquals("-0000009223372036854775808", out.toString());
    
        out = new StringWriter();
        FormatUtils.writePaddedInteger(out, Long.MIN_VALUE, 5);
        assertEquals("-9223372036854775808", out.toString());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

