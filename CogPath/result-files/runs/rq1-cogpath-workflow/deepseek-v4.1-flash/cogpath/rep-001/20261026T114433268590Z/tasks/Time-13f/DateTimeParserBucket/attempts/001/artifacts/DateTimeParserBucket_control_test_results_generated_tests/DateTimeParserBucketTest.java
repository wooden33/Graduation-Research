package org.joda.time.format;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.joda.time.Chronology;
import org.joda.time.DateTimeZone;
import org.joda.time.chrono.ISOChronology;
import java.util.Locale;
import org.joda.time.DateTimeZone;
import java.util.Locale;
import org.joda.time.DateTime;
import org.joda.time.DateTimeFieldType;
import org.joda.time.DateTimeZone;
import org.joda.time.chrono.ISOChronology;
import java.util.Locale;
import org.joda.time.Chronology;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.chrono.ISOChronology;
import java.util.Locale;
import org.joda.time.DateTimeFieldType;
import org.joda.time.IllegalFieldValueException;
import org.joda.time.chrono.ISOChronology;
import java.util.Locale;

public class DateTimeParserBucketTest {


    @Test
    public void testConstructorDeprecatedThreeArg() {
        Chronology chrono = ISOChronology.getInstance(DateTimeZone.forID("Europe/Paris"));
        Locale locale = Locale.FRANCE;
        DateTimeParserBucket bucket = new DateTimeParserBucket(12345L, chrono, locale);
        assertEquals(DateTimeZone.UTC, bucket.getChronology().getZone());
        assertEquals(DateTimeZone.forID("Europe/Paris"), bucket.getZone());
        assertEquals(locale, bucket.getLocale());
        assertNull(bucket.getPivotYear());
        assertEquals(0, bucket.getOffset());
        assertNull(bucket.getOffsetInteger());
    }


