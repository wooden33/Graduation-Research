package org.joda.time.format;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.joda.time.DateTimeFieldType;

public class DateTimeFormatterBuilderTest {


    @Test
    public void testEmptyBuilderAndClear() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        assertFalse(b.canBuildFormatter());
        assertFalse(b.canBuildPrinter());
        assertFalse(b.canBuildParser());
        try {
            b.toFormatter();
            fail();
        } catch (UnsupportedOperationException ex) {}
        try {
            b.toPrinter();
            fail();
        } catch (UnsupportedOperationException ex) {}
        try {
            b.toParser();
            fail();
        } catch (UnsupportedOperationException ex) {}
        b.appendLiteral('x');
        assertTrue(b.canBuildFormatter());
        b.clear();
        assertFalse(b.canBuildFormatter());
        assertFalse(b.canBuildPrinter());
        assertFalse(b.canBuildParser());
    }


    @Test
    public void testAppendFormatterAndNullChecks() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.append((DateTimeFormatter) null);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.append((DateTimePrinter) null);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.append((DateTimeParser) null);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.append((DateTimePrinter) null, (DateTimeParser) null);
            fail();
        } catch (IllegalArgumentException ex) {}
    
        DateTimeFormatter f = new DateTimeFormatterBuilder().appendLiteral('a').toFormatter();
        b.append(f);
        assertTrue(b.canBuildFormatter());
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendOptional() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendOptional(null);
            fail();
        } catch (IllegalArgumentException ex) {}
        DateTimeParser p = new DateTimeFormatterBuilder().appendLiteral('a').toParser();
        b.appendOptional(p);
        assertTrue(b.canBuildParser());
        assertFalse(b.canBuildPrinter());
        DateTimeParser parser = b.toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(0, parser.parseInto(bucket, "x", 0));
        assertEquals(1, parser.parseInto(bucket, "a", 0));
    }


    @Test
    public void testAppendNumericConvenienceMethods() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendMillisOfSecond(3);
        b.appendMillisOfDay(1);
        b.appendSecondOfMinute(2);
        b.appendSecondOfDay(1);
        b.appendMinuteOfHour(2);
        b.appendMinuteOfDay(1);
        b.appendHourOfDay(2);
        b.appendClockhourOfDay(2);
        b.appendHourOfHalfday(2);
        b.appendClockhourOfHalfday(2);
        b.appendDayOfWeek(1);
        b.appendDayOfMonth(2);
        b.appendDayOfYear(1);
        b.appendWeekOfWeekyear(2);
        b.appendWeekyear(4, 4);
        b.appendMonthOfYear(2);
        b.appendYear(4, 4);
        b.appendYearOfEra(4, 4);
        b.appendYearOfCentury(2, 2);
        b.appendCenturyOfEra(1, 2);
        assertTrue(b.canBuildFormatter());
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendTwoDigitYear() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendTwoDigitYear(1950).toFormatter();
        assertEquals("70", f.print(0L));
    
        DateTimeFormatter fl = new DateTimeFormatterBuilder()
            .appendTwoDigitYear(1950, true).toFormatter();
        assertEquals("70", fl.print(0L));
    
        DateTimeFormatter fw = new DateTimeFormatterBuilder()
            .appendTwoDigitWeekyear(1950).toFormatter();
        assertNotNull(fw);
    
        DateTimeFormatter fwl = new DateTimeFormatterBuilder()
            .appendTwoDigitWeekyear(1950, true).toFormatter();
        assertNotNull(fwl);
    }


    @Test
    public void testAppendTextConvenienceMethods() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendHalfdayOfDayText();
        b.appendDayOfWeekText();
        b.appendDayOfWeekShortText();
        b.appendMonthOfYearText();
        b.appendMonthOfYearShortText();
        b.appendEraText();
        assertTrue(b.canBuildFormatter());
    }


    @Test
    public void testAppendText() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendText(null);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.appendShortText(null);
            fail();
        } catch (IllegalArgumentException ex) {}
    
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendText(DateTimeFieldType.monthOfYear()).toFormatter();
        assertEquals("January", f.print(0L));
    
        DateTimeFormatter fs = new DateTimeFormatterBuilder()
            .appendShortText(DateTimeFieldType.monthOfYear()).toFormatter();
        assertEquals("Jan", fs.print(0L));
    }


    @Test
    public void testAppendPattern() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendPattern("yyyy-MM-dd");
        DateTimeFormatter f = b.toFormatter();
        assertEquals("1970-01-01", f.print(0L));
        assertEquals(0L, f.withZoneUTC().parseMillis("1970-01-01"));
    }


    @Test
    public void testCharacterLiteralParsing() {
        DateTimeFormatter f = new DateTimeFormatterBuilder().appendLiteral('a').toFormatter();
        long expected = -org.joda.time.DateTimeZone.getDefault().getOffset(0L);
        assertEquals(expected, f.parseMillis("a"));
        assertEquals(expected, f.parseMillis("A"));
        try {
            f.parseMillis("");
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            f.parseMillis("b");
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testStringLiteralParsing() {
        DateTimeFormatter f = new DateTimeFormatterBuilder().appendLiteral("abc").toFormatter();
        long expected = -org.joda.time.DateTimeZone.getDefault().getOffset(0L);
        assertEquals(expected, f.parseMillis("abc"));
        assertEquals(expected, f.parseMillis("ABC"));
        assertEquals(expected, f.parseMillis("AbC"));
        try {
            f.parseMillis("");
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            f.parseMillis("ab");
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            f.parseMillis("abd");
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testAppendLiteralString() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendLiteral((String) null);
            fail();
        } catch (IllegalArgumentException ex) {}
        assertSame(b, b.appendLiteral(""));
        assertFalse(b.canBuildFormatter());
        b.appendLiteral("x");
        assertTrue(b.canBuildFormatter());
        b.appendLiteral("abc");
        DateTimeFormatter f = b.toFormatter();
        assertEquals("xabc", f.print(0L));
        assertEquals(0L, f.withZoneUTC().parseMillis("xabc"));
        try {
            f.parseMillis("xabd");
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testAppendFixedDecimal() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendFixedDecimal(null, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.appendFixedDecimal(org.joda.time.DateTimeFieldType.year(), 0);
            fail();
        } catch (IllegalArgumentException ex) {}
    
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFixedDecimal(org.joda.time.DateTimeFieldType.year(), 4).toFormatter();
        assertEquals("1970", f.print(0L));
        assertEquals(0L, f.withZoneUTC().parseMillis("1970"));
        try {
            f.parseMillis("197");
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            f.parseMillis("19701");
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testAppendFixedSignedDecimal() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendFixedSignedDecimal(null, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.appendFixedSignedDecimal(DateTimeFieldType.year(), 0);
            fail();
        } catch (IllegalArgumentException ex) {}
    
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFixedSignedDecimal(DateTimeFieldType.year(), 4).toFormatter();
        assertEquals("1970", f.print(0L));
        assertEquals(0L, f.withZoneUTC().parseMillis("1970"));
    }


    @Test
    public void testAppendParserArrayIncomplete() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        DateTimeParser p = new DateTimeFormatterBuilder().appendLiteral('a').toParser();
        try {
            b.append(null, new DateTimeParser[] {null, p});
            fail();
        } catch (IllegalArgumentException ex) {
            assertEquals("Incomplete parser array", ex.getMessage());
        }
    }


    @Test
    public void testAppendDecimalNegativeAfterAdjust() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendDecimal(DateTimeFieldType.year(), -1, -5);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testAppendDecimalPadded() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 4, 4).toFormatter();
        assertEquals("1970", f.print(0L));
    }


    @Test
    public void testAppendSignedDecimalNegativeAfterAdjust() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendSignedDecimal(DateTimeFieldType.year(), -1, -5);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testTimeZoneIdParseMatch() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(3, parser.parseInto(bucket, "UTC", 0));
        assertEquals(org.joda.time.DateTimeZone.UTC, bucket.getZone());
    }


    @Test
    public void testTimeZoneIdParseNoMatch() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(~0, parser.parseInto(bucket, "NotAZone", 0));
    }


    @Test
    public void testToFormatterPrinterOnly() {
        DateTimeFormatter f = new DateTimeFormatterBuilder().appendLiteral('a').toFormatter();
        assertTrue(f.isPrinter());
        assertTrue(f.isParser());
        assertEquals("a", f.print(0L));
    }


    @Test
    public void testAppendFractionNegativeAfterAdjust() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendFraction(DateTimeFieldType.secondOfDay(), -1, -5);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testToPrinter() {
        DateTimePrinter p = new DateTimeFormatterBuilder().appendLiteral('a').toPrinter();
        assertNotNull(p);
        StringBuffer buf = new StringBuffer();
        p.printTo(buf, 0L, null, 0, null, null);
        assertEquals("a", buf.toString());
    }


    @Test
    public void testAppendPrinterAndParser() {
        DateTimeFormatter f = new DateTimeFormatterBuilder().appendLiteral('a').toFormatter();
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.append(f.getPrinter(), f.getParser());
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendFractionOfSecond() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFractionOfSecond(3, 3).toFormatter();
        assertEquals("000", f.print(0L));
    }


    @Test
    public void testAppendFractionOfMinute() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFractionOfMinute(3, 3).toFormatter();
        assertEquals("000", f.print(0L));
    }


    @Test
    public void testAppendFractionOfHour() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFractionOfHour(3, 3).toFormatter();
        assertEquals("000", f.print(0L));
    }


    @Test
    public void testAppendTimeZoneNameWithLookup() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendTimeZoneName(new java.util.HashMap<String, org.joda.time.DateTimeZone>());
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendTimeZoneShortNameWithLookup() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendTimeZoneShortName(new java.util.HashMap<String, org.joda.time.DateTimeZone>());
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendTimeZoneId() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendTimeZoneId();
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendTimeZoneOffsetSingle() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendTimeZoneOffset("Z", true, 1, 4);
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendTimeZoneOffsetSeparate() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.appendTimeZoneOffset("Z", "Z", true, 1, 4);
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendUnknownString() {
        StringBuffer buf = new StringBuffer();
        DateTimeFormatterBuilder.appendUnknownString(buf, 3);
        assertEquals("\ufffd\ufffd\ufffd", buf.toString());
    }


    @Test
    public void testPrintUnknownString() throws Exception {
        java.io.StringWriter w = new java.io.StringWriter();
        DateTimeFormatterBuilder.printUnknownString(w, 2);
        assertEquals("\ufffd\ufffd", w.toString());
    }


    @Test
    public void testTimeZoneIdEstimates() {
        DateTimeFormatterBuilder.TimeZoneId id = DateTimeFormatterBuilder.TimeZoneId.INSTANCE;
        assertTrue(id.estimatePrintedLength() > 0);
        assertEquals(id.estimatePrintedLength(), id.estimateParsedLength());
    }


    @Test
    public void testAppendDecimal() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendDecimal(null, 1, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.appendDecimal(DateTimeFieldType.year(), -1, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
    
        // maxDigits < minDigits is adjusted up to minDigits, so (1, 0) becomes (1, 1)
        // and is valid; it must not throw.
        DateTimeFormatter f0 = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 1, 0).toFormatter();
        assertEquals("1970", f0.print(0L));
    
        DateTimeFormatter f1 = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 1, 4).toFormatter();
        assertEquals("1970", f1.print(0L));
    
        DateTimeFormatter f2 = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 4, 4).toFormatter();
        assertEquals("1970", f2.print(0L));
    
        // maxDigits < minDigits gets adjusted
        DateTimeFormatter f3 = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 4, 2).toFormatter();
        assertEquals("1970", f3.print(0L));
    }


    @Test
    public void testAppendSignedDecimal() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendSignedDecimal(null, 1, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.appendSignedDecimal(DateTimeFieldType.year(), -1, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
    
        // maxDigits < minDigits is adjusted up to minDigits, so (1, 0) becomes (1, 1)
        // and is valid; it must not throw.
        DateTimeFormatter f0 = new DateTimeFormatterBuilder()
            .appendSignedDecimal(DateTimeFieldType.year(), 1, 0).toFormatter();
        assertEquals("1970", f0.print(0L));
    
        DateTimeFormatter f1 = new DateTimeFormatterBuilder()
            .appendSignedDecimal(DateTimeFieldType.year(), 1, 4).toFormatter();
        assertEquals("1970", f1.print(0L));
    
        DateTimeFormatter f2 = new DateTimeFormatterBuilder()
            .appendSignedDecimal(DateTimeFieldType.year(), 4, 4).toFormatter();
        assertEquals("1970", f2.print(0L));
    }


    @Test
    public void testTimeZoneIdPrintTo() throws Exception {
        DateTimeFormatterBuilder.TimeZoneId id = DateTimeFormatterBuilder.TimeZoneId.INSTANCE;
        StringBuffer buf = new StringBuffer();
        id.printTo(buf, 0L, null, 0, org.joda.time.DateTimeZone.UTC, null);
        assertEquals("UTC", buf.toString());
    }


    @Test
    public void testAppendFractionOfDay() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFractionOfDay(3, 3).toFormatter();
        assertEquals("000", f.withZoneUTC().print(0L));
    }


    @Test
    public void testAppendParserArrayIncompleteFirstNull() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        DateTimeParser p = new DateTimeFormatterBuilder().appendLiteral('a').toParser();
        try {
            b.append(null, new DateTimeParser[] {null, p});
            fail();
        } catch (IllegalArgumentException ex) {
            assertEquals("Incomplete parser array", ex.getMessage());
        }
    }


    @Test
    public void testAppendPrinterNullParsersArray() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        DateTimePrinter printer = new DateTimeFormatterBuilder().appendLiteral('a').toPrinter();
        try {
            b.append(printer, (DateTimeParser[]) null);
            fail();
        } catch (IllegalArgumentException ex) {
            assertEquals("No parsers supplied", ex.getMessage());
        }
    }


    @Test
    public void testAppendDecimalPaddedBranch() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 4, 4).toFormatter();
        assertEquals("1970", f.print(0L));
    }


    @Test
    public void testAppendDecimalNegativeMinDigits() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendDecimal(DateTimeFieldType.year(), -1, 4);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testAppendSignedDecimalUnpaddedBranch() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendSignedDecimal(DateTimeFieldType.year(), 1, 4).toFormatter();
        assertEquals("1970", f.print(0L));
    }


    @Test
    public void testTimeZoneIdParseMatchPosition() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        int pos = parser.parseInto(bucket, "UTC", 0);
        assertTrue(pos > 0);
        assertEquals(org.joda.time.DateTimeZone.UTC, bucket.getZone());
    }


    @Test
    public void testTimeZoneIdParseNoMatchPosition() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(~0, parser.parseInto(bucket, "NotAZone", 0));
    }


    @Test
    public void testAppendFractionNegativeMinDigits() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendFraction(DateTimeFieldType.secondOfDay(), -1, 4);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testTimeZoneIdPrintToNullZoneBuffer() {
        DateTimeFormatterBuilder.TimeZoneId id = DateTimeFormatterBuilder.TimeZoneId.INSTANCE;
        StringBuffer buf = new StringBuffer();
        id.printTo(buf, 0L, null, 0, null, null);
        assertEquals("", buf.toString());
    }


    @Test
    public void testTimeZoneIdPrintToNullZoneWriter() throws Exception {
        DateTimeFormatterBuilder.TimeZoneId id = DateTimeFormatterBuilder.TimeZoneId.INSTANCE;
        java.io.StringWriter w = new java.io.StringWriter();
        id.printTo(w, 0L, null, 0, null, null);
        assertEquals("", w.toString());
    }


    @Test
    public void testAppendFraction() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendFraction(null, 1, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
        try {
            b.appendFraction(DateTimeFieldType.secondOfDay(), -1, 2);
            fail();
        } catch (IllegalArgumentException ex) {}
    
        // maxDigits < minDigits is adjusted up to minDigits, so (1, 0) becomes (1, 1)
        // and is valid; it must not throw.
        DateTimeFormatter f0 = new DateTimeFormatterBuilder()
            .appendFraction(DateTimeFieldType.secondOfDay(), 1, 0).toFormatter();
        assertEquals("0", f0.print(0L));
    
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFractionOfSecond(3, 3).toFormatter();
        assertEquals("000", f.print(0L));
    
        DateTimeFormatter f2 = new DateTimeFormatterBuilder()
            .appendFractionOfMinute(3, 3).toFormatter();
        assertEquals("000", f2.print(0L));
    
        DateTimeFormatter f3 = new DateTimeFormatterBuilder()
            .appendFractionOfHour(3, 3).toFormatter();
        assertEquals("000", f3.print(0L));
    
        DateTimeFormatter f4 = new DateTimeFormatterBuilder()
            .appendFractionOfDay(3, 3).toFormatter();
        assertEquals("000", f4.withZoneUTC().print(0L));
    }


    @Test
    public void testAppendParserArrayNullInMiddle() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        DateTimeParser p = new DateTimeFormatterBuilder().appendLiteral('a').toParser();
        try {
            b.append(null, new DateTimeParser[] {null, p});
            fail();
        } catch (IllegalArgumentException ex) {
            assertEquals("Incomplete parser array", ex.getMessage());
        }
    }


    @Test
    public void testAppendParserArrayMultipleNonNull() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        DateTimeParser p1 = new DateTimeFormatterBuilder().appendLiteral('a').toParser();
        DateTimeParser p2 = new DateTimeFormatterBuilder().appendLiteral('b').toParser();
        b.append(null, new DateTimeParser[] {p1, p2});
        assertTrue(b.canBuildParser());
        assertFalse(b.canBuildPrinter());
        DateTimeParser parser = b.toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(1, parser.parseInto(bucket, "a", 0));
        assertEquals(1, parser.parseInto(bucket, "b", 0));
    }


    @Test
    public void testAppendDecimalUnpaddedBranch() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 1, 4).toFormatter();
        assertEquals("1970", f.print(0L));
    }


    @Test
    public void testAppendSignedDecimalInvalidDigits() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendSignedDecimal(DateTimeFieldType.year(), 0, 0);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testTimeZoneIdParseBranches() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(~0, parser.parseInto(bucket, "NotAZone", 0));
        DateTimeParserBucket bucket2 = new DateTimeParserBucket(0L, null, null, 0);
        int pos = parser.parseInto(bucket2, "Etc/UTC", 0);
        assertTrue(pos > 0);
        assertEquals(org.joda.time.DateTimeZone.forID("Etc/UTC"), bucket2.getZone());
    }


    @Test
    public void testAppendFractionAdjustThenThrow() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendFraction(DateTimeFieldType.secondOfDay(), -1, -5);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testAppendFractionValid() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendFraction(DateTimeFieldType.secondOfDay(), 3, 3).toFormatter();
        assertEquals("000", f.print(0L));
    }


    @Test
    public void testTimeZoneIdPrintToWriterWithZone() throws Exception {
        DateTimeFormatterBuilder.TimeZoneId id = DateTimeFormatterBuilder.TimeZoneId.INSTANCE;
        java.io.StringWriter w = new java.io.StringWriter();
        id.printTo(w, 0L, null, 0, org.joda.time.DateTimeZone.UTC, null);
        assertEquals("UTC", w.toString());
    }


    @Test
    public void testAppendSingleNullParserArray() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.append(null, new DateTimeParser[] {null});
            fail();
        } catch (IllegalArgumentException ex) {
            assertEquals("No parser supplied", ex.getMessage());
        }
    }


    @Test
    public void testAppendDecimalPaddedBranchPrints() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 4, 4).toFormatter();
        assertEquals("1970", f.print(0L));
    }


    @Test
    public void testAppendDecimalUnpaddedBranchPrints() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 1, 4).toFormatter();
        assertEquals("1970", f.print(0L));
    }


    @Test
    public void testTimeZoneIdParseNoMatchReturnsComplement() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(~0, parser.parseInto(bucket, "NotAZone", 0));
    }


    @Test
    public void testToFormatterEmptyThrows() {
        try {
            new DateTimeFormatterBuilder().toFormatter();
            fail();
        } catch (UnsupportedOperationException ex) {
            assertEquals("Both printing and parsing not supported", ex.getMessage());
        }
    }


    @Test
    public void testAppendFractionZeroDigitsThrows() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendFraction(DateTimeFieldType.secondOfDay(), 0, 0);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testAppendPrinter() {
        DateTimePrinter p = new DateTimeFormatterBuilder().appendLiteral('a').toPrinter();
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.append(p);
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
    }


    @Test
    public void testAppendDecimalUnpaddedBranchPrintsYear() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 1, 4).toFormatter();
        assertEquals("1970", f.print(0L));
        assertEquals(0L, f.withZoneUTC().parseMillis("1970"));
    }


    @Test
    public void testTimeZoneIdParseMatchNotLonger() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(3, parser.parseInto(bucket, "UTC", 0));
        assertEquals(org.joda.time.DateTimeZone.UTC, bucket.getZone());
    }


    @Test
    public void testTimeZoneIdParseNoMatchComplement() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(~0, parser.parseInto(bucket, "NotAZone", 0));
        assertEquals(~2, parser.parseInto(bucket, "xxNotAZone", 2));
    }


    @Test
    public void testAppendNullPrinterSingleNullParserArrayThrows() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.append(null, new DateTimeParser[] {null});
            fail();
        } catch (IllegalArgumentException ex) {
            assertEquals("No parser supplied", ex.getMessage());
        }
    }


    @Test
    public void testAppendDecimalUnpaddedBranchMinDigitsOne() {
        DateTimeFormatter f = new DateTimeFormatterBuilder()
            .appendDecimal(DateTimeFieldType.year(), 1, 4).toFormatter();
        assertEquals("1970", f.print(0L));
        assertEquals(0L, f.withZoneUTC().parseMillis("1970"));
    }


    @Test
    public void testTimeZoneIdParseNoMatchReturnsComplementOfPosition() {
        DateTimeParser parser = new DateTimeFormatterBuilder().appendTimeZoneId().toParser();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, 0);
        assertEquals(~0, parser.parseInto(bucket, "NotAZone", 0));
        assertEquals(~2, parser.parseInto(bucket, "xxNotAZone", 2));
    }


    @Test
    public void testToFormatterEmptyBuilderThrows() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        assertFalse(b.canBuildPrinter());
        assertFalse(b.canBuildParser());
        try {
            b.toFormatter();
            fail();
        } catch (UnsupportedOperationException ex) {
            assertEquals("Both printing and parsing not supported", ex.getMessage());
        }
    }


    @Test
    public void testAppendPrinterOnly() {
        DateTimePrinter p = new DateTimeFormatterBuilder().appendLiteral('a').toPrinter();
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        b.append(p);
        assertTrue(b.canBuildPrinter());
        assertTrue(b.canBuildParser());
        DateTimePrinter built = b.toPrinter();
        StringBuffer buf = new StringBuffer();
        built.printTo(buf, 0L, null, 0, null, null);
        assertEquals("a", buf.toString());
    }


    @Test
    public void testAppendDecimalAdjustThenThrow() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.appendDecimal(DateTimeFieldType.year(), -1, -5);
            fail();
        } catch (IllegalArgumentException ex) {}
    }


    @Test
    public void testToFormatterEmptyThrowsMessage() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        assertFalse(b.canBuildPrinter());
        assertFalse(b.canBuildParser());
        try {
            b.toFormatter();
            fail();
        } catch (UnsupportedOperationException ex) {
            assertEquals("Both printing and parsing not supported", ex.getMessage());
        }
    }


    @Test
    public void testAppendNullPrinterSingleNullParserArrayThrowsFixed() {
        DateTimeFormatterBuilder b = new DateTimeFormatterBuilder();
        try {
            b.append(null, new DateTimeParser[] {null});
            fail();
        } catch (IllegalArgumentException ex) {
            assertEquals("No parser supplied", ex.getMessage());
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

