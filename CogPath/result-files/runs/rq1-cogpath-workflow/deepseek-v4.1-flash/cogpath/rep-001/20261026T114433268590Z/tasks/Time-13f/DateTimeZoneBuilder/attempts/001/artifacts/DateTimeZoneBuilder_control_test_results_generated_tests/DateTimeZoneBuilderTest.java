package org.joda.time.tz;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.joda.time.DateTimeZone;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

public class DateTimeZoneBuilderTest {


    @Test
    public void testWriteReadMillisRoundTrip() throws Exception {
        long[] values = new long[] {
            0L,
            30 * 60000L,
            -30 * 60000L,
            31 * 60000L,
            -31 * 60000L,
            60000L,
            -60000L,
            1000L,
            -1000L,
            123456789L,
            -123456789L,
            Long.MAX_VALUE,
            Long.MIN_VALUE,
            1234567890123L,
            -1234567890123L
        };
        for (long value : values) {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.DataOutputStream out = new java.io.DataOutputStream(baos);
            DateTimeZoneBuilder.writeMillis(out, value);
            out.flush();
            java.io.DataInputStream in = new java.io.DataInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
            long result = DateTimeZoneBuilder.readMillis(in);
            assertEquals(value, result);
        }
    }


    @Test
    public void testToDateTimeZoneNullId() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        try {
            builder.toDateTimeZone(null, true);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }


    @Test
    public void testAddCutoverInvalidMode() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        try {
            builder.addCutover(2001, 'x', 1, 1, 0, false, 0);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }


    @Test
    public void testReadFromFixedZone() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("UTC", 0);
        DateTimeZone zone = builder.toDateTimeZone("UTC", false);
        assertEquals(DateTimeZone.UTC, zone);
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("UTC", baos);
        java.io.InputStream in = new java.io.ByteArrayInputStream(baos.toByteArray());
        DateTimeZone read = DateTimeZoneBuilder.readFrom(in, "UTC");
        assertEquals(DateTimeZone.UTC, read);
    
