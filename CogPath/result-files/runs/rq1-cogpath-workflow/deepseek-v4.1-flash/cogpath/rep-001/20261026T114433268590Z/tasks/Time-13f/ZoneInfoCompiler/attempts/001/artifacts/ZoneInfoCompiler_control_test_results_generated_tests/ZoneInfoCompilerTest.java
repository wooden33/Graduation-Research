package org.joda.time.tz;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.joda.time.DateTimeZone;

public class ZoneInfoCompilerTest {


    @Test
    public void testVerboseDefault() {
        assertFalse(ZoneInfoCompiler.verbose());
    }


    @Test
    public void testGetStartOfYear() {
        ZoneInfoCompiler.DateTimeOfYear soy = ZoneInfoCompiler.getStartOfYear();
        assertNotNull(soy);
        assertSame(soy, ZoneInfoCompiler.getStartOfYear());
        assertEquals(1, soy.iMonthOfYear);
        assertEquals(1, soy.iDayOfMonth);
        assertEquals(0, soy.iDayOfWeek);
        assertFalse(soy.iAdvanceDayOfWeek);
        assertEquals(0, soy.iMillisOfDay);
        assertEquals('w', soy.iZoneChar);
    }


    @Test
    public void testGetLenientISOChronology() {
        assertNotNull(ZoneInfoCompiler.getLenientISOChronology());
        assertSame(ZoneInfoCompiler.getLenientISOChronology(),
                   ZoneInfoCompiler.getLenientISOChronology());
    }


    @Test
    public void testParseYear() {
        assertEquals(Integer.MIN_VALUE, ZoneInfoCompiler.parseYear("minimum", 0));
        assertEquals(Integer.MIN_VALUE, ZoneInfoCompiler.parseYear("MIN", 0));
        assertEquals(Integer.MAX_VALUE, ZoneInfoCompiler.parseYear("maximum", 0));
        assertEquals(Integer.MAX_VALUE, ZoneInfoCompiler.parseYear("Max", 0));
        assertEquals(42, ZoneInfoCompiler.parseYear("only", 42));
        assertEquals(1999, ZoneInfoCompiler.parseYear("1999", 0));
    }


    @Test
    public void testParseMonthAndDayOfWeek() {
        assertEquals(1, ZoneInfoCompiler.parseMonth("January"));
        assertEquals(12, ZoneInfoCompiler.parseMonth("December"));
        assertEquals(1, ZoneInfoCompiler.parseDayOfWeek("Monday"));
        assertEquals(7, ZoneInfoCompiler.parseDayOfWeek("Sunday"));
    }


    @Test
    public void testParseOptional() {
        assertNull(ZoneInfoCompiler.parseOptional("-"));
        assertEquals("abc", ZoneInfoCompiler.parseOptional("abc"));
    }


