package org.joda.time.format;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.joda.time.DateTimeFieldType;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

public class ISODateTimeFormatTest {


    @Test(expected = IllegalArgumentException.class)
    public void testForFieldsNullThrows() {
        ISODateTimeFormat.forFields(null, true, true);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testForFieldsEmptyThrows() {
        ISODateTimeFormat.forFields(new java.util.ArrayList<DateTimeFieldType>(), true, true);
    }


    @Test
    public void testForFieldsYearMonthDayExtended() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.monthOfYear());
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("2005-03-25", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsYearMonthExtended() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.monthOfYear());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, false);
        assertEquals("2005-03", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
    }


    @Test
    public void testForFieldsYearDayOfMonthExtended() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, false);
        assertEquals("2005--25", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test(expected = IllegalArgumentException.class)
    public void testForFieldsYearDayOfMonthStrictThrows() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.dayOfMonth());
        ISODateTimeFormat.forFields(fields, true, true);
    }


    @Test
    public void testForFieldsYearOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("2005", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsMonthDayExtended() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.monthOfYear());
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("--03-25", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsMonthOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.monthOfYear());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("--03", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsDayOfMonthOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("---25", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsYearDayOfYear() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.dayOfYear());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("2005-084", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsDayOfYearOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.dayOfYear());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("-084", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsWeekyearWeekDay() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.weekyear());
        fields.add(DateTimeFieldType.weekOfWeekyear());
        fields.add(DateTimeFieldType.dayOfWeek());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("2005-W12-5", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsWeekyearWeek() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.weekyear());
        fields.add(DateTimeFieldType.weekOfWeekyear());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("2005-W12", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsWeekyearDayOfWeek() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.weekyear());
        fields.add(DateTimeFieldType.dayOfWeek());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, false);
        assertEquals("2005-W-5", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test(expected = IllegalArgumentException.class)
    public void testForFieldsWeekyearDayOfWeekStrictThrows() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.weekyear());
        fields.add(DateTimeFieldType.dayOfWeek());
        ISODateTimeFormat.forFields(fields, true, true);
    }


    @Test
    public void testForFieldsWeekyearOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.weekyear());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("2005", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsWeekDayOfWeek() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.weekOfWeekyear());
        fields.add(DateTimeFieldType.dayOfWeek());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("-W12-5", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsWeekOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.weekOfWeekyear());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("-W12", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsDayOfWeekOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.dayOfWeek());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("-W-5", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsDateTimeFull() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.monthOfYear());
        fields.add(DateTimeFieldType.dayOfMonth());
        fields.add(DateTimeFieldType.hourOfDay());
        fields.add(DateTimeFieldType.minuteOfHour());
        fields.add(DateTimeFieldType.secondOfMinute());
        fields.add(DateTimeFieldType.millisOfSecond());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("2005-03-25T10:20:30.040", f.print(new org.joda.time.DateTime(2005, 3, 25, 10, 20, 30, 40, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsTimeFull() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.hourOfDay());
        fields.add(DateTimeFieldType.minuteOfHour());
        fields.add(DateTimeFieldType.secondOfMinute());
        fields.add(DateTimeFieldType.millisOfSecond());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("10:20:30.040", f.print(new org.joda.time.DateTime(2005, 3, 25, 10, 20, 30, 40, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsHourMinute() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.hourOfDay());
        fields.add(DateTimeFieldType.minuteOfHour());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("10:20", f.print(new org.joda.time.DateTime(2005, 3, 25, 10, 20, 30, 40, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsHourOnly() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.hourOfDay());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("10", f.print(new org.joda.time.DateTime(2005, 3, 25, 10, 20, 30, 40, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsMinuteSecondMillis() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.minuteOfHour());
        fields.add(DateTimeFieldType.secondOfMinute());
        fields.add(DateTimeFieldType.millisOfSecond());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertEquals("-20:30.040", f.print(new org.joda.time.DateTime(2005, 3, 25, 10, 20, 30, 40, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsYearWithTimeNonStrict() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.hourOfDay());
        fields.add(DateTimeFieldType.minuteOfHour());
        fields.add(DateTimeFieldType.secondOfMinute());
        fields.add(DateTimeFieldType.millisOfSecond());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, false);
        assertNotNull(f);
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsYearWithMillisOnlyNonStrict() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.millisOfSecond());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, false);
        assertNotNull(f);
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testDateParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateParser();
        assertSame(first, second);
    }


    @Test
    public void testLocalDateParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.localDateParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.localDateParser();
        assertSame(first, second);
    }


    @Test
    public void testDateElementParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateElementParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateElementParser();
        assertSame(first, second);
    }


    @Test
    public void testTimeParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.timeParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.timeParser();
        assertSame(first, second);
    }


    @Test
    public void testLocalTimeParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.localTimeParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.localTimeParser();
        assertSame(first, second);
    }


    @Test
    public void testTimeElementParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.timeElementParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.timeElementParser();
        assertSame(first, second);
    }


    @Test
    public void testDateTimeParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateTimeParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateTimeParser();
        assertSame(first, second);
    }


    @Test
    public void testDateOptionalTimeParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateOptionalTimeParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateOptionalTimeParser();
        assertSame(first, second);
    }


    @Test
    public void testLocalDateOptionalTimeParserLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.localDateOptionalTimeParser();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.localDateOptionalTimeParser();
        assertSame(first, second);
    }


    @Test
    public void testTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.time();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.time();
        assertSame(first, second);
    }


    @Test
    public void testTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.timeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.timeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testTTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.tTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.tTime();
        assertSame(first, second);
    }


    @Test
    public void testTTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.tTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.tTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testDateTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateTime();
        assertSame(first, second);
    }


    @Test
    public void testDateTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testOrdinalDateLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.ordinalDate();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.ordinalDate();
        assertSame(first, second);
    }


    @Test
    public void testOrdinalDateTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.ordinalDateTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.ordinalDateTime();
        assertSame(first, second);
    }


    


    @Test(expected = IllegalArgumentException.class)
    public void testForFieldsUnrecognizedFieldThrows() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.era());
        ISODateTimeFormat.forFields(fields, true, true);
    }


    @Test
    public void testOrdinalDateTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.ordinalDateTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.ordinalDateTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testWeekDateTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.weekDateTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.weekDateTime();
        assertSame(first, second);
    }


    @Test
    public void testWeekDateTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.weekDateTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.weekDateTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testBasicDateLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicDate();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicDate();
        assertSame(first, second);
    }


    @Test
    public void testBasicTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicTime();
        assertSame(first, second);
    }


    @Test
    public void testBasicTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testBasicTTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicTTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicTTime();
        assertSame(first, second);
    }


    @Test
    public void testBasicTTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicTTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicTTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testBasicDateTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicDateTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicDateTime();
        assertSame(first, second);
    }


    @Test
    public void testBasicDateTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicDateTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicDateTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testBasicOrdinalDateLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicOrdinalDate();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicOrdinalDate();
        assertSame(first, second);
    }


    @Test
    public void testBasicOrdinalDateTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicOrdinalDateTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicOrdinalDateTime();
        assertSame(first, second);
    }


    @Test
    public void testBasicOrdinalDateTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicOrdinalDateTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicOrdinalDateTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testBasicWeekDateLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicWeekDate();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicWeekDate();
        assertSame(first, second);
    }


    @Test
    public void testBasicWeekDateTimeLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicWeekDateTime();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicWeekDateTime();
        assertSame(first, second);
    }


    @Test
    public void testBasicWeekDateTimeNoMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.basicWeekDateTimeNoMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.basicWeekDateTimeNoMillis();
        assertSame(first, second);
    }


    @Test
    public void testYearMonthLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.yearMonth();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.yearMonth();
        assertSame(first, second);
    }


    @Test
    public void testWeekyearWeekLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.weekyearWeek();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.weekyearWeek();
        assertSame(first, second);
    }


    @Test
    public void testWeekyearWeekDayLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.weekyearWeekDay();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.weekyearWeekDay();
        assertSame(first, second);
    }


    @Test
    public void testHourMinuteLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.hourMinute();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.hourMinute();
        assertSame(first, second);
    }


    @Test
    public void testHourMinuteSecondLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.hourMinuteSecond();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.hourMinuteSecond();
        assertSame(first, second);
    }


    @Test
    public void testHourMinuteSecondMillisLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.hourMinuteSecondMillis();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.hourMinuteSecondMillis();
        assertSame(first, second);
    }


    @Test
    public void testHourMinuteSecondFractionLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.hourMinuteSecondFraction();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.hourMinuteSecondFraction();
        assertSame(first, second);
    }


    @Test
    public void testDateHourLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateHour();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateHour();
        assertSame(first, second);
    }


    @Test
    public void testDateHourMinuteLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateHourMinute();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateHourMinute();
        assertSame(first, second);
    }


    @Test
    public void testDateHourMinuteSecondLazyInit() {
        DateTimeFormatter first = ISODateTimeFormat.dateHourMinuteSecond();
        assertNotNull(first);
        DateTimeFormatter second = ISODateTimeFormat.dateHourMinuteSecond();
        assertSame(first, second);
    }


    @Test
    public void testForFieldsMonthOfYearBranchSideEffectsCollection() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.monthOfYear());
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertNotNull(f);
        assertEquals("--03-25", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testDateHourMinuteSecondMillisFormat() {
        DateTimeFormatter f = ISODateTimeFormat.dateHourMinuteSecondMillis();
        assertNotNull(f);
        assertEquals("2005-03-25T10:20:30.040",
            f.print(new org.joda.time.DateTime(2005, 3, 25, 10, 20, 30, 40, org.joda.time.DateTimeZone.UTC)));
    }


    @Test
    public void testDateHourMinuteSecondMillisCached() {
        DateTimeFormatter first = ISODateTimeFormat.dateHourMinuteSecondMillis();
        DateTimeFormatter second = ISODateTimeFormat.dateHourMinuteSecondMillis();
        assertSame(first, second);
    }


    @Test
    public void testDateHourMinuteSecondFractionFormat() {
        DateTimeFormatter f = ISODateTimeFormat.dateHourMinuteSecondFraction();
        assertNotNull(f);
        assertEquals("2005-03-25T10:20:30.040",
            f.print(new org.joda.time.DateTime(2005, 3, 25, 10, 20, 30, 40, org.joda.time.DateTimeZone.UTC)));
    }


    @Test
    public void testDateHourMinuteSecondFractionCached() {
        DateTimeFormatter first = ISODateTimeFormat.dateHourMinuteSecondFraction();
        DateTimeFormatter second = ISODateTimeFormat.dateHourMinuteSecondFraction();
        assertSame(first, second);
    }


    @Test
    public void testYearFormat() {
        DateTimeFormatter f = ISODateTimeFormat.year();
        assertNotNull(f);
        assertEquals("2005", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
    }


    @Test
    public void testWeekyearFormat() {
        DateTimeFormatter f = ISODateTimeFormat.weekyear();
        assertNotNull(f);
        assertEquals("2005", f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
    }


    @Test
    public void testForFieldsMonthOfYearPathRetainsAndBuilds() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.monthOfYear());
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertNotNull(f);
        assertEquals("2005-03-25",
            f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsMonthBranchRetainAllSuccess() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.year());
        fields.add(DateTimeFieldType.monthOfYear());
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertNotNull(f);
        assertEquals("2005-03-25",
            f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }


    @Test
    public void testForFieldsMonthOfYearPathReturnsFormatterAndRetainsAll() {
        java.util.List<DateTimeFieldType> fields = new java.util.ArrayList<DateTimeFieldType>();
        fields.add(DateTimeFieldType.monthOfYear());
        fields.add(DateTimeFieldType.dayOfMonth());
        DateTimeFormatter f = ISODateTimeFormat.forFields(fields, true, true);
        assertNotNull(f);
        assertEquals("--03-25",
            f.print(new org.joda.time.DateTime(2005, 3, 25, 0, 0, 0, 0, org.joda.time.DateTimeZone.UTC)));
        assertTrue(fields.isEmpty());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