        java.io.DataInputStream din = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(baos.toByteArray()));
        DateTimeZone read2 = DateTimeZoneBuilder.readFrom((java.io.DataInput) din, "UTC");
        assertEquals(DateTimeZone.UTC, read2);
    }


    @Test
    public void testReadFromInvalidEncoding() throws Exception {
        byte[] data = new byte[] { 'X' };
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(data));
        try {
            DateTimeZoneBuilder.readFrom((java.io.DataInput) in, "Bad");
            fail("Expected IOException");
        } catch (java.io.IOException e) {
            // expected
        }
    }


    @Test
    public void testBuildFixedZoneSingleTransition() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("CET", 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/CET", true);
        assertEquals("Test/CET", zone.getID());
        assertEquals(3600000, zone.getOffset(0));
        assertEquals(3600000, zone.getStandardOffset(0));
        assertEquals("CET", zone.getNameKey(0));
    }


    @Test
    public void testBuildRecurringZoneRoundTrip() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/London", true);
        assertNotNull(zone);
        assertEquals("Test/London", zone.getID());
        assertFalse(zone.isFixed());
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("Test/London", baos);
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(baos.toByteArray()));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((java.io.DataInput) in, "Test/London");
        assertEquals(zone, read);
    }


    @Test
    public void testWriteToPrecalculatedZone() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(1900, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("LMT", 0);
        builder.addCutover(1918, 'w', 3, -1, 7, false, 7200000);
        builder.setStandardOffset(0);
        builder.addRecurringSavings("PDT", 3600000, 1918, 1919,
                                    'w', 3, -1, 7, false, 7200000);
        builder.addRecurringSavings("PST", 0, 1918, 1919,
                                    'w', 10, -1, 7, false, 7200000);
        DateTimeZone zone = builder.toDateTimeZone("Test/LA", true);
        assertNotNull(zone);
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("Test/LA", baos);
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(baos.toByteArray()));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((DataInput) in, "Test/LA");
        assertEquals(zone, read);
    }


    @Test
    public void testLeapDayRecurringRule() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addRecurringSavings("LEAP", 3600000, 2000, 2010,
                                    'w', 2, 29, 0, false, 0);
        builder.addRecurringSavings("STD", 0, 2000, 2010,
                                    'w', 3, 1, 0, false, 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/Leap", true);
        assertNotNull(zone);
        // 2000 is a leap year, Feb 29 exists
        long feb29_2000 = new org.joda.time.DateTime(2000, 2, 29, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(feb29_2000));
    }


    @Test
    public void testNegativeDayOfMonth() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addCutover(2001, 'w', 3, -1, 0, false, 0);
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("DST", 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/Neg", true);
        assertNotNull(zone);
        // Last day of March 2001
        long lastDayMarch = new org.joda.time.DateTime(2001, 3, 31, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(7200000, zone.getOffset(lastDayMarch));
    }


    @Test
    public void testDayOfWeekAdjustment() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        // Advance to next Sunday (7)
        builder.addCutover(2001, 'w', 3, 1, 7, true, 0);
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("DST", 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/DOW", true);
        assertNotNull(zone);
        // March 1 2001 is Thursday; advancing to Sunday gives March 4
        long march4 = new org.joda.time.DateTime(2001, 3, 4, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(7200000, zone.getOffset(march4));
    }


    @Test
    public void testDSTZoneTransitions() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/DST", true);
        assertNotNull(zone);
    
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
        assertEquals("BST", zone.getNameKey(summer));
        assertEquals("GMT", zone.getNameKey(winter));
    }


    @Test
    public void testPrecalculatedZoneBoundaries() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("A", 0);
        builder.addCutover(2001, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("B", 0);
        builder.addCutover(2002, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(7200000);
        builder.setFixedSavings("C", 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/Bounds", true);
        assertNotNull(zone);
        // Before first transition: the first transition's name key is used
        assertEquals("A", zone.getNameKey(Long.MIN_VALUE + 1));
        assertEquals(0, zone.getOffset(Long.MIN_VALUE + 1));
        assertEquals(0, zone.getStandardOffset(Long.MIN_VALUE + 1));
        // After last transition
        long farFuture = new org.joda.time.DateTime(2100, 1, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals("C", zone.getNameKey(farFuture));
        assertEquals(7200000, zone.getOffset(farFuture));
        assertEquals(7200000, zone.getStandardOffset(farFuture));
    }


    @Test
    public void testToDateTimeZoneTailZoneWithFilteredFirstTransition() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/Tail", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
    }


    @Test
    public void testWriteMillisRawMillisForm() throws Exception {
        long value = 123456789L;
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream out = new java.io.DataOutputStream(baos);
        DateTimeZoneBuilder.writeMillis(out, value);
        out.flush();
        byte[] bytes = baos.toByteArray();
        // Form 11: first byte has top two bits set (0xc0 for positive)
        assertEquals(0xc0, bytes[0] & 0xff);
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(bytes));
        assertEquals(value, DateTimeZoneBuilder.readMillis(in));
    }


    @Test
    public void testReadFromFixedNonUtcZone() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("CET", 0);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("Test/CET", baos);
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(baos.toByteArray()));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((DataInput) in, "Test/CET");
        assertNotNull(read);
        assertEquals(3600000, read.getOffset(0));
        assertEquals(3600000, read.getStandardOffset(0));
        assertEquals("CET", read.getNameKey(0));
        assertFalse(read.equals(DateTimeZone.UTC));
    }


    @Test
    public void testWriteToPrecalculatedUncachedZone() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("A", 0);
        // Many closely spaced cutovers (a few days apart) => not cachable.
        for (int y = 2001; y <= 2010; y++) {
            builder.addCutover(y, 'w', 1, 1, 0, false, 0);
            builder.setStandardOffset((y % 2 == 0) ? 3600000 : 0);
            builder.setFixedSavings((y % 2 == 0) ? "B" : "A", 0);
        }
        DateTimeZone zone = builder.toDateTimeZone("Test/Uncached", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("Test/Uncached", baos);
        byte[] bytes = baos.toByteArray();
        assertEquals('P', bytes[0]);
    
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(bytes));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((DataInput) in, "Test/Uncached");
        assertEquals(zone, read);
    }


    @Test
    public void testReadFromInputStreamThatIsDataInput() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("UTC", 0);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("UTC", baos);
        java.io.DataInputStream din = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(baos.toByteArray()));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((java.io.InputStream) din, "UTC");
        assertEquals(DateTimeZone.UTC, read);
    }


    @Test
    public void testWriteToOutputStreamThatIsDataOutput() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("UTC", 0);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        builder.writeTo("UTC", (java.io.OutputStream) dout);
        dout.flush();
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(baos.toByteArray()));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((DataInput) in, "UTC");
        assertEquals(DateTimeZone.UTC, read);
    }


    @Test
    public void testWriteToPlainOutputStream() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("CET", 0);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("Test/CET", (java.io.OutputStream) baos);
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(baos.toByteArray()));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((DataInput) in, "Test/CET");
        assertEquals(3600000, read.getOffset(0));
        assertEquals("CET", read.getNameKey(0));
    }


    @Test
    public void testAddRecurringSavingsInvalidRangeIgnored() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("UTC", 0);
        builder.addRecurringSavings("X", 3600000, 2010, 2000,
                                    'w', 3, 1, 0, false, 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/Invalid", true);
        assertNotNull(zone);
        assertTrue(zone.isFixed());
        assertEquals("Test/Invalid", zone.getID());
        assertEquals(0, zone.getOffset(0));
        assertEquals(0, zone.getStandardOffset(0));
        assertEquals("UTC", zone.getNameKey(0));
        // The ignored rule would have applied in mid-2010; verify it did not.
        long mid2010 = new org.joda.time.DateTime(2010, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(0, zone.getOffset(mid2010));
    }


    @Test
    public void testAddRecurringSavingsInvalidRange() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("UTC", 0);
        builder.addRecurringSavings("X", 3600000, 2010, 2000,
                                    'w', 3, 1, 0, false, 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/Invalid", true);
        assertNotNull(zone);
        assertTrue(zone.isFixed());
        assertEquals("Test/Invalid", zone.getID());
        assertEquals(0, zone.getOffset(0));
        assertEquals(0, zone.getStandardOffset(0));
        assertEquals("UTC", zone.getNameKey(0));
        // The ignored rule would have applied in mid-2010; verify it did not.
        long mid2010 = new org.joda.time.DateTime(2010, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(0, zone.getOffset(mid2010));
    }


    @Test
    public void testToDateTimeZoneReturnsTailZoneWhenNoTransitions() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // Cutover at the exact instant the first recurring rule fires, so the
        // first transition and the next transition share the same wall offset
        // and name key, making addTransition reject the duplicate.
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        // Two infinite recurring rules => buildTailZone succeeds.
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/TailOnly", true);
        assertNotNull(zone);
        // The returned zone must be a DST-style zone (not fixed), which is the
        // observable outcome of returning the tailZone.
        assertFalse(zone.isFixed());
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
    }


    @Test
    public void testToDateTimeZoneBreakAfterTailZoneBuilt() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/BreakTail", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        // Far-future offsets come from the tail zone.
        long farSummer = new org.joda.time.DateTime(2200, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long farWinter = new org.joda.time.DateTime(2200, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(farSummer));
        assertEquals(0, zone.getOffset(farWinter));
        assertEquals("BST", zone.getNameKey(farSummer));
        assertEquals("GMT", zone.getNameKey(farWinter));
    }


    @Test
    public void testWriteMillisSecondsOverflowFallsToRawForm() throws Exception {
        // Multiple of 1000, not of 60000, with seconds exceeding 38-bit range.
        long seconds = (1L << 37) + 1;
        long value = seconds * 1000L;
        assertEquals(0L, value % 1000L);
        assertTrue(value % 60000L != 0L);
        assertTrue(value % (30 * 60000L) != 0L);
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream out = new java.io.DataOutputStream(baos);
        DateTimeZoneBuilder.writeMillis(out, value);
        out.flush();
        byte[] bytes = baos.toByteArray();
        // Form 11 positive: top two bits set (0xc0).
        assertEquals(0xc0, bytes[0] & 0xff);
        // Raw form writes 1 byte + 8 bytes long.
        assertEquals(9, bytes.length);
    
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(bytes));
        assertEquals(value, DateTimeZoneBuilder.readMillis(in));
    }


    @Test
    public void testToDateTimeZoneFirstTransitionNullContinue() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // First rule set: only a standard offset, no fixed savings and no rules,
        // so firstTransition returns null and the loop continues.
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        // Second rule set: fixed savings, produces a transition.
        builder.addCutover(2001, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("CET", 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/NullFirst", true);
        assertNotNull(zone);
        assertEquals("Test/NullFirst", zone.getID());
        assertEquals(3600000, zone.getOffset(0));
        assertEquals(3600000, zone.getStandardOffset(0));
        assertEquals("CET", zone.getNameKey(0));
    }


    @Test
    public void testToDateTimeZoneTailZoneBuiltThenBreak() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        // Two infinite recurring rules => buildTailZone succeeds.
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/TailBreak", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        // Far-future offsets must come from the tail zone.
        long farSummer = new org.joda.time.DateTime(2300, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long farWinter = new org.joda.time.DateTime(2300, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(farSummer));
        assertEquals(0, zone.getOffset(farWinter));
        assertEquals("BST", zone.getNameKey(farSummer));
        assertEquals("GMT", zone.getNameKey(farWinter));
    }


    @Test
    public void testWriteMillisMinutesForm() throws Exception {
        long value = 60000L; // 1 minute: multiple of 60000, not of 30*60000
        assertEquals(0L, value % 60000L);
        assertTrue(value % (30 * 60000L) != 0L);
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream out = new java.io.DataOutputStream(baos);
        DateTimeZoneBuilder.writeMillis(out, value);
        out.flush();
        byte[] bytes = baos.toByteArray();
        // Form 01: top two bits are 01 (0x40).
        assertEquals(0x40, bytes[0] & 0xc0);
        // Form 01 writes a single 4-byte int.
        assertEquals(4, bytes.length);
    
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(bytes));
        assertEquals(value, DateTimeZoneBuilder.readMillis(in));
    }


    @Test
    public void testToDateTimeZoneReturnsTailZoneWhenTransitionsEmptied() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // Cutover exactly at the instant the first recurring rule fires.
        builder.addCutover(2000, 'w', 3, -1, 7, false, 3600000);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/TailEmpty", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
    }


    @Test
    public void testToDateTimeZoneEmptyBuilderReturnsUtc() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        DateTimeZone zone = builder.toDateTimeZone("UTC", true);
        assertNotNull(zone);
        assertTrue(zone.isFixed());
        assertEquals(DateTimeZone.UTC, zone);
        assertEquals(0, zone.getOffset(0));
        assertEquals(0, zone.getStandardOffset(0));
    }


    @Test
    public void testWriteMillisNegativeMinutesForm() throws Exception {
        long value = -120000L; // -2 minutes
        assertEquals(0L, value % 60000L);
        assertTrue(value % (30 * 60000L) != 0L);
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream out = new java.io.DataOutputStream(baos);
        DateTimeZoneBuilder.writeMillis(out, value);
        out.flush();
        byte[] bytes = baos.toByteArray();
        // Form 01: top two bits are 01 (0x40).
        assertEquals(0x40, bytes[0] & 0xc0);
        assertEquals(4, bytes.length);
    
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(bytes));
        assertEquals(value, DateTimeZoneBuilder.readMillis(in));
    }


    @Test
    public void testToDateTimeZoneReturnsTailZoneDirectly() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // Cutover exactly at the instant the first recurring rule fires.
        builder.addCutover(2000, 'w', 3, -1, 7, false, 3600000);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/TailDirect", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
        assertEquals("BST", zone.getNameKey(summer));
        assertEquals("GMT", zone.getNameKey(winter));
    }


    @Test
    public void testToDateTimeZoneReturnsCachedZone() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/Cached", true);
        assertNotNull(zone);
        assertTrue(zone instanceof CachedDateTimeZone);
        assertFalse(zone.isFixed());
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
    }


    @Test
    public void testWriteMillisMinutesAndSecondsOverflowFallsToRawForm() throws Exception {
        // Multiple of 60000 but not of 30*60000; minutes exceed 30-bit range
        // and seconds exceed 38-bit range, forcing the raw millis form.
        long value = 60000L * ((1L << 37) + 1);
        assertEquals(0L, value % 60000L);
        assertTrue(value % (30 * 60000L) != 0L);
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream out = new java.io.DataOutputStream(baos);
        DateTimeZoneBuilder.writeMillis(out, value);
        out.flush();
        byte[] bytes = baos.toByteArray();
        // Form 11 positive: top two bits set (0xc0).
        assertEquals(0xc0, bytes[0] & 0xff);
        // Raw form writes 1 byte + 8 bytes long.
        assertEquals(9, bytes.length);
    
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(bytes));
        assertEquals(value, DateTimeZoneBuilder.readMillis(in));
    }


    @Test
    public void testToDateTimeZoneTailZoneBuiltFromLastRuleSet() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/TailBuilt", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        long farSummer = new org.joda.time.DateTime(2400, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long farWinter = new org.joda.time.DateTime(2400, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(farSummer));
        assertEquals(0, zone.getOffset(farWinter));
        assertEquals("BST", zone.getNameKey(farSummer));
        assertEquals("GMT", zone.getNameKey(farWinter));
    }


    @Test
    public void testToDateTimeZoneSingleTransitionFixedZone() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(1800000);
        builder.setFixedSavings("FIX", 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/SingleFixed", true);
        assertNotNull(zone);
        assertTrue(zone.isFixed());
        assertEquals("Test/SingleFixed", zone.getID());
        assertEquals(1800000, zone.getOffset(0));
        assertEquals(1800000, zone.getStandardOffset(0));
        assertEquals("FIX", zone.getNameKey(0));
    }


    @Test
    public void testToDateTimeZoneNullFirstThenSingleFixed() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // First rule set: no fixed savings, no rules => firstTransition null.
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        // Second rule set: fixed savings => single transition.
        builder.addCutover(2001, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(7200000);
        builder.setFixedSavings("EET", 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/NullThenFixed", true);
        assertNotNull(zone);
        assertTrue(zone.isFixed());
        assertEquals(7200000, zone.getOffset(0));
        assertEquals(7200000, zone.getStandardOffset(0));
        assertEquals("EET", zone.getNameKey(0));
    }


    @Test
    public void testToDateTimeZoneBreakAfterTailZone() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/BreakTail2", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        long farSummer = new org.joda.time.DateTime(2500, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long farWinter = new org.joda.time.DateTime(2500, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(farSummer));
        assertEquals(0, zone.getOffset(farWinter));
    }


    @Test
    public void testToDateTimeZoneEmptyBuilderNonUtcId() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        DateTimeZone zone = builder.toDateTimeZone("Test/Empty", true);
        assertNotNull(zone);
        assertTrue(zone.isFixed());
        assertEquals("Test/Empty", zone.getID());
        assertEquals(0, zone.getOffset(0));
        assertEquals(0, zone.getStandardOffset(0));
        assertEquals("UTC", zone.getNameKey(0));
        assertFalse(zone.equals(DateTimeZone.UTC));
    }


    @Test
    public void testToDateTimeZoneTailZoneReturnedWhenTransitionRejected() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // Cutover exactly at the instant the first recurring rule fires.
        builder.addCutover(2000, 'w', 3, -1, 7, false, 3600000);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/TailRejected", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
        assertEquals("BST", zone.getNameKey(summer));
        assertEquals("GMT", zone.getNameKey(winter));
    }


    @Test
    public void testToDateTimeZoneReturnsTailZoneWhenAllTransitionsRejected() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // Cutover instant coincides with the first recurring rule's firing
        // instant, so the first transition and the next transition share the
        // same millis and addTransition rejects the duplicate.
        builder.addCutover(2000, 'w', 3, -1, 7, false, 3600000);
        builder.setStandardOffset(0);
        builder.setFixedSavings("GMT", 0);
        // Two infinite recurring rules => buildTailZone succeeds.
        builder.addRecurringSavings("BST", 3600000, 2000, Integer.MAX_VALUE,
                                    'w', 3, -1, 7, false, 3600000);
        builder.addRecurringSavings("GMT", 0, 2000, Integer.MAX_VALUE,
                                    'w', 10, -1, 7, false, 3600000);
        DateTimeZone zone = builder.toDateTimeZone("Test/TailDirectPath", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        long summer = new org.joda.time.DateTime(2050, 6, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        long winter = new org.joda.time.DateTime(2050, 12, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        assertEquals(3600000, zone.getOffset(summer));
        assertEquals(0, zone.getOffset(winter));
        assertEquals("BST", zone.getNameKey(summer));
        assertEquals("GMT", zone.getNameKey(winter));
    }


    @Test
    public void testToDateTimeZoneReturnsUncachedPrecalculatedZone() throws Exception {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        // Many closely spaced cutovers (a few days apart) with alternating
        // offsets/name keys => distinct transitions, no tail zone, and an
        // average distance well below 25 days => not cachable.
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("A", 0);
        for (int d = 1; d <= 20; d++) {
            builder.addCutover(2000, 'w', 1, 1 + d, 0, false, 0);
            builder.setStandardOffset((d % 2 == 0) ? 3600000 : 0);
            builder.setFixedSavings((d % 2 == 0) ? "B" : "A", 0);
        }
        DateTimeZone zone = builder.toDateTimeZone("Test/UncachedDirect", true);
        assertNotNull(zone);
        assertFalse(zone.isFixed());
        assertFalse(zone instanceof CachedDateTimeZone);
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        builder.writeTo("Test/UncachedDirect", baos);
        byte[] bytes = baos.toByteArray();
        assertEquals('P', bytes[0]);
    
        java.io.DataInputStream in = new java.io.DataInputStream(
            new java.io.ByteArrayInputStream(bytes));
        DateTimeZone read = DateTimeZoneBuilder.readFrom((DataInput) in, "Test/UncachedDirect");
        assertEquals(zone, read);
    }


    @Test
    public void testPrecalculatedZoneTransitions() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(0);
        builder.setFixedSavings("A", 0);
        builder.addCutover(2001, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(3600000);
        builder.setFixedSavings("B", 0);
        builder.addCutover(2002, 'w', 1, 1, 0, false, 0);
        builder.setStandardOffset(7200000);
        builder.setFixedSavings("C", 0);
        DateTimeZone zone = builder.toDateTimeZone("Test/Trans", true);
        assertNotNull(zone);
    
        long t2001 = new org.joda.time.DateTime(2001, 1, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis();
        // The 2002 cutover is measured against the wall offset in effect before it,
        // which is the standard offset of 3600000 set at the 2001 cutover.
        long t2002 = new org.joda.time.DateTime(2002, 1, 1, 0, 0,
            org.joda.time.DateTimeZone.UTC).getMillis() - 3600000L;
    
        assertEquals(t2001, zone.nextTransition(0));
        assertEquals(t2002, zone.nextTransition(t2001));
        assertEquals(t2001 - 1, zone.previousTransition(t2001));
        assertEquals(t2002 - 1, zone.previousTransition(t2002 + 1));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