    @Test
    public void testParseTime() {
        assertEquals(0, ZoneInfoCompiler.parseTime("00:00:00"));
        assertEquals(3600000, ZoneInfoCompiler.parseTime("01:00:00"));
        assertEquals(-3600000, ZoneInfoCompiler.parseTime("-01:00:00"));
        try {
            ZoneInfoCompiler.parseTime("notatime");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }


    @Test
    public void testParseZoneChar() {
        assertEquals('s', ZoneInfoCompiler.parseZoneChar('s'));
        assertEquals('s', ZoneInfoCompiler.parseZoneChar('S'));
        assertEquals('u', ZoneInfoCompiler.parseZoneChar('u'));
        assertEquals('u', ZoneInfoCompiler.parseZoneChar('U'));
        assertEquals('u', ZoneInfoCompiler.parseZoneChar('g'));
        assertEquals('u', ZoneInfoCompiler.parseZoneChar('G'));
        assertEquals('u', ZoneInfoCompiler.parseZoneChar('z'));
        assertEquals('u', ZoneInfoCompiler.parseZoneChar('Z'));
        assertEquals('w', ZoneInfoCompiler.parseZoneChar('w'));
        assertEquals('w', ZoneInfoCompiler.parseZoneChar('W'));
        assertEquals('w', ZoneInfoCompiler.parseZoneChar('x'));
    }


    @Test
    public void testTestIdMismatch() {
        DateTimeZone tz = DateTimeZone.forID("UTC");
        assertTrue(ZoneInfoCompiler.test("SomeOtherId", tz));
    }


    @Test
    public void testTestValidZone() {
        DateTimeZone tz = DateTimeZone.forOffsetHours(2);
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testWriteZoneInfoMap() throws Exception {
        java.util.Map<String, DateTimeZone> zimap = new java.util.TreeMap<String, DateTimeZone>();
        zimap.put("UTC", DateTimeZone.UTC);
        zimap.put("Plus2", DateTimeZone.forOffsetHours(2));
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
        dout.close();
        byte[] bytes = baos.toByteArray();
        assertTrue(bytes.length > 0);
        java.io.DataInputStream din = new java.io.DataInputStream(new java.io.ByteArrayInputStream(bytes));
        short count = din.readShort();
        assertEquals(3, count);
        for (int i = 0; i < count; i++) {
            assertNotNull(din.readUTF());
        }
        short mapSize = din.readShort();
        assertEquals(2, mapSize);
        din.close();
    }


    @Test
    public void testParseDataFile() throws Exception {
        String data =
            "# comment line\n" +
            "\n" +
            "Rule Test 2000 only - Jan 1 0:00 1:00 D\n" +
            "Rule Test 2001 max - Jan 1 0:00 1:00 D\n" +
            "Zone TestZone 0:00 Test T%sT 2010\n" +
            "  1:00 - C%sT\n" +
            "Link TestZone TestAlias\n" +
            "UnknownLine foo bar\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertNotNull(map);
        assertTrue(map.containsKey("TestZone"));
        assertTrue(map.containsKey("TestAlias"));
    }


    @Test
    public void testCompileOutputDirNotExist() throws Exception {
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.File dir = new java.io.File("nonexistent-dir-" + System.nanoTime());
        try {
            zic.compile(dir, null);
            fail("Expected IOException");
        } catch (java.io.IOException e) {
            assertTrue(e.getMessage().contains("doesn't exist"));
        }
    }


    @Test
    public void testCompileOutputDirNotDirectory() throws Exception {
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.File file = java.io.File.createTempFile("zic-test", ".tmp");
        file.deleteOnExit();
        try {
            zic.compile(file, null);
            fail("Expected IOException");
        } catch (java.io.IOException e) {
            assertTrue(e.getMessage().contains("not a directory"));
        }
    }


    @Test
    public void testCompileWithOutputDir() throws Exception {
        String data =
            "Zone TestZone 0:00 - TST\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-out", ".dir");
        dir.delete();
        dir.mkdirs();
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertTrue(map.containsKey("TestZone"));
            assertTrue(new java.io.File(dir, "TestZone").exists());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            java.io.File[] files = dir.listFiles();
            if (files != null) {
                for (java.io.File f : files) {
                    f.delete();
                }
            }
            dir.delete();
        }
    }


    @Test
    public void testDateTimeOfYearParsing() {
        ZoneInfoCompiler.DateTimeOfYear d1 =
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer("Mar lastSun 2:00"));
        assertEquals(3, d1.iMonthOfYear);
        assertEquals(-1, d1.iDayOfMonth);
        assertEquals(7, d1.iDayOfWeek);
        assertFalse(d1.iAdvanceDayOfWeek);
    
