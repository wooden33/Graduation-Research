package org.joda.time;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class HoursTest {


    @Test
    public void testHoursFactory() {
        assertSame(Hours.ZERO, Hours.hours(0));
        assertSame(Hours.ONE, Hours.hours(1));
        assertSame(Hours.TWO, Hours.hours(2));
        assertSame(Hours.THREE, Hours.hours(3));
        assertSame(Hours.FOUR, Hours.hours(4));
        assertSame(Hours.FIVE, Hours.hours(5));
        assertSame(Hours.SIX, Hours.hours(6));
        assertSame(Hours.SEVEN, Hours.hours(7));
        assertSame(Hours.EIGHT, Hours.hours(8));
        assertSame(Hours.MAX_VALUE, Hours.hours(Integer.MAX_VALUE));
        assertSame(Hours.MIN_VALUE, Hours.hours(Integer.MIN_VALUE));
        Hours other = Hours.hours(9);
        assertEquals(9, other.getHours());
        assertEquals(42, Hours.hours(42).getHours());
    }


    @Test
    public void testHoursBetweenInstants() {
        DateTime start = new DateTime(2004, 12, 25, 0, 0, 0, 0);
        DateTime end = new DateTime(2004, 12, 25, 5, 30, 0, 0);
        assertEquals(5, Hours.hoursBetween(start, end).getHours());
        assertEquals(-5, Hours.hoursBetween(end, start).getHours());
        assertEquals(0, Hours.hoursBetween(start, start).getHours());
    }


    @Test
    public void testHoursBetweenPartials() {
        LocalTime start = new LocalTime(1, 0, 0, 0);
        LocalTime end = new LocalTime(5, 0, 0, 0);
        assertEquals(4, Hours.hoursBetween(start, end).getHours());
        assertEquals(-4, Hours.hoursBetween(end, start).getHours());
    
        LocalDate d1 = new LocalDate(2004, 12, 25);
        LocalDate d2 = new LocalDate(2004, 12, 27);
        assertEquals(48, Hours.hoursBetween(d1, d2).getHours());
    }


    @Test
    public void testHoursIn() {
        assertSame(Hours.ZERO, Hours.hoursIn(null));
        DateTime start = new DateTime(2004, 12, 25, 0, 0, 0, 0);
        DateTime end = new DateTime(2004, 12, 25, 3, 0, 0, 0);
        Interval interval = new Interval(start, end);
        assertEquals(3, Hours.hoursIn(interval).getHours());
    }


    @Test
    public void testStandardHoursIn() {
        assertSame(Hours.ZERO, Hours.standardHoursIn(null));
        Period period = new Period(0, 0, 0, 1, 2, 0, 0, 0);
        assertEquals(26, Hours.standardHoursIn(period).getHours());
    }


    @Test
    public void testParseHours() {
        assertSame(Hours.ZERO, Hours.parseHours(null));
        assertEquals(4, Hours.parseHours("PT4H").getHours());
        assertEquals(-3, Hours.parseHours("PT-3H").getHours());
    }


    @Test
    public void testGettersAndToString() {
        Hours h = Hours.hours(4);
        assertEquals(DurationFieldType.hours(), h.getFieldType());
        assertEquals(PeriodType.hours(), h.getPeriodType());
        assertEquals(4, h.getHours());
        assertEquals("PT4H", h.toString());
        assertEquals("PT-2H", Hours.hours(-2).toString());
    }


    @Test
    public void testToStandardConversions() {
        Hours h = Hours.hours(50);
        assertEquals(0, h.toStandardWeeks().getWeeks());
        assertEquals(2, h.toStandardDays().getDays());
        assertEquals(3000, h.toStandardMinutes().getMinutes());
        assertEquals(180000, h.toStandardSeconds().getSeconds());
        assertEquals(50L * DateTimeConstants.MILLIS_PER_HOUR, h.toStandardDuration().getMillis());
    
        Hours week = Hours.hours(168);
        assertEquals(1, week.toStandardWeeks().getWeeks());
    }


    @Test(expected = ArithmeticException.class)
    public void testToStandardMinutesOverflow() {
        Hours.MAX_VALUE.toStandardMinutes();
    }
    
    @Test(expected = ArithmeticException.class)
    public void testToStandardSecondsOverflow() {
        Hours.MAX_VALUE.toStandardSeconds();
    }


    @Test
    public void testPlusInt() {
        Hours h = Hours.hours(3);
        assertSame(h, h.plus(0));
        assertEquals(5, h.plus(2).getHours());
        assertEquals(1, h.plus(-2).getHours());
    }
    
    @Test(expected = ArithmeticException.class)
    public void testPlusIntOverflow() {
        Hours.MAX_VALUE.plus(1);
    }


    @Test
    public void testPlusHours() {
        Hours h = Hours.hours(3);
        assertSame(h, h.plus((Hours) null));
        assertEquals(7, h.plus(Hours.hours(4)).getHours());
    }


    @Test
    public void testMinus() {
        Hours h = Hours.hours(5);
        assertEquals(3, h.minus(2).getHours());
        assertEquals(7, h.minus(-2).getHours());
        assertSame(h, h.minus((Hours) null));
        assertEquals(1, h.minus(Hours.hours(4)).getHours());
    }
    
    @Test(expected = ArithmeticException.class)
    public void testMinusIntOverflow() {
        Hours.MIN_VALUE.minus(1);
    }


    @Test
    public void testMultipliedBy() {
        Hours h = Hours.hours(3);
        assertEquals(6, h.multipliedBy(2).getHours());
        assertEquals(-6, h.multipliedBy(-2).getHours());
        assertEquals(0, h.multipliedBy(0).getHours());
    }
    
    @Test(expected = ArithmeticException.class)
    public void testMultipliedByOverflow() {
        Hours.MAX_VALUE.multipliedBy(2);
    }


    @Test
    public void testDividedBy() {
        Hours h = Hours.hours(6);
        assertSame(h, h.dividedBy(1));
        assertEquals(3, h.dividedBy(2).getHours());
        assertEquals(-3, h.dividedBy(-2).getHours());
    }
    
    @Test(expected = ArithmeticException.class)
    public void testDividedByZero() {
        Hours.hours(6).dividedBy(0);
    }


    @Test
    public void testNegated() {
        assertEquals(-3, Hours.hours(3).negated().getHours());
        assertEquals(3, Hours.hours(-3).negated().getHours());
    }
    
    @Test(expected = ArithmeticException.class)
    public void testNegatedOverflow() {
        Hours.MIN_VALUE.negated();
    }


    @Test
    public void testComparisons() {
        assertTrue(Hours.hours(1).isGreaterThan(null));
        assertFalse(Hours.hours(0).isGreaterThan(null));
        assertFalse(Hours.hours(-1).isGreaterThan(null));
    
        assertTrue(Hours.hours(-1).isLessThan(null));
        assertFalse(Hours.hours(0).isLessThan(null));
        assertFalse(Hours.hours(1).isLessThan(null));
    
        assertTrue(Hours.hours(5).isGreaterThan(Hours.hours(4)));
        assertFalse(Hours.hours(4).isGreaterThan(Hours.hours(5)));
        assertTrue(Hours.hours(4).isLessThan(Hours.hours(5)));
        assertFalse(Hours.hours(5).isLessThan(Hours.hours(4)));
    }


    @Test
    public void testHoursBetweenLocalTimeBranch() {
        LocalTime start = new LocalTime(1, 0, 0, 0);
        LocalTime end = new LocalTime(5, 0, 0, 0);
        Hours result = Hours.hoursBetween(start, end);
        assertEquals(4, result.getHours());
        assertSame(Hours.FOUR, result);
    }


    @Test
    public void testHoursBetweenLocalTimeNegative() {
        LocalTime start = new LocalTime(5, 0, 0, 0);
        LocalTime end = new LocalTime(1, 0, 0, 0);
        Hours result = Hours.hoursBetween(start, end);
        assertEquals(-4, result.getHours());
    }


    @Test
    public void testHoursBetweenLocalTimeTrueBranchWithMinutes() {
        LocalTime start = new LocalTime(1, 30, 0, 0);
        LocalTime end = new LocalTime(5, 0, 0, 0);
        Hours result = Hours.hoursBetween(start, end);
        assertEquals(3, result.getHours());
        assertSame(Hours.THREE, result);
    }


    @Test
    public void testHoursBetweenNonLocalTimeFalseBranch() {
        LocalDate start = new LocalDate(2004, 12, 25);
        LocalDate end = new LocalDate(2004, 12, 27);
        Hours result = Hours.hoursBetween(start, end);
        assertEquals(48, result.getHours());
    }


    @Test(expected = IllegalArgumentException.class)
    public void testHoursBetweenMixedPartialsFalseBranch() {
        LocalTime start = new LocalTime(1, 0, 0, 0);
        LocalDate end = new LocalDate(2004, 12, 27);
        Hours.hoursBetween(start, end);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testHoursBetweenMixedPartialsReverseFalseBranch() {
        LocalDate start = new LocalDate(2004, 12, 25);
        LocalTime end = new LocalTime(5, 0, 0, 0);
        Hours.hoursBetween(start, end);
    }


    @Test
    public void testHoursBetweenNonLocalTimePartialsFalseBranch() {
        LocalDate start = new LocalDate(2004, 12, 25);
        LocalDate end = new LocalDate(2004, 12, 27);
        Hours result = Hours.hoursBetween(start, end);
        assertEquals(48, result.getHours());
    }


    @Test
    public void testReadResolveReturnsCachedSingleton() throws Exception {
        Hours original = Hours.hours(3);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();
    
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object deserialized = ois.readObject();
        ois.close();
    
        assertSame(Hours.THREE, deserialized);
        assertEquals(3, ((Hours) deserialized).getHours());
    }


    @Test
    public void testReadResolveNonCachedValue() throws Exception {
        Hours original = Hours.hours(42);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();
    
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Hours deserialized = (Hours) ois.readObject();
        ois.close();
    
        assertEquals(42, deserialized.getHours());
        assertEquals(original, deserialized);
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

