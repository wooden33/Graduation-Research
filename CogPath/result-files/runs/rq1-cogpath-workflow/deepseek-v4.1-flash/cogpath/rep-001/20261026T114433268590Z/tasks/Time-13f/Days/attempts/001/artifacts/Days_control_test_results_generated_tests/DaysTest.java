package org.joda.time;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.joda.time.chrono.GJChronology;

public class DaysTest {


    @Test
    public void testDaysFactory() {
        assertSame(Days.ZERO, Days.days(0));
        assertSame(Days.ONE, Days.days(1));
        assertSame(Days.TWO, Days.days(2));
        assertSame(Days.THREE, Days.days(3));
        assertSame(Days.FOUR, Days.days(4));
        assertSame(Days.FIVE, Days.days(5));
        assertSame(Days.SIX, Days.days(6));
        assertSame(Days.SEVEN, Days.days(7));
        assertSame(Days.MAX_VALUE, Days.days(Integer.MAX_VALUE));
        assertSame(Days.MIN_VALUE, Days.days(Integer.MIN_VALUE));
        assertEquals(8, Days.days(8).getDays());
        assertEquals(-1, Days.days(-1).getDays());
    }


    @Test
    public void testDaysBetweenInstants() {
        DateTime start = new DateTime(2010, 6, 30, 12, 0, 0, 0);
        DateTime end = new DateTime(2010, 7, 3, 12, 0, 0, 0);
        assertEquals(3, Days.daysBetween(start, end).getDays());
        assertEquals(-3, Days.daysBetween(end, start).getDays());
        assertEquals(0, Days.daysBetween(start, start).getDays());
    }


    @Test
    public void testDaysBetweenPartials() {
        LocalDate start = new LocalDate(2010, 6, 30);
        LocalDate end = new LocalDate(2010, 7, 3);
        assertEquals(3, Days.daysBetween(start, end).getDays());
        assertEquals(-3, Days.daysBetween(end, start).getDays());
    
        LocalTime startTime = new LocalTime(10, 0, 0, 0);
        LocalTime endTime = new LocalTime(22, 0, 0, 0);
        assertEquals(0, Days.daysBetween(startTime, endTime).getDays());
    }


    @Test
    public void testDaysIn() {
        assertSame(Days.ZERO, Days.daysIn(null));
        DateTime start = new DateTime(2010, 6, 30, 12, 0, 0, 0);
        DateTime end = new DateTime(2010, 7, 3, 12, 0, 0, 0);
        Interval interval = new Interval(start, end);
        assertEquals(3, Days.daysIn(interval).getDays());
    }


    @Test
    public void testStandardDaysIn() {
        assertSame(Days.ZERO, Days.standardDaysIn(null));
        assertEquals(3, Days.standardDaysIn(Period.days(3)).getDays());
        assertEquals(1, Days.standardDaysIn(Period.hours(24)).getDays());
        assertEquals(0, Days.standardDaysIn(Period.hours(23)).getDays());
    }


    @Test
    public void testParseDays() {
        assertSame(Days.ZERO, Days.parseDays(null));
        assertEquals(4, Days.parseDays("P4D").getDays());
        assertEquals(-4, Days.parseDays("P-4D").getDays());
        try {
            Days.parseDays("P1Y");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            // expected
        }
    }


    @Test
    public void testGetFieldTypeAndPeriodType() {
        assertEquals(DurationFieldType.days(), Days.ONE.getFieldType());
        assertEquals(PeriodType.days(), Days.ONE.getPeriodType());
    }


    @Test
    public void testStandardConversions() {
        assertEquals(2, Days.days(14).toStandardWeeks().getWeeks());
        assertEquals(1, Days.days(10).toStandardWeeks().getWeeks());
    
        assertEquals(48, Days.days(2).toStandardHours().getHours());
        assertEquals(2880, Days.days(2).toStandardMinutes().getMinutes());
        assertEquals(172800, Days.days(2).toStandardSeconds().getSeconds());
        assertEquals(172800000L, Days.days(2).toStandardDuration().getMillis());
    }