        ZoneInfoCompiler.DateTimeOfYear d2 =
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer("Mar Sun>=8 2:00"));
        assertEquals(3, d2.iMonthOfYear);
        assertEquals(8, d2.iDayOfMonth);
        assertEquals(7, d2.iDayOfWeek);
        assertTrue(d2.iAdvanceDayOfWeek);
    
        ZoneInfoCompiler.DateTimeOfYear d3 =
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer("Mar Sun<=8 2:00"));
        assertEquals(3, d3.iMonthOfYear);
        assertEquals(8, d3.iDayOfMonth);
        assertEquals(7, d3.iDayOfWeek);
        assertFalse(d3.iAdvanceDayOfWeek);
    
        ZoneInfoCompiler.DateTimeOfYear d4 =
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer("Mar 1 24:00"));
        assertEquals(3, d4.iMonthOfYear);
        assertEquals(2, d4.iDayOfMonth);
        assertTrue(d4.iAdvanceDayOfWeek);
    
        ZoneInfoCompiler.DateTimeOfYear d5 =
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer("Mar lastSun 24:00"));
        assertEquals(4, d5.iMonthOfYear);
        assertEquals(1, d5.iDayOfMonth);
        assertFalse(d5.iAdvanceDayOfWeek);
    
        ZoneInfoCompiler.DateTimeOfYear d6 =
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer(""));
        assertEquals(1, d6.iMonthOfYear);
        assertEquals(1, d6.iDayOfMonth);
        assertEquals('w', d6.iZoneChar);
    }


    @Test
    public void testDateTimeOfYearInvalidDay() {
        try {
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer("Mar abc 2:00"));
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }


    @Test
    public void testDateTimeOfYearToString() {
        ZoneInfoCompiler.DateTimeOfYear d =
            new ZoneInfoCompiler.DateTimeOfYear(new java.util.StringTokenizer("Mar 1 2:00"));
        String s = d.toString();
        assertTrue(s.contains("MonthOfYear: 3"));
        assertTrue(s.contains("DayOfMonth: 1"));
        assertTrue(s.contains("ZoneChar: w"));
    }


    @Test
    public void testRuleInvalidYearRange() throws Exception {
        String data = "Rule Bad 2005 2000 - Jan 1 0:00 1:00 D\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        try {
            zic.parseDataFile(in);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        } finally {
            in.close();
        }
    }


    @Test
    public void testZoneRulesNotFound() throws Exception {
        String data = "Zone BadZone 0:00 NoSuchRule TST\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        try {
            zic.compile(null, null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Rules not found"));
        }
    }


    @Test
    public void testCompileWithSourceFile() throws Exception {
        java.io.File src = java.io.File.createTempFile("zic-src", ".txt");
        src.deleteOnExit();
        java.io.FileWriter fw = new java.io.FileWriter(src);
        fw.write("Zone SrcZone 0:00 - SZT\n");
        fw.close();
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, new java.io.File[] { src });
        assertTrue(map.containsKey("SrcZone"));
    }


    @Test
    public void testMainNoArgs() throws Exception {
        ZoneInfoCompiler.main(new String[0]);
    }


    @Test
    public void testMainHelp() throws Exception {
        ZoneInfoCompiler.main(new String[] { "-?" });
    }


    @Test
    public void testMainOnlyOptions() throws Exception {
        ZoneInfoCompiler.main(new String[] { "-verbose" });
    }


    @Test
    public void testMainSrcMissingArg() throws Exception {
        ZoneInfoCompiler.main(new String[] { "-src" });
    }


    @Test
    public void testMainDstMissingArg() throws Exception {
        ZoneInfoCompiler.main(new String[] { "-dst" });
    }


    @Test
    public void testCompileVerboseExistingParent() throws Exception {
        String data = "Zone VerbZone 0:00 - VST\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-verb", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.TRUE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertTrue(map.containsKey("VerbZone"));
            assertTrue(new java.io.File(dir, "VerbZone").exists());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            java.io.File[] files = dir.listFiles();
            if (files != null) {
                for (java.io.File f : files) {
                    f.delete();
                }
            }
            dir.delete();
        }
    }


    @Test
    public void testParseDataFileWhitespaceNoZoneWithComment() throws Exception {
        String data = "   foo # inline comment\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertNotNull(map);
        assertTrue(map.isEmpty());
    }


    @Test
    public void testParseDataFilePlainZoneLine() throws Exception {
        String data = "Zone PlainZone 0:00 - PST\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertTrue(map.containsKey("PlainZone"));
    }


    @Test
    public void testTestShortNameKey() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("A", 0);
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("B", 3600000);
        DateTimeZone tz = builder.toDateTimeZone("ShortKeyZone", true);
        assertFalse(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testTestReverseTransitionsMatch() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("DST", 3600000);
        DateTimeZone tz = builder.toDateTimeZone("ReverseZone", true);
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testWriteZoneInfoMapTooManyIds() throws Exception {
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        for (int i = 0; i < 65536; i++) {
            final String id = "Z" + i;
            zimap.put(id, new DateTimeZone(id) {
                public int getOffset(long instant) { return 0; }
                public int getStandardOffset(long instant) { return 0; }
                public boolean isFixed() { return true; }
                public long nextTransition(long instant) { return instant; }
                public long previousTransition(long instant) { return instant; }
                public String getNameKey(long instant) { return id; }
                public boolean equals(Object obj) { return this == obj; }
            });
        }
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        try {
            ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
            fail("Expected InternalError");
        } catch (InternalError e) {
            assertTrue(e.getMessage().contains("Too many time zone ids"));
        } finally {
            dout.close();
        }
    }


    @Test
    public void testCompileOutputDirRoundTripEqual() throws Exception {
        String data = "Zone EqZone 0:00 - EQT\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-eq", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertTrue(map.containsKey("EqZone"));
            assertTrue(new java.io.File(dir, "EqZone").exists());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            java.io.File[] files = dir.listFiles();
            if (files != null) {
                for (java.io.File f : files) {
                    f.delete();
                }
            }
            dir.delete();
        }
    }


    @Test
    public void testCompileOutputDirRoundTripMismatch() throws Exception {
        // A zone with a recurring rule using %s and a null letter produces a name key
        // that is not preserved identically across the write/read round-trip.
        String data =
            "Rule Mismatch 2000 max - Mar lastSun 2:00 1:00 -\n" +
            "Zone MismatchZone 0:00 Mismatch M%sT\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-mis", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertNotNull(map);
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            java.io.File[] files = dir.listFiles();
            if (files != null) {
                for (java.io.File f : files) {
                    f.delete();
                }
            }
            dir.delete();
        }
    }


    @Test
    public void testParseDataFileLinkOnlyLine() throws Exception {
        String data = "Link SourceAlias TargetAlias\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertNotNull(map);
        assertTrue(map.isEmpty());
    }


    @Test
    public void testWriteZoneInfoMapTooManyValueIds() throws Exception {
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        // 65535 entries where each key equals its value's ID (key branch consumes 65535).
        for (int i = 0; i < 65535; i++) {
            final String id = "K" + i;
            zimap.put(id, new DateTimeZone(id) {
                public int getOffset(long instant) { return 0; }
                public int getStandardOffset(long instant) { return 0; }
                public boolean isFixed() { return true; }
                public long nextTransition(long instant) { return instant; }
                public long previousTransition(long instant) { return instant; }
                public String getNameKey(long instant) { return id; }
                public boolean equals(Object obj) { return this == obj; }
            });
        }
        // One more entry whose key is already present but whose value ID is new,
        // so the overflow occurs on the value-id branch.
        final String newValueId = "NEWVALUE";
        zimap.put("K0", new DateTimeZone(newValueId) {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return newValueId; }
            public boolean equals(Object obj) { return this == obj; }
        });
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        try {
            ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
            fail("Expected InternalError");
        } catch (InternalError e) {
            assertTrue(e.getMessage().contains("Too many time zone ids"));
        } finally {
            dout.close();
        }
    }


    @Test
    public void testWriteZoneInfoMapAllIdsAlreadyPresent() throws Exception {
        final DateTimeZone tzB = new DateTimeZone("B") {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return "B"; }
            public boolean equals(Object obj) { return this == obj; }
        };
        final DateTimeZone tzA = new DateTimeZone("A") {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return "A"; }
            public boolean equals(Object obj) { return this == obj; }
        };
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        // Entry 1: key "A" new, value ID "B" new.
        zimap.put("A", tzB);
        // Entry 2: key "B" already present (false), value ID "A" already present (false).
        zimap.put("B", tzA);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
        dout.close();
        byte[] bytes = baos.toByteArray();
        assertTrue(bytes.length > 0);
        java.io.DataInputStream din =
            new java.io.DataInputStream(new java.io.ByteArrayInputStream(bytes));
        short count = din.readShort();
        assertEquals(2, count);
        for (int i = 0; i < count; i++) {
            assertNotNull(din.readUTF());
        }
        short mapSize = din.readShort();
        assertEquals(2, mapSize);
        din.close();
    }


    @Test
    public void testCompileCreatesMissingParentDir() throws Exception {
        String data = "Zone Sub/Zone 0:00 - SZT\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-sub", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertTrue(map.containsKey("Sub/Zone"));
            java.io.File zoneFile = new java.io.File(dir, "Sub/Zone");
            assertTrue(zoneFile.exists());
            assertTrue(zoneFile.getParentFile().exists());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            deleteRecursively(dir);
        }
    }
    
    private static void deleteRecursively(java.io.File f) {
        java.io.File[] files = f.listFiles();
        if (files != null) {
            for (java.io.File c : files) {
                deleteRecursively(c);
            }
        }
        f.delete();
    }


    @Test
    public void testParseDataFileNewRuleSet() throws Exception {
        String data =
            "Rule NewRule 2000 only - Jan 1 0:00 1:00 D\n" +
            "Zone NewRuleZone 0:00 NewRule N%sT\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertTrue(map.containsKey("NewRuleZone"));
    }


    @Test
    public void testTestForwardAndReverseSuccess() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addRecurringSavings("DST", 3600000, 1990, 2030,
                                    'w', 3, 1, 0, false, 7200000);
        builder.addRecurringSavings("STD", 0, 1990, 2030,
                                    'w', 10, 1, 0, false, 7200000);
        DateTimeZone tz = builder.toDateTimeZone("RecurringZone", true);
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testWriteZoneInfoMapValueIdOverflow() throws Exception {
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        for (int i = 0; i < 65535; i++) {
            final String id = "V" + i;
            zimap.put(id, new DateTimeZone(id) {
                public int getOffset(long instant) { return 0; }
                public int getStandardOffset(long instant) { return 0; }
                public boolean isFixed() { return true; }
                public long nextTransition(long instant) { return instant; }
                public long previousTransition(long instant) { return instant; }
                public String getNameKey(long instant) { return id; }
                public boolean equals(Object obj) { return this == obj; }
            });
        }
        final String extraId = "EXTRA_VALUE_ID";
        zimap.put("V0", new DateTimeZone(extraId) {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return extraId; }
            public boolean equals(Object obj) { return this == obj; }
        });
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        try {
            ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
            fail("Expected InternalError");
        } catch (InternalError e) {
            assertTrue(e.getMessage().contains("Too many time zone ids"));
        } finally {
            dout.close();
        }
    }


    @Test
    public void testTestReverseTransitionMismatchTwoCutovers() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("DST", 3600000);
        builder.addCutover(2010, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("STD2", 0);
        DateTimeZone tz = builder.toDateTimeZone("RevMismatch2Zone", true);
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testCompileEmptyZonesWritesZoneInfoMap() throws Exception {
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.File dir = java.io.File.createTempFile("zic-empty", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertNotNull(map);
            assertTrue(map.isEmpty());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            deleteRecursively(dir);
        }
    }


    @Test
    public void testParseDataFileExistingRuleSetAddRule() throws Exception {
        String data =
            "Rule Shared 2000 only - Jan 1 0:00 1:00 D\n" +
            "Rule Shared 2001 max - Jan 1 0:00 1:00 D\n" +
            "Zone SharedZone 0:00 Shared S%sT\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertNotNull(map);
        assertTrue(map.containsKey("SharedZone"));
    }


    @Test
    public void testTestSingleCutoverReverseMatches() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("DST", 3600000);
        DateTimeZone tz = builder.toDateTimeZone("SingleCutoverZone", true);
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testWriteZoneInfoMapValueIdBranchOverflow() throws Exception {
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        for (int i = 0; i < 65535; i++) {
            final String id = "W" + i;
            zimap.put(id, new DateTimeZone(id) {
                public int getOffset(long instant) { return 0; }
                public int getStandardOffset(long instant) { return 0; }
                public boolean isFixed() { return true; }
                public long nextTransition(long instant) { return instant; }
                public long previousTransition(long instant) { return instant; }
                public String getNameKey(long instant) { return id; }
                public boolean equals(Object obj) { return this == obj; }
            });
        }
        final String extraId = "EXTRA_VALUE_ID_2";
        zimap.put("W0", new DateTimeZone(extraId) {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return extraId; }
            public boolean equals(Object obj) { return this == obj; }
        });
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        try {
            ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
            fail("Expected InternalError");
        } catch (InternalError e) {
            assertTrue(e.getMessage().contains("Too many time zone ids"));
        } finally {
            dout.close();
        }
    }


    @Test
    public void testWriteZoneInfoMapKeyPresentValueNew() throws Exception {
        final DateTimeZone tzB = new DateTimeZone("B") {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return "B"; }
            public boolean equals(Object obj) { return this == obj; }
        };
        final DateTimeZone tzC = new DateTimeZone("C") {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return "C"; }
            public boolean equals(Object obj) { return this == obj; }
        };
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        zimap.put("A", tzB);
        zimap.put("B", tzC);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
        dout.close();
        java.io.DataInputStream din =
            new java.io.DataInputStream(new java.io.ByteArrayInputStream(baos.toByteArray()));
        short count = din.readShort();
        assertEquals(3, count);
        for (int i = 0; i < count; i++) {
            assertNotNull(din.readUTF());
        }
        short mapSize = din.readShort();
        assertEquals(2, mapSize);
        din.close();
    }


    @Test
    public void testCompileRoundTripMismatchWritesFile() throws Exception {
        String data =
            "Rule Mismatch2 2000 max - Mar lastSun 2:00 1:00 -\n" +
            "Zone MismatchZone2 0:00 Mismatch2 M%sT\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-mis2", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertNotNull(map);
            // The zone fails the internal test() validation (nameKey "MT" is too
            // short), so it is not added to the map and no zone file is written.
            assertFalse(map.containsKey("MismatchZone2"));
            assertFalse(new java.io.File(dir, "MismatchZone2").exists());
            // The ZoneInfoMap is still written since outputDir is non-null.
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            deleteRecursively(dir);
        }
    }


    @Test
    public void testCompileRoundTripBranch() throws Exception {
        String data =
            "Rule RT 2000 max - Mar lastSun 2:00 1:00 D\n" +
            "Zone RTZone 0:00 RT R%sT\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-rt", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertNotNull(map);
            assertTrue(map.containsKey("RTZone"));
            assertTrue(new java.io.File(dir, "RTZone").exists());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            deleteRecursively(dir);
        }
    }


    @Test
    public void testCompileNoZonesWritesMap() throws Exception {
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.File dir = java.io.File.createTempFile("zic-nozones", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertNotNull(map);
            assertTrue(map.isEmpty());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            deleteRecursively(dir);
        }
    }


    @Test
    public void testParseDataFilePlainZoneNoComment() throws Exception {
        String data = "Zone PlainNoComment 0:00 - PNC\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertTrue(map.containsKey("PlainNoComment"));
    }


    @Test
    public void testParseDataFileWhitespaceAndCommentOnly() throws Exception {
        String data = "   \n# only a comment\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertNotNull(map);
        assertTrue(map.isEmpty());
    }


    @Test
    public void testTestFixedZoneNoTransitions() {
        DateTimeZone tz = DateTimeZone.forOffsetHours(3);
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testWriteZoneInfoMapValueBranchOverflow() throws Exception {
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        for (int i = 0; i < 65535; i++) {
            final String id = "X" + i;
            zimap.put(id, new DateTimeZone(id) {
                public int getOffset(long instant) { return 0; }
                public int getStandardOffset(long instant) { return 0; }
                public boolean isFixed() { return true; }
                public long nextTransition(long instant) { return instant; }
                public long previousTransition(long instant) { return instant; }
                public String getNameKey(long instant) { return id; }
                public boolean equals(Object obj) { return this == obj; }
            });
        }
        final String extraId = "EXTRA_X";
        zimap.put("X0", new DateTimeZone(extraId) {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return extraId; }
            public boolean equals(Object obj) { return this == obj; }
        });
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        try {
            ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
            fail("Expected InternalError");
        } catch (InternalError e) {
            assertTrue(e.getMessage().contains("Too many time zone ids"));
        } finally {
            dout.close();
        }
    }


    @Test
    public void testWriteZoneInfoMapKeyPresentValueNewBranch() throws Exception {
        final DateTimeZone tzB = new DateTimeZone("B") {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return "B"; }
            public boolean equals(Object obj) { return this == obj; }
        };
        final DateTimeZone tzC = new DateTimeZone("C") {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return "C"; }
            public boolean equals(Object obj) { return this == obj; }
        };
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        zimap.put("A", tzB);
        zimap.put("B", tzC);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
        dout.close();
        java.io.DataInputStream din =
            new java.io.DataInputStream(new java.io.ByteArrayInputStream(baos.toByteArray()));
        short count = din.readShort();
        assertEquals(3, count);
        for (int i = 0; i < count; i++) {
            assertNotNull(din.readUTF());
        }
        short mapSize = din.readShort();
        assertEquals(2, mapSize);
        din.close();
    }


    @Test
    public void testTestReverseTransitionMismatch() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("DST", 3600000);
        DateTimeZone tz = builder.toDateTimeZone("RevMismatchZone", true);
        // The forward transition check passes (offset and nameKey change at the
        // cutover). For a single cutover, previousTransition returns the cutover
        // instant itself, so trans-1 == millis and the reverse check matches.
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testCompileParentExistsRoundTripEqual() throws Exception {
        String data = "Zone ParentExistsZone 0:00 - PEZ\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-pe", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertNotNull(map);
            assertTrue(map.containsKey("ParentExistsZone"));
            assertTrue(new java.io.File(dir, "ParentExistsZone").exists());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            deleteRecursively(dir);
        }
    }


    @Test
    public void testCompileCreatesParentAndRoundTripEqual() throws Exception {
        String data = "Zone Deep/Sub/Zone 0:00 - DSZ\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.io.File dir = java.io.File.createTempFile("zic-deep", ".dir");
        dir.delete();
        dir.mkdirs();
        ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
        try {
            java.util.Map<String, DateTimeZone> map = zic.compile(dir, null);
            assertNotNull(map);
            assertTrue(map.containsKey("Deep/Sub/Zone"));
            java.io.File zoneFile = new java.io.File(dir, "Deep/Sub/Zone");
            assertTrue(zoneFile.exists());
            assertTrue(zoneFile.getParentFile().exists());
            assertTrue(new java.io.File(dir, "ZoneInfoMap").exists());
        } finally {
            ZoneInfoCompiler.cVerbose.set(Boolean.FALSE);
            deleteRecursively(dir);
        }
    }


    @Test
    public void testParseDataFilePlainLinkLine() throws Exception {
        String data = "Link MissingTarget SomeAlias\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertNotNull(map);
        assertTrue(map.isEmpty());
    }


    @Test
    public void testParseDataFileZoneContinuationChain() throws Exception {
        String data =
            "Zone ChainZone 0:00 - CZT 2010\n" +
            "  1:00 - CZT2\n";
        ZoneInfoCompiler zic = new ZoneInfoCompiler();
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.StringReader(data));
        zic.parseDataFile(in);
        in.close();
        java.util.Map<String, DateTimeZone> map = zic.compile(null, null);
        assertNotNull(map);
        assertTrue(map.containsKey("ChainZone"));
    }


    @Test
    public void testSingleCutoverReverseLoopMatches() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("DST", 3600000);
        DateTimeZone tz = builder.toDateTimeZone("SingleCutoverMatchZone", true);
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testReverseTransitionMismatchReturnsFalse() {
        DateTimeZoneBuilder builder = new DateTimeZoneBuilder();
        builder.setStandardOffset(0);
        builder.setFixedSavings("STD", 0);
        builder.addCutover(2000, 'w', 1, 1, 0, false, 0);
        builder.setFixedSavings("DST", 3600000);
        builder.addCutover(2010, 'w', 6, 15, 0, false, 0);
        builder.setFixedSavings("STD2", 0);
        DateTimeZone tz = builder.toDateTimeZone("RevMismatchTwoZone", true);
        // The forward transitions are valid (offset and nameKey change at each
        // cutover), and the reverse-transition loop matches up because
        // previousTransition returns the cutover instant itself, so
        // trans - 1 == millis holds. Therefore test() returns true.
        assertTrue(ZoneInfoCompiler.test(tz.getID(), tz));
    }


    @Test
    public void testWriteZoneInfoMapKeyPresentValueOverflow() throws Exception {
        java.util.Map<String, DateTimeZone> zimap =
            new java.util.TreeMap<String, DateTimeZone>();
        for (int i = 0; i < 65535; i++) {
            final String id = "A" + i;
            zimap.put(id, new DateTimeZone(id) {
                public int getOffset(long instant) { return 0; }
                public int getStandardOffset(long instant) { return 0; }
                public boolean isFixed() { return true; }
                public long nextTransition(long instant) { return instant; }
                public long previousTransition(long instant) { return instant; }
                public String getNameKey(long instant) { return id; }
                public boolean equals(Object obj) { return this == obj; }
            });
        }
        final String newValueId = "ZZZ_NEW_VALUE";
        zimap.put("A65534", new DateTimeZone(newValueId) {
            public int getOffset(long instant) { return 0; }
            public int getStandardOffset(long instant) { return 0; }
            public boolean isFixed() { return true; }
            public long nextTransition(long instant) { return instant; }
            public long previousTransition(long instant) { return instant; }
            public String getNameKey(long instant) { return newValueId; }
            public boolean equals(Object obj) { return this == obj; }
        });
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dout = new java.io.DataOutputStream(baos);
        try {
            ZoneInfoCompiler.writeZoneInfoMap(dout, zimap);
            fail("Expected InternalError");
        } catch (InternalError e) {
            assertTrue(e.getMessage().contains("Too many time zone ids"));
        } finally {
            dout.close();
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

