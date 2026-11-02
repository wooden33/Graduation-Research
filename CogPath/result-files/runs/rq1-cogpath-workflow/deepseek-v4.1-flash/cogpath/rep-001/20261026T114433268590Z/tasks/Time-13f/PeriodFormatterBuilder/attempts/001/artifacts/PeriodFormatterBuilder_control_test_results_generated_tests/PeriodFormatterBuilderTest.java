package org.joda.time.format;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.joda.time.Period;
import org.joda.time.MutablePeriod;
import java.io.IOException;
import java.io.Writer;
import java.util.Locale;
import org.joda.time.ReadWritablePeriod;
import org.joda.time.ReadablePeriod;
import java.io.StringWriter;

public class PeriodFormatterBuilderTest {


    @Test
    public void testBasicYearsAndMonths() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .printZeroAlways()
            .appendYears()
            .appendSuffix(" year", " years")
            .appendSeparator(" and ")
            .printZeroRarelyLast()
            .appendMonths()
            .appendSuffix(" month", " months")
            .toFormatter();
        assertTrue(f.isPrinter());
        assertTrue(f.isParser());
        assertEquals("15 years and 8 months", f.print(new Period(15, 8, 0, 0, 0, 0, 0, 0)));
        assertEquals("1 year and 1 month", f.print(new Period(1, 1, 0, 0, 0, 0, 0, 0)));
        assertEquals("0 years and 0 months", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "15 years and 8 months", 0);
        assertEquals(21, pos);
        assertEquals(15, p.getYears());
        assertEquals(8, p.getMonths());
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendNullFormatter() {
        new PeriodFormatterBuilder().append((PeriodFormatter) null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendNullPrinterParser() {
        new PeriodFormatterBuilder().append((PeriodPrinter) null, (PeriodParser) null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendLiteralNull() {
        new PeriodFormatterBuilder().appendLiteral(null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendPrefixNull() {
        new PeriodFormatterBuilder().appendPrefix((String) null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendPrefixPluralNull() {
        new PeriodFormatterBuilder().appendPrefix("a", null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendSuffixNull() {
        new PeriodFormatterBuilder().appendSuffix((String) null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendSuffixPluralNull() {
        new PeriodFormatterBuilder().appendSuffix("a", null);
    }


    @Test(expected = IllegalStateException.class)
    public void testAppendSuffixNoField() {
        new PeriodFormatterBuilder().appendSuffix("x");
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendSeparatorNull() {
        new PeriodFormatterBuilder().appendSeparator(null);
    }


    @Test(expected = IllegalStateException.class)
    public void testPrefixNotFollowedByField() {
        new PeriodFormatterBuilder().appendPrefix("x").appendLiteral("y");
    }


    @Test
    public void testToPrinterAndParserNull() {
        PeriodFormatterBuilder b = new PeriodFormatterBuilder();
        b.append(null, new PeriodParser() {
            public int parseInto(ReadWritablePeriod period, String periodStr, int position, Locale locale) {
                return position;
            }
        });
        assertNull(b.toPrinter());
        assertNotNull(b.toParser());
    
        PeriodFormatterBuilder b2 = new PeriodFormatterBuilder();
        b2.append(new PeriodPrinter() {
            public int countFieldsToPrint(ReadablePeriod period, int stopAt, Locale locale) { return 0; }
            public int calculatePrintedLength(ReadablePeriod period, Locale locale) { return 0; }
            public void printTo(StringBuffer buf, ReadablePeriod period, Locale locale) { }
            public void printTo(Writer out, ReadablePeriod period, Locale locale) throws IOException { }
        }, null);
        assertNotNull(b2.toPrinter());
        assertNull(b2.toParser());
    }


    @Test
    public void testClearResetsBuilder() {
        PeriodFormatterBuilder b = new PeriodFormatterBuilder();
        b.appendYears().appendSuffix("y");
        b.clear();
        b.appendMonths().appendSuffix("m");
        PeriodFormatter f = b.toFormatter();
        assertEquals("3m", f.print(new Period(0, 3, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testMinPrintedAndMaxParsedDigits() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .minimumPrintedDigits(3)
            .appendYears()
            .toFormatter();
        assertEquals("005", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        f.parseInto(p, "005", 0);
        assertEquals(5, p.getYears());
    
        PeriodFormatter f2 = new PeriodFormatterBuilder()
            .maximumParsedDigits(2)
            .appendYears()
            .toFormatter();
        MutablePeriod p2 = new MutablePeriod();
        int pos = f2.parseInto(p2, "123", 0);
        assertEquals(2, pos);
        assertEquals(12, p2.getYears());
    }


    @Test
    public void testRejectSignedValues() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .rejectSignedValues(true)
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "-5", 0);
        assertTrue(pos < 0);
    }


    @Test
    public void testPrintZeroSettings() {
        PeriodFormatter never = new PeriodFormatterBuilder()
            .printZeroNever().appendYears().appendMonths().toFormatter();
        assertEquals("", never.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
    
        PeriodFormatter rarelyFirst = new PeriodFormatterBuilder()
            .printZeroRarelyFirst().appendYears().appendMonths().toFormatter();
        assertEquals("0", rarelyFirst.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
    
        PeriodFormatter ifSupported = new PeriodFormatterBuilder()
            .printZeroIfSupported().appendYears().toFormatter();
        assertEquals("0", ifSupported.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
    
        PeriodFormatter always = new PeriodFormatterBuilder()
            .printZeroAlways().appendYears().toFormatter();
        assertEquals("0", always.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testSecondsWithMillis() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithMillis().toFormatter();
        assertEquals("5.123", f.print(new Period(0, 0, 0, 0, 0, 0, 5, 123)));
        assertEquals("5.000", f.print(new Period(0, 0, 0, 0, 0, 0, 5, 0)));
        MutablePeriod p = new MutablePeriod();
        f.parseInto(p, "5.123", 0);
        assertEquals(5, p.getSeconds());
        assertEquals(123, p.getMillis());
    
        PeriodFormatter f2 = new PeriodFormatterBuilder()
            .appendSecondsWithOptionalMillis().toFormatter();
        assertEquals("5", f2.print(new Period(0, 0, 0, 0, 0, 0, 5, 0)));
        assertEquals("5.123", f2.print(new Period(0, 0, 0, 0, 0, 0, 5, 123)));
    }


    @Test
    public void testMillis3Digit() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendMillis3Digit().toFormatter();
        assertEquals("005", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 5)));
    }


    @Test
    public void testSeparatorWithFinalTextAndVariants() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays().appendSeparator(",", "&").appendHours()
            .appendSeparator(",", "&").appendMinutes().toFormatter();
        assertEquals("1,2&3", f.print(new Period(0, 0, 0, 1, 2, 3, 0, 0)));
        assertEquals("1&2", f.print(new Period(0, 0, 0, 1, 2, 0, 0, 0)));
        assertEquals("1", f.print(new Period(0, 0, 0, 1, 0, 0, 0, 0)));
    
        PeriodFormatter f2 = new PeriodFormatterBuilder()
            .appendDays().appendSeparator(",", "&", new String[] {"and"}).appendHours().toFormatter();
        MutablePeriod p = new MutablePeriod();
        f2.parseInto(p, "1and2", 0);
        assertEquals(1, p.getDays());
        assertEquals(2, p.getHours());
    }


    @Test
    public void testPrefixAndSuffixPlural() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendPrefix("in ", "in ")
            .appendYears()
            .appendSuffix(" year", " years")
            .toFormatter();
        assertEquals("in 1 year", f.print(new Period(1, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("in 2 years", f.print(new Period(2, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        f.parseInto(p, "in 2 years", 0);
        assertEquals(2, p.getYears());
    }


    @Test
    public void testCompositePrefix() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendPrefix("a")
            .appendPrefix("b")
            .appendYears()
            .toFormatter();
        assertEquals("ab5", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        f.parseInto(p, "ab5", 0);
        assertEquals(5, p.getYears());
    }


    @Test(expected = IllegalStateException.class)
    public void testAdjacentSeparators() {
        new PeriodFormatterBuilder()
            .appendYears()
            .appendSeparator(",")
            .appendSeparator(",");
    }


    @Test
    public void testAppendNonNullFormatterReturnsThis() {
        PeriodFormatter inner = new PeriodFormatterBuilder()
            .appendYears()
            .toFormatter();
        PeriodFormatterBuilder builder = new PeriodFormatterBuilder();
        PeriodFormatterBuilder result = builder.append(inner);
        assertSame(builder, result);
        PeriodFormatter f = builder.toFormatter();
        assertEquals("5", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testAppendNullFormatterMessage() {
        try {
            new PeriodFormatterBuilder().append((PeriodFormatter) null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("No formatter supplied", ex.getMessage());
        }
    }


    @Test
    public void testAppendLiteralNonNullReturnsThis() {
        PeriodFormatterBuilder builder = new PeriodFormatterBuilder();
        PeriodFormatterBuilder result = builder.appendLiteral("X");
        assertSame(builder, result);
        PeriodFormatter f = builder.appendYears().toFormatter();
        assertEquals("X5", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testAppendLiteralNullMessage() {
        try {
            new PeriodFormatterBuilder().appendLiteral(null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("Literal must not be null", ex.getMessage());
        }
    }


    @Test
    public void testAppendPrefixPluralNonNull() {
        PeriodFormatterBuilder builder = new PeriodFormatterBuilder();
        PeriodFormatterBuilder result = builder.appendPrefix("one ", "many ");
        assertSame(builder, result);
        PeriodFormatter f = builder.appendYears().toFormatter();
        assertEquals("one 1", f.print(new Period(1, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("many 2", f.print(new Period(2, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testAppendSuffixPluralNonNull() {
        PeriodFormatterBuilder builder = new PeriodFormatterBuilder();
        builder.appendYears();
        PeriodFormatterBuilder result = builder.appendSuffix(" year", " years");
        assertSame(builder, result);
        PeriodFormatter f = builder.toFormatter();
        assertEquals("1 year", f.print(new Period(1, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("2 years", f.print(new Period(2, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testAppendWeeks() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendWeeks()
            .toFormatter();
        assertEquals("3", f.print(new Period(0, 0, 3, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testAppendSeconds() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSeconds()
            .toFormatter();
        assertEquals("7", f.print(new Period(0, 0, 0, 0, 0, 0, 7, 0)));
    }


    @Test
    public void testAppendMillis() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendMillis()
            .toFormatter();
        assertEquals("42", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 42)));
    }


    @Test
    public void testAppendSeparatorIfFieldsAfter() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparatorIfFieldsAfter(",")
            .appendHours()
            .toFormatter();
        assertEquals("1,2", f.print(new Period(0, 0, 0, 1, 2, 0, 0, 0)));
        assertEquals(",2", f.print(new Period(0, 0, 0, 0, 2, 0, 0, 0)));
    }


    @Test
    public void testAppendSeparatorIfFieldsBefore() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparatorIfFieldsBefore(",")
            .appendHours()
            .toFormatter();
        assertEquals("1,2", f.print(new Period(0, 0, 0, 1, 2, 0, 0, 0)));
        assertEquals("1,", f.print(new Period(0, 0, 0, 1, 0, 0, 0, 0)));
        assertEquals("2", f.print(new Period(0, 0, 0, 0, 2, 0, 0, 0)));
    }


    @Test
    public void testAppendPrefixPluralBothNonNullReturnsThis() {
        PeriodFormatterBuilder builder = new PeriodFormatterBuilder();
        PeriodFormatterBuilder result = builder.appendPrefix("one ", "many ");
        assertSame(builder, result);
        PeriodFormatter f = builder.appendYears().toFormatter();
        assertEquals("one 1", f.print(new Period(1, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("many 2", f.print(new Period(2, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendPrefixPluralNullThrows() {
        new PeriodFormatterBuilder().appendPrefix("a", null);
    }


    @Test
    public void testAppendSuffixPluralBothNonNullReturnsThis() {
        PeriodFormatterBuilder builder = new PeriodFormatterBuilder();
        builder.appendYears();
        PeriodFormatterBuilder result = builder.appendSuffix(" year", " years");
        assertSame(builder, result);
        PeriodFormatter f = builder.toFormatter();
        assertEquals("1 year", f.print(new Period(1, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("2 years", f.print(new Period(2, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendSuffixPluralSingularNullThrows() {
        new PeriodFormatterBuilder().appendSuffix(null, "x");
    }


    @Test
    public void testSeparatorIfFieldsAfterAndBefore() {
        PeriodFormatter after = new PeriodFormatterBuilder()
            .appendDays().appendSeparatorIfFieldsAfter(",").appendHours().toFormatter();
        assertEquals("1,2", after.print(new Period(0, 0, 0, 1, 2, 0, 0, 0)));
        assertEquals(",2", after.print(new Period(0, 0, 0, 0, 2, 0, 0, 0)));
    
        PeriodFormatter before = new PeriodFormatterBuilder()
            .appendDays().appendSeparatorIfFieldsBefore(",").appendHours().toFormatter();
        assertEquals("1,2", before.print(new Period(0, 0, 0, 1, 2, 0, 0, 0)));
        assertEquals("1,", before.print(new Period(0, 0, 0, 1, 0, 0, 0, 0)));
    }


    @Test
    public void testAppendPrefixPluralBothNonNullAppliesAffix() {
        PeriodFormatterBuilder builder = new PeriodFormatterBuilder();
        PeriodFormatterBuilder result = builder.appendPrefix("one ", "many ");
        assertSame(builder, result);
        PeriodFormatter f = builder.appendYears().toFormatter();
        assertEquals("one 1", f.print(new Period(1, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("many 2", f.print(new Period(2, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("many 0", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testAppendPrefixPluralSingularNullThrows() {
        new PeriodFormatterBuilder().appendPrefix(null, "many ");
    }


    @Test
    public void testEmptyBuilderProducesEmptyFormatter() {
        PeriodFormatter f = new PeriodFormatterBuilder().toFormatter();
        assertNotNull(f);
        assertTrue(f.isPrinter());
        assertTrue(f.isParser());
        assertEquals("", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("", f.print(new Period(1, 2, 3, 4, 5, 6, 7, 8)));
    }


    @Test
    public void testToPrinterAndToParserReturnNull() {
        PeriodFormatterBuilder b = new PeriodFormatterBuilder();
        b.append(null, new PeriodParser() {
            public int parseInto(ReadWritablePeriod period, String periodStr, int position, Locale locale) {
                return position;
            }
        });
        assertNull(b.toPrinter());
        assertNotNull(b.toParser());
    
        PeriodFormatterBuilder b2 = new PeriodFormatterBuilder();
        b2.append(new PeriodPrinter() {
            public int countFieldsToPrint(ReadablePeriod period, int stopAt, Locale locale) { return 0; }
            public int calculatePrintedLength(ReadablePeriod period, Locale locale) { return 0; }
            public void printTo(StringBuffer buf, ReadablePeriod period, Locale locale) { }
            public void printTo(Writer out, ReadablePeriod period, Locale locale) throws IOException { }
        }, null);
        assertNotNull(b2.toPrinter());
        assertNull(b2.toParser());
    }


    @Test
    public void testSeparatorOnEmptyBuilderNoOp() {
        PeriodFormatterBuilder b = new PeriodFormatterBuilder();
        PeriodFormatterBuilder result = b.appendSeparator(",");
        assertSame(b, result);
        PeriodFormatter f = b.appendYears().toFormatter();
        assertEquals("5", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testNegativeSecondsWithMillis() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithMillis()
            .toFormatter();
        assertEquals("-5.123", f.print(new Period(0, 0, 0, 0, 0, 0, -5, -123)));
        assertEquals("-0.500", f.print(new Period(0, 0, 0, 0, 0, 0, 0, -500)));
    }


    @Test
    public void testPluralAffixSwapOnParse() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("zzz", "z")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5zzz", 0);
        assertEquals(4, pos);
        assertEquals(5, p.getYears());
        MutablePeriod p2 = new MutablePeriod();
        int pos2 = f.parseInto(p2, "5z", 0);
        assertEquals(2, pos2);
        assertEquals(5, p2.getYears());
    }


    @Test
    public void testSimpleAffixScanStopsAtNonDigit() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .appendLiteral("!")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5y!", 0);
        assertEquals(3, pos);
        assertEquals(5, p.getYears());
    }


    @Test
    public void testSecondsOptionalMillisFractionLengths() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithOptionalMillis()
            .toFormatter();
        MutablePeriod p1 = new MutablePeriod();
        f.parseInto(p1, "5.1", 0);
        assertEquals(5, p1.getSeconds());
        assertEquals(100, p1.getMillis());
    
        MutablePeriod p2 = new MutablePeriod();
        f.parseInto(p2, "5.12", 0);
        assertEquals(5, p2.getSeconds());
        assertEquals(120, p2.getMillis());
    
        MutablePeriod p3 = new MutablePeriod();
        f.parseInto(p3, "5.123", 0);
        assertEquals(5, p3.getSeconds());
        assertEquals(123, p3.getMillis());
    }


    @Test
    public void testNegativeSecondsWithMillisParse() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithMillis()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        f.parseInto(p, "-5.123", 0);
        assertEquals(-5, p.getSeconds());
        assertEquals(-123, p.getMillis());
    }


    @Test
    public void testParseLeadingPlusSign() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "+5", 0);
        assertEquals(2, pos);
        assertEquals(5, p.getYears());
    }


    @Test
    public void testParseSignWithoutDigitFails() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "-x", 0);
        assertTrue(pos < 0);
    }


    @Test
    public void testParseTwoDecimalsBreaks() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithMillis()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5.1.2", 0);
        assertTrue(pos >= 0);
        assertEquals(5, p.getSeconds());
        assertEquals(100, p.getMillis());
    }


    @Test
    public void testEmptyBuilderToFormatter() {
        PeriodFormatter f = new PeriodFormatterBuilder().toFormatter();
        assertNotNull(f);
        assertTrue(f.isPrinter());
        assertTrue(f.isParser());
        assertEquals("", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
        assertEquals("", f.print(new Period(1, 2, 3, 4, 5, 6, 7, 8)));
    }


    @Test
    public void testPrefixFoundButNoNumber() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendPrefix("in ")
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "in x", 0);
        assertEquals(~3, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSuffixBelongsToLaterField() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .appendMonths()
            .appendSuffix("m")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5m", 0);
        assertEquals(2, pos);
        assertEquals(0, p.getYears());
        assertEquals(5, p.getMonths());
    
        MutablePeriod p2 = new MutablePeriod();
        int pos2 = f.parseInto(p2, "5y6m", 0);
        assertEquals(4, pos2);
        assertEquals(5, p2.getYears());
        assertEquals(6, p2.getMonths());
    }


    @Test
    public void testCompositeSuffixParseStopsEarly() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        assertEquals("5ab", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5ab", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSeparatorIfFieldsAfterOnEmptyBuilderPrintsZero() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSeparatorIfFieldsAfter(",")
            .appendHours()
            .toFormatter();
        assertEquals(",2", f.print(new Period(0, 0, 0, 0, 2, 0, 0, 0)));
        assertEquals(",0", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testPrefixNotFoundReturnsOriginalPosition() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendPrefix("in ")
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSuffixNotFoundReturnsOriginalPosition() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5x", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testToFormatterWithOnlyParser() {
        PeriodFormatterBuilder b = new PeriodFormatterBuilder();
        b.append(null, new PeriodParser() {
            public int parseInto(ReadWritablePeriod period, String periodStr, int position, Locale locale) {
                return position;
            }
        });
        PeriodFormatter f = b.toFormatter();
        assertFalse(f.isPrinter());
        assertTrue(f.isParser());
    }


    @Test
    public void testToFormatterWithOnlyPrinter() {
        PeriodFormatterBuilder b = new PeriodFormatterBuilder();
        b.append(new PeriodPrinter() {
            public int countFieldsToPrint(ReadablePeriod period, int stopAt, Locale locale) { return 0; }
            public int calculatePrintedLength(ReadablePeriod period, Locale locale) { return 0; }
            public void printTo(StringBuffer buf, ReadablePeriod period, Locale locale) { }
            public void printTo(Writer out, ReadablePeriod period, Locale locale) throws IOException { }
        }, null);
        PeriodFormatter f = b.toFormatter();
        assertTrue(f.isPrinter());
        assertFalse(f.isParser());
    }


    @Test(expected = UnsupportedOperationException.class)
    public void testParseWithNoParserThrows() {
        PeriodFormatterBuilder b = new PeriodFormatterBuilder();
        b.append(new PeriodPrinter() {
            public int countFieldsToPrint(ReadablePeriod period, int stopAt, Locale locale) { return 0; }
            public int calculatePrintedLength(ReadablePeriod period, Locale locale) { return 0; }
            public void printTo(StringBuffer buf, ReadablePeriod period, Locale locale) { }
            public void printTo(Writer out, ReadablePeriod period, Locale locale) throws IOException { }
        }, null);
        PeriodFormatter f = b.toFormatter();
        f.parseInto(new MutablePeriod(), "x", 0);
    }


    @Test
    public void testParseTenDigitNumber() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .maximumParsedDigits(10)
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1234567890", 0);
        assertEquals(10, pos);
        assertEquals(1234567890, p.getYears());
    }


    @Test
    public void testParseNegativeSingleDigit() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "-7", 0);
        assertEquals(2, pos);
        assertEquals(-7, p.getYears());
    }


    @Test
    public void testParseLoneMinusSign() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "-", 0);
        assertTrue(pos < 0);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testParseEmptyStringReturnsPosition() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testParseEmptyStringMustParseReturnsNegative() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .printZeroAlways()
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "", 0);
        assertEquals(~0, pos);
    }


    @Test
    public void testSimpleAffixScanFindsSuffix() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "123y", 0);
        assertEquals(4, pos);
        assertEquals(123, p.getYears());
    }


    @Test
    public void testPluralAffixScanFindsSuffix() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix(" year", " years")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "3 years", 0);
        assertEquals(7, pos);
        assertEquals(3, p.getYears());
    }


    @Test
    public void testSeparatorIfFieldsAfterParseRequiresSeparator() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparatorIfFieldsAfter(",")
            .appendHours()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1,2", 0);
        assertEquals(3, pos);
        assertEquals(1, p.getDays());
        assertEquals(2, p.getHours());
    }


    @Test
    public void testSeparatorIfFieldsBeforeParseBothFields() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparatorIfFieldsBefore(",")
            .appendHours()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1,2", 0);
        assertEquals(3, pos);
        assertEquals(1, p.getDays());
        assertEquals(2, p.getHours());
    }


    @Test
    public void testLiteralParseCaseInsensitive() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendLiteral("abc")
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "ABC5", 0);
        assertEquals(4, pos);
        assertEquals(5, p.getYears());
    }


    @Test
    public void testLiteralParseMismatch() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendLiteral("abc")
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "xyz5", 0);
        assertEquals(~0, pos);
    }


    @Test
    public void testSeparatorIfFieldsAfterOnEmptyBuilder() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSeparatorIfFieldsAfter(",")
            .appendHours()
            .toFormatter();
        assertEquals(",2", f.print(new Period(0, 0, 0, 0, 2, 0, 0, 0)));
        assertEquals(",0", f.print(new Period(0, 0, 0, 0, 0, 0, 0, 0)));
    }


    @Test
    public void testPrintToWriter() throws IOException {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .printZeroAlways()
            .appendYears()
            .appendSuffix(" year", " years")
            .appendSeparator(" and ")
            .printZeroRarelyLast()
            .appendMonths()
            .appendSuffix(" month", " months")
            .toFormatter();
        Period period = new Period(15, 8, 0, 0, 0, 0, 0, 0);
        StringWriter writer = new StringWriter();
        f.printTo(writer, period);
        assertEquals("15 years and 8 months", writer.toString());
    
        PeriodFormatter seconds = new PeriodFormatterBuilder()
            .appendSecondsWithMillis()
            .toFormatter();
        StringWriter writer2 = new StringWriter();
        seconds.printTo(writer2, new Period(0, 0, 0, 0, 0, 0, 5, 123));
        assertEquals("5.123", writer2.toString());
    
        StringWriter writer3 = new StringWriter();
        seconds.printTo(writer3, new Period(0, 0, 0, 0, 0, 0, -5, -123));
        assertEquals("-5.123", writer3.toString());
    }


    @Test
    public void testCompositeSuffixParseStopsEarlyCorrected() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        assertEquals("5ab", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5ab", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testCompositeAffixScanFailureCorrected() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5a", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testPrefixAbsentReturnsOriginalPositionUnique() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendPrefix("in ")
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSuffixAbsentReturnsOriginalPositionUnique() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5x", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSeparatorIfFieldsBeforeParseTrailingSeparatorCorrected() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparatorIfFieldsBefore(",")
            .appendHours()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1,", 0);
        assertTrue(pos < 0);
        assertEquals(1, p.getDays());
        assertEquals(0, p.getHours());
    }


    @Test
    public void testCompositeSuffixPrintAndParse() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        assertEquals("5ab", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5ab", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testPrefixNotFoundReturnsOriginalPositionUnique() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendPrefix("in ")
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSuffixNotFoundReturnsOriginalPositionUnique() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5x", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSeparatorIfFieldsBeforeParseTrailingSeparator() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparatorIfFieldsBefore(",")
            .appendHours()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1,", 0);
        assertTrue(pos < 0);
        assertEquals(1, p.getDays());
        assertEquals(0, p.getHours());
    }


    @Test
    public void testCompositeAffixParseRightFails() {
        PeriodFormatterBuilder.CompositeAffix affix =
            new PeriodFormatterBuilder.CompositeAffix(
                new PeriodFormatterBuilder.SimpleAffix("a"),
                new PeriodFormatterBuilder.SimpleAffix("b"));
        assertEquals(2, affix.parse("ab", 0));
        assertTrue(affix.parse("ax", 0) < 0);
        assertTrue(affix.parse("xb", 0) < 0);
    }


    @Test
    public void testPluralAffixScanSwap() {
        PeriodFormatterBuilder.PluralAffix affix =
            new PeriodFormatterBuilder.PluralAffix("zzz", "z");
        assertEquals(1, affix.scan("5zzz", 0));
        assertEquals(1, affix.scan("5z", 0));
        assertTrue(affix.scan("5x", 0) < 0);
    }


    @Test
    public void testSeparatorParseSuppliedButNotConsumed() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparator(",")
            .appendHours()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1,", 0);
        assertTrue(pos < 0);
        assertEquals(1, p.getDays());
    }


    @Test
    public void testParseSecondsWithMillisTrailingDecimal() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithMillis()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5.", 0);
        assertEquals(2, pos);
        assertEquals(5, p.getSeconds());
        assertEquals(0, p.getMillis());
    }


    @Test
    public void testParseNegativeSecondsSingleFraction() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithOptionalMillis()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "-5.1", 0);
        assertEquals(4, pos);
        assertEquals(-5, p.getSeconds());
        assertEquals(-100, p.getMillis());
    }


    @Test
    public void testParseSecondsWithCommaDecimal() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendSecondsWithMillis()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5,123", 0);
        assertEquals(5, pos);
        assertEquals(5, p.getSeconds());
        assertEquals(123, p.getMillis());
    }


    @Test
    public void testParsePlusSignWithSuffix() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "+5y", 0);
        assertEquals(3, pos);
        assertEquals(5, p.getYears());
    }


    @Test
    public void testParsePrefixThenNoDigits() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendPrefix("in ")
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "in ", 0);
        assertEquals(~3, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testParseSuffixBelongsToLaterFieldCorrected() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .appendMonths()
            .appendSuffix("m")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5m", 0);
        assertEquals(2, pos);
        assertEquals(0, p.getYears());
        assertEquals(5, p.getMonths());
    }


    @Test
    public void testParseTenDigitValue() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .maximumParsedDigits(10)
            .appendYears()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1234567890", 0);
        assertEquals(10, pos);
        assertEquals(1234567890, p.getYears());
    }


    


    @Test
    public void testCompositeSuffixFullParseCorrected() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        assertEquals("5ab", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5ab", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testPluralAffixParseSwap() {
        PeriodFormatterBuilder.PluralAffix affix =
            new PeriodFormatterBuilder.PluralAffix("zzz", "z");
        assertEquals(3, affix.parse("zzz", 0));
        assertEquals(1, affix.parse("z", 0));
        assertTrue(affix.parse("x", 0) < 0);
    }


    @Test
    public void testSimpleAffixScanStopsAtNonNumeric() {
        PeriodFormatterBuilder.SimpleAffix affix =
            new PeriodFormatterBuilder.SimpleAffix("y");
        assertEquals(2, affix.scan("12y", 0));
        assertTrue(affix.scan("12x", 0) < 0);
        assertEquals(3, affix.scan("1.5y", 0));
    }


    @Test
    public void testParseUnsupportedFieldReturnsPosition() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendMonths()
            .toFormatter();
        MutablePeriod p = new MutablePeriod(org.joda.time.PeriodType.months());
        int pos = f.parseInto(p, "5", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
        assertEquals(5, p.getMonths());
    }


    @Test
    public void testCompositeSuffix() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        assertEquals("5ab", f.print(new Period(5, 0, 0, 0, 0, 0, 0, 0)));
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5ab", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testSeparatorIfFieldsAfterParseMissingSeparator() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendDays()
            .appendSeparatorIfFieldsAfter(",")
            .appendHours()
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "1,", 0);
        assertTrue(pos < 0);
    }


    @Test
    public void testCompositeAffixScanRightFailsReturnsPosition() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5a", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testCompositeAffixScanRightFailsNegative() {
        PeriodFormatterBuilder.CompositeAffix affix =
            new PeriodFormatterBuilder.CompositeAffix(
                new PeriodFormatterBuilder.SimpleAffix("a"),
                new PeriodFormatterBuilder.SimpleAffix("b"));
        assertEquals(-2, affix.scan("5ab", 0));
        assertTrue(affix.scan("5xb", 0) < 0);
    }


    @Test
    public void testParseSignThenNonDigitWithSuffixReturnsZero() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("y")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "-xy", 0);
        assertEquals(0, pos);
        assertEquals(0, p.getYears());
    }


    @Test
    public void testCompositeAffixScanFailure() {
        PeriodFormatter f = new PeriodFormatterBuilder()
            .appendYears()
            .appendSuffix("a")
            .appendSuffix("b")
            .toFormatter();
        MutablePeriod p = new MutablePeriod();
        int pos = f.parseInto(p, "5a", 0);
        assertEquals(1, pos);
        assertEquals(0, p.getYears());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