    @Test
    public void testStandardConversionsOverflow() {
        try {
            Days.MAX_VALUE.toStandardHours();
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
        try {
            Days.MAX_VALUE.toStandardMinutes();
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
        try {
            Days.MAX_VALUE.toStandardSeconds();
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testPlusInt() {
        Days d = Days.days(5);
        assertSame(d, d.plus(0));
        assertEquals(8, d.plus(3).getDays());
        assertEquals(2, d.plus(-3).getDays());
        try {
            Days.MAX_VALUE.plus(1);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testPlusDays() {
        Days d = Days.days(5);
        assertSame(d, d.plus((Days) null));
        assertEquals(8, d.plus(Days.days(3)).getDays());
        try {
            Days.MAX_VALUE.plus(Days.ONE);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testMinusInt() {
        Days d = Days.days(5);
        assertEquals(2, d.minus(3).getDays());
        assertEquals(8, d.minus(-3).getDays());
        try {
            Days.MIN_VALUE.minus(1);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testMinusDays() {
        Days d = Days.days(5);
        assertSame(d, d.minus((Days) null));
        assertEquals(2, d.minus(Days.days(3)).getDays());
    }


    @Test
    public void testMultipliedBy() {
        Days d = Days.days(5);
        assertEquals(15, d.multipliedBy(3).getDays());
        assertEquals(-15, d.multipliedBy(-3).getDays());
        assertEquals(0, d.multipliedBy(0).getDays());
        try {
            Days.MAX_VALUE.multipliedBy(2);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testDividedBy() {
        Days d = Days.days(5);
        assertSame(d, d.dividedBy(1));
        assertEquals(2, d.dividedBy(2).getDays());
        assertEquals(-2, d.dividedBy(-2).getDays());
        try {
            d.dividedBy(0);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testNegated() {
        assertEquals(-5, Days.days(5).negated().getDays());
        assertEquals(5, Days.days(-5).negated().getDays());
        try {
            Days.MIN_VALUE.negated();
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testIsGreaterThan() {
        assertTrue(Days.days(1).isGreaterThan(null));
        assertFalse(Days.days(0).isGreaterThan(null));
        assertFalse(Days.days(-1).isGreaterThan(null));
        assertTrue(Days.days(5).isGreaterThan(Days.days(3)));
        assertFalse(Days.days(3).isGreaterThan(Days.days(3)));
        assertFalse(Days.days(2).isGreaterThan(Days.days(3)));
    }


    @Test
    public void testIsLessThan() {
        assertTrue(Days.days(-1).isLessThan(null));
        assertFalse(Days.days(0).isLessThan(null));
        assertFalse(Days.days(1).isLessThan(null));
        assertTrue(Days.days(2).isLessThan(Days.days(3)));
        assertFalse(Days.days(3).isLessThan(Days.days(3)));
        assertFalse(Days.days(5).isLessThan(Days.days(3)));
    }


    @Test
    public void testToString() {
        assertEquals("P4D", Days.days(4).toString());
        assertEquals("P-4D", Days.days(-4).toString());
        assertEquals("P0D", Days.ZERO.toString());
    }


    @Test
    public void testGetDays() {
        assertEquals(5, Days.days(5).getDays());
        assertEquals(-5, Days.days(-5).getDays());
        assertEquals(0, Days.ZERO.getDays());
    }


    @Test
    public void testDaysBetweenPartialsMixedTypesFallsThrough() {
        LocalDate startDate = new LocalDate(2010, 6, 30);
        LocalTime endTime = new LocalTime(22, 0, 0, 0);
        // start is LocalDate but end is not -> condition is false -> fall-through path
        try {
            Days.daysBetween(startDate, endTime);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            // expected - partials must have the same set of fields
        }
    
        // Reverse: start is not LocalDate, end is LocalDate -> also false branch
        try {
            Days.daysBetween(endTime, startDate);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            // expected - partials must have the same set of fields
        }
    }


    @Test
    public void testMinusDaysOverflow() {
        try {
            Days.MIN_VALUE.minus(Days.ONE);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testToStandardDurationLargeValue() {
        Duration d = Days.MAX_VALUE.toStandardDuration();
        assertEquals((long) Integer.MAX_VALUE * DateTimeConstants.MILLIS_PER_DAY, d.getMillis());
        assertTrue(d.getMillis() > 0L);
    }


    @Test
    public void testSerializationReadResolveNonCached() throws Exception {
        Days original = Days.days(8);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        Days deserialized = (Days) ois.readObject();
        ois.close();
        assertEquals(original, deserialized);
        assertEquals(8, deserialized.getDays());
    }


    @Test
    public void testSerializationReadResolveCached() throws Exception {
        Days original = Days.days(5);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        Days deserialized = (Days) ois.readObject();
        ois.close();
        assertSame(Days.FIVE, deserialized);
    }


    @Test
    public void testSerializationReadResolveMaxValue() throws Exception {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(Days.MAX_VALUE);
        oos.close();
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        Days deserialized = (Days) ois.readObject();
        ois.close();
        assertSame(Days.MAX_VALUE, deserialized);
    }


    @Test
    public void testSerializationReadResolveMinValue() throws Exception {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(Days.MIN_VALUE);
        oos.close();
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        Days deserialized = (Days) ois.readObject();
        ois.close();
        assertSame(Days.MIN_VALUE, deserialized);
    }


    @Test
    public void testDaysBetweenPartialsNonIsoChronology() {
        Chronology gj = GJChronology.getInstanceUTC();
        LocalDate start = new LocalDate(2010, 6, 30, gj);
        LocalDate end = new LocalDate(2010, 7, 3, gj);
        assertEquals(3, Days.daysBetween(start, end).getDays());
        assertEquals(-3, Days.daysBetween(end, start).getDays());
        assertEquals(0, Days.daysBetween(start, start).getDays());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

