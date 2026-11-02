package org.joda.time;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class MonthsTest {


    @Test
    public void testMonthsFactory() {
        assertSame(Months.ZERO, Months.months(0));
        assertSame(Months.ONE, Months.months(1));
        assertSame(Months.TWO, Months.months(2));
        assertSame(Months.THREE, Months.months(3));
        assertSame(Months.FOUR, Months.months(4));
        assertSame(Months.FIVE, Months.months(5));
        assertSame(Months.SIX, Months.months(6));
        assertSame(Months.SEVEN, Months.months(7));
        assertSame(Months.EIGHT, Months.months(8));
        assertSame(Months.NINE, Months.months(9));
        assertSame(Months.TEN, Months.months(10));
        assertSame(Months.ELEVEN, Months.months(11));
        assertSame(Months.TWELVE, Months.months(12));
        assertSame(Months.MAX_VALUE, Months.months(Integer.MAX_VALUE));
        assertSame(Months.MIN_VALUE, Months.months(Integer.MIN_VALUE));
        assertEquals(13, Months.months(13).getMonths());
        assertEquals(-1, Months.months(-1).getMonths());
    }


    @Test
    public void testMonthsBetweenInstants() {
        DateTime start = new DateTime(2010, 1, 1, 0, 0, 0, 0);
        DateTime end = new DateTime(2010, 4, 1, 0, 0, 0, 0);
        assertEquals(3, Months.monthsBetween(start, end).getMonths());
        assertEquals(-3, Months.monthsBetween(end, start).getMonths());
        assertEquals(0, Months.monthsBetween(start, start).getMonths());
    }


    @Test
    public void testMonthsBetweenPartials() {
        LocalDate start = new LocalDate(2010, 1, 1);
        LocalDate end = new LocalDate(2010, 5, 1);
        assertEquals(4, Months.monthsBetween(start, end).getMonths());
        assertEquals(-4, Months.monthsBetween(end, start).getMonths());
    
        LocalTime t1 = new LocalTime(10, 0, 0, 0);
        LocalTime t2 = new LocalTime(12, 0, 0, 0);
        assertEquals(0, Months.monthsBetween(t1, t2).getMonths());
    }


    @Test
    public void testMonthsIn() {
        assertSame(Months.ZERO, Months.monthsIn(null));
        DateTime start = new DateTime(2010, 1, 1, 0, 0, 0, 0);
        DateTime end = new DateTime(2010, 7, 1, 0, 0, 0, 0);
        Interval interval = new Interval(start, end);
        assertEquals(6, Months.monthsIn(interval).getMonths());
    }


    @Test
    public void testParseMonths() {
        assertSame(Months.ZERO, Months.parseMonths(null));
        assertEquals(5, Months.parseMonths("P5M").getMonths());
        assertEquals(-2, Months.parseMonths("P-2M").getMonths());
        try {
            Months.parseMonths("P1Y");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            // expected
        }
    }


    @Test
    public void testGetters() {
        Months m = Months.months(7);
        assertEquals(DurationFieldType.months(), m.getFieldType());
        assertEquals(PeriodType.months(), m.getPeriodType());
        assertEquals(7, m.getMonths());
    }


    @Test
    public void testPlusInt() {
        Months m = Months.months(3);
        assertSame(m, m.plus(0));
        assertEquals(5, m.plus(2).getMonths());
        assertEquals(1, m.plus(-2).getMonths());
        try {
            Months.MAX_VALUE.plus(1);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testPlusMonths() {
        Months m = Months.months(3);
        assertSame(m, m.plus((Months) null));
        assertEquals(8, m.plus(Months.months(5)).getMonths());
    }


    @Test
    public void testMinusInt() {
        Months m = Months.months(5);
        assertEquals(3, m.minus(2).getMonths());
        assertEquals(7, m.minus(-2).getMonths());
        try {
            Months.MIN_VALUE.minus(1);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testMinusMonths() {
        Months m = Months.months(5);
        assertSame(m, m.minus((Months) null));
        assertEquals(2, m.minus(Months.months(3)).getMonths());
    }


    @Test
    public void testMultipliedBy() {
        Months m = Months.months(3);
        assertEquals(9, m.multipliedBy(3).getMonths());
        assertEquals(-6, m.multipliedBy(-2).getMonths());
        assertEquals(0, m.multipliedBy(0).getMonths());
        try {
            Months.MAX_VALUE.multipliedBy(2);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testDividedBy() {
        Months m = Months.months(6);
        assertSame(m, m.dividedBy(1));
        assertEquals(3, m.dividedBy(2).getMonths());
        assertEquals(-3, m.dividedBy(-2).getMonths());
        try {
            m.dividedBy(0);
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testNegated() {
        assertEquals(-3, Months.months(3).negated().getMonths());
        assertEquals(3, Months.months(-3).negated().getMonths());
        assertEquals(0, Months.ZERO.negated().getMonths());
        try {
            Months.MIN_VALUE.negated();
            fail("Expected ArithmeticException");
        } catch (ArithmeticException ex) {
            // expected
        }
    }


    @Test
    public void testIsGreaterThan() {
        assertTrue(Months.months(1).isGreaterThan(null));
        assertFalse(Months.ZERO.isGreaterThan(null));
        assertFalse(Months.months(-1).isGreaterThan(null));
        assertTrue(Months.months(5).isGreaterThan(Months.months(3)));
        assertFalse(Months.months(3).isGreaterThan(Months.months(3)));
        assertFalse(Months.months(2).isGreaterThan(Months.months(3)));
    }


    @Test
    public void testIsLessThan() {
        assertTrue(Months.months(-1).isLessThan(null));
        assertFalse(Months.ZERO.isLessThan(null));
        assertFalse(Months.months(1).isLessThan(null));
        assertTrue(Months.months(2).isLessThan(Months.months(3)));
        assertFalse(Months.months(3).isLessThan(Months.months(3)));
        assertFalse(Months.months(5).isLessThan(Months.months(3)));
    }


    @Test
    public void testSerialization() throws Exception {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(Months.months(5));
        oos.close();
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        Months result = (Months) ois.readObject();
        assertSame(Months.FIVE, result);
    }


    @Test
    public void testToString() {
        assertEquals("P0M", Months.ZERO.toString());
        assertEquals("P4M", Months.months(4).toString());
        assertEquals("P-3M", Months.months(-3).toString());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

