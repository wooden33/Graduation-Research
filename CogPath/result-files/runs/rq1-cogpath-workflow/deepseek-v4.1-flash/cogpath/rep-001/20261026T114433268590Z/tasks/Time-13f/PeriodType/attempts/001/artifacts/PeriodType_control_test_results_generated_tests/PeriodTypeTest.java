package org.joda.time;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class PeriodTypeTest {


    @Test
    public void testStandard() {
        PeriodType type = PeriodType.standard();
        assertEquals("Standard", type.getName());
        assertEquals(8, type.size());
        assertSame(type, PeriodType.standard());
        assertTrue(type.isSupported(DurationFieldType.years()));
        assertTrue(type.isSupported(DurationFieldType.months()));
        assertTrue(type.isSupported(DurationFieldType.weeks()));
        assertTrue(type.isSupported(DurationFieldType.days()));
        assertTrue(type.isSupported(DurationFieldType.hours()));
        assertTrue(type.isSupported(DurationFieldType.minutes()));
        assertTrue(type.isSupported(DurationFieldType.seconds()));
        assertTrue(type.isSupported(DurationFieldType.millis()));
    }


    @Test
    public void testPredefinedTypes() {
        assertEquals("YearMonthDayTime", PeriodType.yearMonthDayTime().getName());
        assertEquals(7, PeriodType.yearMonthDayTime().size());
        assertSame(PeriodType.yearMonthDayTime(), PeriodType.yearMonthDayTime());
    
        assertEquals("YearMonthDay", PeriodType.yearMonthDay().getName());
        assertEquals(3, PeriodType.yearMonthDay().size());
        assertSame(PeriodType.yearMonthDay(), PeriodType.yearMonthDay());
    
        assertEquals("YearWeekDayTime", PeriodType.yearWeekDayTime().getName());
        assertEquals(7, PeriodType.yearWeekDayTime().size());
        assertSame(PeriodType.yearWeekDayTime(), PeriodType.yearWeekDayTime());
    
        assertEquals("YearWeekDay", PeriodType.yearWeekDay().getName());
        assertEquals(3, PeriodType.yearWeekDay().size());
        assertSame(PeriodType.yearWeekDay(), PeriodType.yearWeekDay());
    
        assertEquals("YearDayTime", PeriodType.yearDayTime().getName());
        assertEquals(6, PeriodType.yearDayTime().size());
        assertSame(PeriodType.yearDayTime(), PeriodType.yearDayTime());
    
        assertEquals("YearDay", PeriodType.yearDay().getName());
        assertEquals(2, PeriodType.yearDay().size());
        assertSame(PeriodType.yearDay(), PeriodType.yearDay());
    
        assertEquals("DayTime", PeriodType.dayTime().getName());
        assertEquals(5, PeriodType.dayTime().size());
        assertSame(PeriodType.dayTime(), PeriodType.dayTime());
    
        assertEquals("Time", PeriodType.time().getName());
        assertEquals(4, PeriodType.time().size());
        assertSame(PeriodType.time(), PeriodType.time());
    }


    @Test
    public void testSingleFieldTypes() {
        assertEquals("Years", PeriodType.years().getName());
        assertEquals(1, PeriodType.years().size());
        assertSame(PeriodType.years(), PeriodType.years());
    
        assertEquals("Months", PeriodType.months().getName());
        assertEquals(1, PeriodType.months().size());
        assertSame(PeriodType.months(), PeriodType.months());
    
        assertEquals("Weeks", PeriodType.weeks().getName());
        assertEquals(1, PeriodType.weeks().size());
        assertSame(PeriodType.weeks(), PeriodType.weeks());
    
        assertEquals("Days", PeriodType.days().getName());
        assertEquals(1, PeriodType.days().size());
        assertSame(PeriodType.days(), PeriodType.days());
    
        assertEquals("Hours", PeriodType.hours().getName());
        assertEquals(1, PeriodType.hours().size());
        assertSame(PeriodType.hours(), PeriodType.hours());
    
        assertEquals("Minutes", PeriodType.minutes().getName());
        assertEquals(1, PeriodType.minutes().size());
        assertSame(PeriodType.minutes(), PeriodType.minutes());
    
        assertEquals("Seconds", PeriodType.seconds().getName());
        assertEquals(1, PeriodType.seconds().size());
        assertSame(PeriodType.seconds(), PeriodType.seconds());
    
        assertEquals("Millis", PeriodType.millis().getName());
        assertEquals(1, PeriodType.millis().size());
        assertSame(PeriodType.millis(), PeriodType.millis());
    }


    @Test
    public void testForFieldsNullAndEmpty() {
        try {
            PeriodType.forFields(null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("Types array must not be null or empty", ex.getMessage());
        }
        try {
            PeriodType.forFields(new DurationFieldType[0]);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("Types array must not be null or empty", ex.getMessage());
        }
    }


    @Test
    public void testForFieldsContainsNull() {
        try {
            PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years(), null });
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("Types array must not contain null", ex.getMessage());
        }
    }


    @Test
    public void testForFieldsStandard() {
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.hours(), DurationFieldType.minutes(),
            DurationFieldType.seconds(), DurationFieldType.millis()
        };
        PeriodType type = PeriodType.forFields(types);
        assertSame(PeriodType.standard(), type);
        // second call should hit cache
        assertSame(type, PeriodType.forFields(types));
    }


    @Test
    public void testForFieldsKnownSubsets() {
        assertSame(PeriodType.yearMonthDay(), PeriodType.forFields(new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(), DurationFieldType.days()
        }));
        assertSame(PeriodType.time(), PeriodType.forFields(new DurationFieldType[] {
            DurationFieldType.hours(), DurationFieldType.minutes(),
            DurationFieldType.seconds(), DurationFieldType.millis()
        }));
        assertSame(PeriodType.years(), PeriodType.forFields(new DurationFieldType[] {
            DurationFieldType.years()
        }));
        assertSame(PeriodType.millis(), PeriodType.forFields(new DurationFieldType[] {
            DurationFieldType.millis()
        }));
    }


    @Test
    public void testForFieldsUnsupported() {
        try {
            PeriodType.forFields(new DurationFieldType[] { DurationFieldType.eras() });
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("PeriodType does not support fields:"));
        }
    }


    @Test
    public void testForFieldsOutOfOrder() {
        PeriodType first = PeriodType.forFields(new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(), DurationFieldType.days()
        });
        PeriodType second = PeriodType.forFields(new DurationFieldType[] {
            DurationFieldType.days(), DurationFieldType.years(), DurationFieldType.months()
        });
        assertSame(first, second);
    }


    @Test
    public void testAccessors() {
        PeriodType type = PeriodType.yearMonthDay();
        assertEquals(DurationFieldType.years(), type.getFieldType(0));
        assertEquals(DurationFieldType.months(), type.getFieldType(1));
        assertEquals(DurationFieldType.days(), type.getFieldType(2));
        assertEquals(0, type.indexOf(DurationFieldType.years()));
        assertEquals(1, type.indexOf(DurationFieldType.months()));
        assertEquals(2, type.indexOf(DurationFieldType.days()));
        assertEquals(-1, type.indexOf(DurationFieldType.weeks()));
        assertEquals(-1, type.indexOf(null));
        assertFalse(type.isSupported(null));
        assertFalse(type.isSupported(DurationFieldType.weeks()));
        assertEquals("PeriodType[YearMonthDay]", type.toString());
    }


    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetFieldTypeInvalidIndex() {
        PeriodType.years().getFieldType(5);
    }


    @Test
    public void testWithFieldRemoved() {
        PeriodType noYears = PeriodType.standard().withYearsRemoved();
        assertEquals("StandardNoYears", noYears.getName());
        assertEquals(7, noYears.size());
        assertFalse(noYears.isSupported(DurationFieldType.years()));
    
        PeriodType noMonths = PeriodType.standard().withMonthsRemoved();
        assertEquals("StandardNoMonths", noMonths.getName());
        assertFalse(noMonths.isSupported(DurationFieldType.months()));
    
        PeriodType noWeeks = PeriodType.standard().withWeeksRemoved();
        assertEquals("StandardNoWeeks", noWeeks.getName());
        assertFalse(noWeeks.isSupported(DurationFieldType.weeks()));
    
        PeriodType noDays = PeriodType.standard().withDaysRemoved();
        assertEquals("StandardNoDays", noDays.getName());
        assertFalse(noDays.isSupported(DurationFieldType.days()));
    
        PeriodType noHours = PeriodType.standard().withHoursRemoved();
        assertEquals("StandardNoHours", noHours.getName());
        assertFalse(noHours.isSupported(DurationFieldType.hours()));
    
        PeriodType noMinutes = PeriodType.standard().withMinutesRemoved();
        assertEquals("StandardNoMinutes", noMinutes.getName());
        assertFalse(noMinutes.isSupported(DurationFieldType.minutes()));
    
        PeriodType noSeconds = PeriodType.standard().withSecondsRemoved();
        assertEquals("StandardNoSeconds", noSeconds.getName());
        assertFalse(noSeconds.isSupported(DurationFieldType.seconds()));
    
        PeriodType noMillis = PeriodType.standard().withMillisRemoved();
        assertEquals("StandardNoMillis", noMillis.getName());
        assertFalse(noMillis.isSupported(DurationFieldType.millis()));
    }


    @Test
    public void testWithFieldRemovedAlreadyAbsent() {
        PeriodType type = PeriodType.years();
        assertSame(type, type.withMonthsRemoved());
        assertSame(type, type.withWeeksRemoved());
        assertSame(type, type.withDaysRemoved());
        assertSame(type, type.withHoursRemoved());
        assertSame(type, type.withMinutesRemoved());
        assertSame(type, type.withSecondsRemoved());
        assertSame(type, type.withMillisRemoved());
    }


    @Test
    public void testEqualsAndHashCode() {
        PeriodType a = PeriodType.yearMonthDay();
        PeriodType b = PeriodType.forFields(new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(), DurationFieldType.days()
        });
        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a period type"));
        assertFalse(a.equals(PeriodType.standard()));
    }


    @Test
    public void testGetIndexedField() {
        PeriodType type = PeriodType.yearMonthDay();
        MutablePeriod period = new MutablePeriod(1, 2, 0, 3, 0, 0, 0, 0, type);
        assertEquals(1, type.getIndexedField(period, PeriodType.YEAR_INDEX));
        assertEquals(2, type.getIndexedField(period, PeriodType.MONTH_INDEX));
        assertEquals(0, type.getIndexedField(period, PeriodType.WEEK_INDEX));
        assertEquals(3, type.getIndexedField(period, PeriodType.DAY_INDEX));
        assertEquals(0, type.getIndexedField(period, PeriodType.HOUR_INDEX));
    }


    @Test
    public void testSetIndexedField() {
        PeriodType type = PeriodType.yearMonthDay();
        int[] values = new int[3];
        assertTrue(type.setIndexedField(null, PeriodType.YEAR_INDEX, values, 5));
        assertEquals(5, values[0]);
        assertTrue(type.setIndexedField(null, PeriodType.DAY_INDEX, values, 7));
        assertEquals(7, values[2]);
        try {
            type.setIndexedField(null, PeriodType.WEEK_INDEX, values, 1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ex) {
            assertEquals("Field is not supported", ex.getMessage());
        }
    }


    @Test
    public void testAddIndexedField() {
        PeriodType type = PeriodType.yearMonthDay();
        int[] values = new int[] { 1, 2, 3 };
        assertFalse(type.addIndexedField(null, PeriodType.YEAR_INDEX, values, 0));
        assertEquals(1, values[0]);
        assertTrue(type.addIndexedField(null, PeriodType.YEAR_INDEX, values, 4));
        assertEquals(5, values[0]);
        try {
            type.addIndexedField(null, PeriodType.WEEK_INDEX, values, 1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ex) {
            assertEquals("Field is not supported", ex.getMessage());
        }
    }


    @Test
    public void testForFieldsFullStandardCachePopulated() {
        // Ensure cache is populated
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.hours(), DurationFieldType.minutes(),
            DurationFieldType.seconds(), DurationFieldType.millis()
        };
        PeriodType type = PeriodType.forFields(types);
        assertSame(PeriodType.standard(), type);
        assertEquals(8, type.size());
        assertTrue(type.isSupported(DurationFieldType.hours()));
    }


    @Test
    public void testForFieldsMissingHoursWithUnsupportedLeftover() {
        // Ensure cache is populated
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.minutes(), DurationFieldType.seconds(),
            DurationFieldType.millis(), DurationFieldType.eras()
        };
        try {
            PeriodType.forFields(types);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("PeriodType does not support fields:"));
            assertTrue(ex.getMessage().contains("eras"));
        }
    }


    @Test
    public void testForFieldsAllFieldsReversedOrderReturnsStandard() {
        // Populate the cache so cache.isEmpty() is false
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.millis(), DurationFieldType.seconds(),
            DurationFieldType.minutes(), DurationFieldType.hours(),
            DurationFieldType.days(), DurationFieldType.weeks(),
            DurationFieldType.months(), DurationFieldType.years()
        };
        PeriodType type = PeriodType.forFields(types);
        assertSame(PeriodType.standard(), type);
        assertEquals(8, type.size());
        assertTrue(type.isSupported(DurationFieldType.years()));
        assertTrue(type.isSupported(DurationFieldType.millis()));
    }


    @Test
    public void testForFieldsAllStandardPlusUnsupportedThrows() {
        // Populate the cache so cache.isEmpty() is false
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.hours(), DurationFieldType.minutes(),
            DurationFieldType.seconds(), DurationFieldType.millis(),
            DurationFieldType.eras()
        };
        try {
            PeriodType.forFields(types);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("PeriodType does not support fields:"));
            assertTrue(ex.getMessage().contains("eras"));
        }
    }


    @Test
    public void testForFieldsFreshPermutationAllStandardFields() {
        // Populate the cache so cache.isEmpty() is false (line 511 False)
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        // A permutation of all 8 standard fields not previously used by other tests,
        // guaranteeing the inPartType lookup misses the cache (lines 531-535 False).
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.months(), DurationFieldType.years(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.hours(), DurationFieldType.minutes(),
            DurationFieldType.seconds(), DurationFieldType.millis()
        };
        PeriodType type = PeriodType.forFields(types);
        // All removals succeed, list empty, normalized type resolves to standard
        assertSame(PeriodType.standard(), type);
        assertEquals(8, type.size());
        assertTrue(type.isSupported(DurationFieldType.years()));
        assertTrue(type.isSupported(DurationFieldType.months()));
        assertTrue(type.isSupported(DurationFieldType.millis()));
    }


    @Test
    public void testForFieldsMissingMinutesWithUnsupportedLeftover() {
        // Populate the cache so cache.isEmpty() is false (line 511 False)
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        // Fresh array (not previously cached) so lines 531-535 are False.
        // Minutes omitted -> line 555 True; eras leftover -> line 564 True.
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.hours(), DurationFieldType.seconds(),
            DurationFieldType.millis(), DurationFieldType.eras()
        };
        try {
            PeriodType.forFields(types);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("PeriodType does not support fields:"));
            assertTrue(ex.getMessage().contains("eras"));
        }
    }


    @Test
    public void testForFieldsAllStandardFieldsCacheMissResolvesToStandard() {
        // Populate the cache so cache.isEmpty() is false (line 511 False)
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        // Fresh permutation of all 8 standard fields, not previously cached,
        // so the inPartType lookup misses (lines 532/535 False).
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.weeks(), DurationFieldType.months(),
            DurationFieldType.years(), DurationFieldType.days(),
            DurationFieldType.minutes(), DurationFieldType.hours(),
            DurationFieldType.millis(), DurationFieldType.seconds()
        };
        PeriodType type = PeriodType.forFields(types);
        // All removals succeed, list empty, normalized type resolves to standard
        assertSame(PeriodType.standard(), type);
        assertEquals(8, type.size());
        assertTrue(type.isSupported(DurationFieldType.years()));
        assertTrue(type.isSupported(DurationFieldType.months()));
        assertTrue(type.isSupported(DurationFieldType.weeks()));
        assertTrue(type.isSupported(DurationFieldType.days()));
        assertTrue(type.isSupported(DurationFieldType.hours()));
        assertTrue(type.isSupported(DurationFieldType.minutes()));
        assertTrue(type.isSupported(DurationFieldType.seconds()));
        assertTrue(type.isSupported(DurationFieldType.millis()));
    }


    @Test
    public void testForFieldsMissingSecondsWithUnsupportedLeftover() {
        // Populate the cache so cache.isEmpty() is false (line 511 False)
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        // Fresh array (not previously cached) so lines 531-535 are False.
        // Seconds omitted -> line 558 True -> withSecondsRemoved() executed.
        // Eras leftover -> line 564 True -> cache put and throw.
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.months(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.hours(), DurationFieldType.minutes(),
            DurationFieldType.millis(), DurationFieldType.eras()
        };
        try {
            PeriodType.forFields(types);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("PeriodType does not support fields:"));
            assertTrue(ex.getMessage().contains("eras"));
        }
    }


    @Test
    public void testForFieldsFreshPermutationCacheMissReturnsStandard() {
        // Populate the cache so cache.isEmpty() is false (line 511 False)
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        // Fresh permutation of all 8 standard fields, not previously cached,
        // so the inPartType lookup misses (lines 532/535 False).
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.seconds(), DurationFieldType.millis(),
            DurationFieldType.years(), DurationFieldType.months(),
            DurationFieldType.weeks(), DurationFieldType.days(),
            DurationFieldType.hours(), DurationFieldType.minutes()
        };
        PeriodType type = PeriodType.forFields(types);
        // All removals succeed, list empty, normalized type resolves to standard
        assertSame(PeriodType.standard(), type);
        assertEquals(8, type.size());
        assertTrue(type.isSupported(DurationFieldType.years()));
        assertTrue(type.isSupported(DurationFieldType.months()));
        assertTrue(type.isSupported(DurationFieldType.weeks()));
        assertTrue(type.isSupported(DurationFieldType.days()));
        assertTrue(type.isSupported(DurationFieldType.hours()));
        assertTrue(type.isSupported(DurationFieldType.minutes()));
        assertTrue(type.isSupported(DurationFieldType.seconds()));
        assertTrue(type.isSupported(DurationFieldType.millis()));
    }


    @Test
    public void testForFieldsMissingMonthsWithUnsupportedLeftover() {
        // Populate the cache so cache.isEmpty() is false (line 511 False)
        PeriodType.forFields(new DurationFieldType[] { DurationFieldType.years() });
    
        // Fresh array (not previously cached) so lines 531-535 are False.
        // Months omitted -> line 543 True -> withMonthsRemoved() executed.
        // Eras leftover -> line 564 True -> cache put and throw.
        DurationFieldType[] types = new DurationFieldType[] {
            DurationFieldType.years(), DurationFieldType.weeks(),
            DurationFieldType.days(), DurationFieldType.hours(),
            DurationFieldType.minutes(), DurationFieldType.seconds(),
            DurationFieldType.millis(), DurationFieldType.eras()
        };
        try {
            PeriodType.forFields(types);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("PeriodType does not support fields:"));
            assertTrue(ex.getMessage().contains("eras"));
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