    @Test
    public void testConstructorDeprecatedFourArg() {
        Chronology chrono = ISOChronology.getInstanceUTC();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, chrono, null, Integer.valueOf(1950));
        assertEquals(Integer.valueOf(1950), bucket.getPivotYear());
        assertEquals(Locale.getDefault(), bucket.getLocale());
        assertEquals(DateTimeZone.UTC, bucket.getZone());
    }


    @Test
    public void testConstructorNullChronoAndLocale() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, null, null, null, 1999);
        assertNotNull(bucket.getChronology());
        assertEquals(DateTimeZone.UTC, bucket.getChronology().getZone());
        assertEquals(Locale.getDefault(), bucket.getLocale());
        assertNull(bucket.getPivotYear());
    }


    @Test
    public void testSettersAndGetters() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        assertEquals(0, bucket.getOffset());
        assertNull(bucket.getOffsetInteger());
    
        DateTimeZone zone = DateTimeZone.forID("America/New_York");
        bucket.setZone(zone);
        assertEquals(zone, bucket.getZone());
    
        bucket.setOffset(3600000);
        assertEquals(3600000, bucket.getOffset());
        assertEquals(Integer.valueOf(3600000), bucket.getOffsetInteger());
    
        bucket.setOffset(Integer.valueOf(-1800000));
        assertEquals(-1800000, bucket.getOffset());
        assertEquals(Integer.valueOf(-1800000), bucket.getOffsetInteger());
    
        bucket.setPivotYear(Integer.valueOf(1970));
        assertEquals(Integer.valueOf(1970), bucket.getPivotYear());
        bucket.setPivotYear(null);
        assertNull(bucket.getPivotYear());
    }


    @Test
    public void testComputeMillisWithYear() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.year(), 2010);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2010, 1, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisWithMonthOnlyUsesDefaultYear() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 6);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2000, 6, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisWithDayOnlyUsesDefaultYear() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.dayOfMonth(), 15);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2000, 1, 15, 0, 0, 0, 0, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisWithTextField() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.year(), 2010);
        bucket.saveField(DateTimeFieldType.monthOfYear(), "March", Locale.US);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2010, 3, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisWithDateTimeField() {
        Chronology chrono = ISOChronology.getInstanceUTC();
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, chrono, Locale.US, null, 2000);
        bucket.saveField(chrono.year(), 2015);
        bucket.saveField(chrono.monthOfYear(), 7);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2015, 7, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testSaveFieldExpandsArray() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.year(), 2010);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 5);
        bucket.saveField(DateTimeFieldType.dayOfMonth(), 10);
        bucket.saveField(DateTimeFieldType.hourOfDay(), 11);
        bucket.saveField(DateTimeFieldType.minuteOfHour(), 12);
        bucket.saveField(DateTimeFieldType.secondOfMinute(), 13);
        bucket.saveField(DateTimeFieldType.millisOfSecond(), 14);
        bucket.saveField(DateTimeFieldType.dayOfWeek(), 1);
        bucket.saveField(DateTimeFieldType.dayOfYear(), 130);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2010, 5, 10, 11, 12, 13, 14, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisWithManyFieldsUsesArraysSort() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.year(), 2010);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 5);
        bucket.saveField(DateTimeFieldType.dayOfMonth(), 10);
        bucket.saveField(DateTimeFieldType.hourOfDay(), 11);
        bucket.saveField(DateTimeFieldType.minuteOfHour(), 12);
        bucket.saveField(DateTimeFieldType.secondOfMinute(), 13);
        bucket.saveField(DateTimeFieldType.millisOfSecond(), 14);
        bucket.saveField(DateTimeFieldType.dayOfWeek(), 1);
        bucket.saveField(DateTimeFieldType.dayOfYear(), 130);
        bucket.saveField(DateTimeFieldType.weekOfWeekyear(), 19);
        bucket.saveField(DateTimeFieldType.weekyear(), 2010);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2010, 5, 10, 11, 12, 13, 14, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisResetFields() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.year(), 2010);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 5);
        long millis = bucket.computeMillis(true);
        assertEquals(new DateTime(2010, 5, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisIllegalFieldValueWithText() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 13);
        try {
            bucket.computeMillis(false, "myText");
            fail("Expected IllegalFieldValueException");
        } catch (IllegalFieldValueException e) {
            assertTrue(e.getMessage().contains("myText"));
        }
    }


    @Test
    public void testComputeMillisIllegalFieldValueWithoutText() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 13);
        try {
            bucket.computeMillis();
            fail("Expected IllegalFieldValueException");
        } catch (IllegalFieldValueException e) {
            assertNotNull(e.getMessage());
        }
    }


    @Test
    public void testComputeMillisWithOffset() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.year(), 2010);
        bucket.setOffset(Integer.valueOf(3600000));
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2010, 1, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis() - 3600000L, millis);
    }


    @Test
    public void testComputeMillisWithZone() {
        DateTimeZone zone = DateTimeZone.forID("Europe/Paris");
        DateTimeParserBucket bucket = new DateTimeParserBucket(0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.setZone(zone);
        bucket.saveField(DateTimeFieldType.year(), 2010);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 6);
        bucket.saveField(DateTimeFieldType.dayOfMonth(), 15);
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2010, 6, 15, 0, 0, 0, 0, zone).getMillis(), millis);
    }


    


    @Test
    public void testComputeMillisZoneOffsetTransitionWithText() {
        DateTimeZone zone = DateTimeZone.forID("Europe/Paris");
        // 2010-03-28 02:30 local is inside the spring-forward gap in Europe/Paris
        long gapLocalMillis = new DateTime(2010, 3, 28, 2, 30, 0, 0, DateTimeZone.UTC).getMillis();
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                gapLocalMillis, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.setZone(zone);
        try {
            bucket.computeMillis(false, "myText");
            fail("Expected IllegalArgumentException for DST gap");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot parse \"myText\""));
            assertTrue(e.getMessage().contains("time zone offset transition"));
        }
    }


    @Test
    public void testComputeMillisIllegalFieldValueNoText() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 13);
        try {
            bucket.computeMillis();
            fail("Expected IllegalFieldValueException");
        } catch (IllegalFieldValueException e) {
            assertNotNull(e.getMessage());
            assertFalse(e.getMessage().startsWith("Cannot parse"));
        }
    }


    @Test
    public void testRestoreStateValid() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        Object state = bucket.saveState();
        assertTrue(bucket.restoreState(state));
    }


    @Test
    public void testRestoreStateInvalid() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        assertFalse(bucket.restoreState("not a state"));
        assertFalse(bucket.restoreState(null));
    }


    @Test
    public void testSaveStateFirstCall() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        Object state1 = bucket.saveState();
        assertNotNull(state1);
        Object state2 = bucket.saveState();
        assertSame(state1, state2);
    }


    @Test
    public void testCompareReverseBothSupported() {
        Chronology chrono = ISOChronology.getInstanceUTC();
        org.joda.time.DurationField months = org.joda.time.DurationFieldType.months().getField(chrono);
        org.joda.time.DurationField days = org.joda.time.DurationFieldType.days().getField(chrono);
        assertTrue(DateTimeParserBucket.compareReverse(months, days) < 0);
        assertTrue(DateTimeParserBucket.compareReverse(days, months) > 0);
        assertEquals(0, DateTimeParserBucket.compareReverse(months, months));
    }


    @Test
    public void testComputeMillisNoFieldsZoneGapWithText() {
        DateTimeZone zone = DateTimeZone.forID("Europe/Paris");
        // 2010-03-28 02:30 local is inside the spring-forward gap in Europe/Paris
        long gapLocalMillis = new DateTime(2010, 3, 28, 2, 30, 0, 0, DateTimeZone.UTC).getMillis();
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                gapLocalMillis, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.setZone(zone);
        try {
            bucket.computeMillis(false, "myText");
            fail("Expected IllegalArgumentException for DST gap");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot parse \"myText\""));
            assertTrue(e.getMessage().contains("time zone offset transition"));
        }
    }


    @Test
    public void testComputeMillisNoFieldsWithOffset() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                1000L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.setOffset(Integer.valueOf(3600000));
        long millis = bucket.computeMillis();
        assertEquals(1000L - 3600000L, millis);
    }


    @Test
    public void testCompareReverseFirstSupportedSecondNull() {
        Chronology chrono = ISOChronology.getInstanceUTC();
        org.joda.time.DurationField months = org.joda.time.DurationFieldType.months().getField(chrono);
        assertEquals(1, DateTimeParserBucket.compareReverse(months, null));
    }


    @Test
    public void testRestoreStateSameBucketReturnsTrue() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        Object state = bucket.saveState();
        assertTrue(bucket.restoreState(state));
    }


    @Test
    public void testRestoreStateDifferentBucketReturnsFalse() {
        DateTimeParserBucket bucketA = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        DateTimeParserBucket bucketB = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        Object stateFromA = bucketA.saveState();
        assertFalse(bucketB.restoreState(stateFromA));
    }


    @Test
    public void testComputeMillisZoneGapNoText() {
        DateTimeZone zone = DateTimeZone.forID("Europe/Paris");
        // 2010-03-28 02:30 local is inside the spring-forward gap in Europe/Paris
        long gapLocalMillis = new DateTime(2010, 3, 28, 2, 30, 0, 0, DateTimeZone.UTC).getMillis();
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                gapLocalMillis, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.setZone(zone);
        try {
            bucket.computeMillis();
            fail("Expected IllegalArgumentException for DST gap");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("time zone offset transition"));
            assertFalse(e.getMessage().contains("Cannot parse"));
        }
    }


    @Test
    public void testComputeMillisIllegalFieldValueNoTextNoPrefix() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 13);
        try {
            bucket.computeMillis(false, null);
            fail("Expected IllegalFieldValueException");
        } catch (IllegalFieldValueException e) {
            assertNotNull(e.getMessage());
            assertFalse(e.getMessage().contains("Cannot parse"));
        }
    }


    @Test
    public void testCompareReverseBothSupportedNegated() {
        Chronology chrono = ISOChronology.getInstanceUTC();
        org.joda.time.DurationField months = org.joda.time.DurationFieldType.months().getField(chrono);
        org.joda.time.DurationField days = org.joda.time.DurationFieldType.days().getField(chrono);
        assertEquals(-months.compareTo(days), DateTimeParserBucket.compareReverse(months, days));
        assertEquals(-days.compareTo(months), DateTimeParserBucket.compareReverse(days, months));
    }


    @Test
    public void testCompareReverseBothNull() {
        assertEquals(0, DateTimeParserBucket.compareReverse(null, null));
    }


    @Test
    public void testComputeMillisSharedFieldsWithMonthFirstRecursesDefaultYear() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                0L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.saveField(DateTimeFieldType.monthOfYear(), 6);
        Object state = bucket.saveState();
        // Increase count so restoring to the lower count sets iSavedFieldsShared = true
        bucket.saveField(DateTimeFieldType.year(), 2010);
        assertTrue(bucket.restoreState(state));
        long millis = bucket.computeMillis();
        assertEquals(new DateTime(2000, 6, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis(), millis);
    }


    @Test
    public void testComputeMillisNoFieldsNoOffsetNoZoneReturnsInitialMillis() {
        DateTimeParserBucket bucket = new DateTimeParserBucket(
                123456789L, ISOChronology.getInstanceUTC(), Locale.US, null, 2000);
        bucket.setZone(null);
        long millis = bucket.computeMillis();
        assertEquals(123456789L, millis);
    }


    @Test
    public void testCompareReverseBothSupportedReturnsNegatedComparison() {
        Chronology chrono = ISOChronology.getInstanceUTC();
        org.joda.time.DurationField months = org.joda.time.DurationFieldType.months().getField(chrono);
        org.joda.time.DurationField days = org.joda.time.DurationFieldType.days().getField(chrono);
        assertEquals(-months.compareTo(days), DateTimeParserBucket.compareReverse(months, days));
    }


    @Test
    public void testCompareReverseFirstNullSecondSupportedReturnsMinusOne() {
        Chronology chrono = ISOChronology.getInstanceUTC();
        org.joda.time.DurationField months = org.joda.time.DurationFieldType.months().getField(chrono);
        assertEquals(-1, DateTimeParserBucket.compareReverse(null, months));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

