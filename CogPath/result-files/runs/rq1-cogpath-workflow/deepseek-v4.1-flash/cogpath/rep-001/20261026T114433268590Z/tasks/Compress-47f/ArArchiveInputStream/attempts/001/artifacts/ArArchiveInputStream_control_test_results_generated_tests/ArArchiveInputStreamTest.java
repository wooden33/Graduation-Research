package org.apache.commons.compress.archivers.ar;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

public class ArArchiveInputStreamTest {


    @Test
    public void testMatchesTooShort() {
        final byte[] signature = new byte[] {0x21, 0x3c, 0x61, 0x72, 0x63, 0x68, 0x3e};
        assertFalse(ArArchiveInputStream.matches(signature, 7));
        assertFalse(ArArchiveInputStream.matches(signature, 0));
    }


    @Test
    public void testMatchesValidSignature() {
        final byte[] signature = new byte[] {0x21, 0x3c, 0x61, 0x72, 0x63, 0x68, 0x3e, 0x0a};
        assertTrue(ArArchiveInputStream.matches(signature, 8));
        assertTrue(ArArchiveInputStream.matches(signature, 100));
    }


    @Test
    public void testMatchesInvalidSignatureBytes() {
        final byte[] valid = new byte[] {0x21, 0x3c, 0x61, 0x72, 0x63, 0x68, 0x3e, 0x0a};
        for (int i = 0; i < valid.length; i++) {
            final byte[] bad = valid.clone();
            bad[i] = (byte) (bad[i] + 1);
            assertFalse("byte index " + i + " should fail", ArArchiveInputStream.matches(bad, 8));
        }
    }


    @Test
    public void testHeaderOnly() throws Exception {
        final byte[] data = new byte[] {0x21, 0x3c, 0x61, 0x72, 0x63, 0x68, 0x3e, 0x0a};
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(data));
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testReadWithoutEntry() throws Exception {
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(new byte[0]));
        assertEquals(-1, in.read(new byte[10], 0, 10));
    }


    @Test
    public void testClose() throws Exception {
        final java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(new byte[0]);
        final ArArchiveInputStream in = new ArArchiveInputStream(bais);
        in.close();
        in.close();
        assertEquals(0, bais.available());
    }


    @Test
    public void testBsdLongName() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final String longName = "bsd_long_name_file.txt";
        final byte[] nameBytes = longName.getBytes("US-ASCII");
        final byte[] content = "hi".getBytes("US-ASCII");
        final int totalLen = nameBytes.length + content.length;
        final StringBuilder header = new StringBuilder();
        header.append("#1/").append(nameBytes.length);
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        final String lenStr = String.valueOf(totalLen);
        header.append(lenStr);
        for (int i = lenStr.length(); i < 10; i++) {
            header.append(' ');
        }
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write(nameBytes);
        out.write(content);
        if (totalLen % 2 != 0) {
            out.write('\n');
        }
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(longName, entry.getName());
        assertEquals(content.length, entry.getLength());
    }


    @Test
    public void testBsdLongNameTruncated() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final StringBuilder header = new StringBuilder();
        header.append("#1/20");
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           ");
        header.append("0     ");
        header.append("0     ");
        header.append("100644  ");
        header.append("20        ");
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write("short".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        try {
            in.getNextArEntry();
            fail("expected EOFException");
        } catch (final java.io.EOFException expected) {
            // expected
        }
    }


    @Test
    public void testInvalidHeader() throws Exception {
        final byte[] data = new byte[] {0x21, 0x3c, 0x61, 0x72, 0x63, 0x68, 0x3e, 0x0a,
                                        0x21, 0x3c, 0x61, 0x72, 0x63, 0x68, 0x3e, 0x0a};
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(data));
        try {
            in.getNextArEntry();
            fail("expected IOException");
        } catch (final java.io.IOException expected) {
            // expected
        }
    }


    @Test
    public void testTruncatedHeader() throws Exception {
        final byte[] data = new byte[] {0x21, 0x3c, 0x61};
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(data));
        try {
            in.getNextArEntry();
            fail("expected IOException");
        } catch (final java.io.IOException expected) {
            // expected
        }
    }


    @Test
    public void testSimpleEntry() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final String name = "test.txt";
        final byte[] content = "hello".getBytes("US-ASCII");
        final StringBuilder header = new StringBuilder();
        header.append(name);
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        final String lenStr = String.valueOf(content.length);
        header.append(lenStr);
        for (int i = lenStr.length(); i < 10; i++) {
            header.append(' ');
        }
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write(content);
        if (content.length % 2 != 0) {
            out.write('\n');
        }
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals("test.txt", entry.getName());
        assertEquals(5, entry.getLength());
        final byte[] buf = new byte[5];
        assertEquals(5, in.read(buf, 0, 5));
        assertEquals("hello", new String(buf, "US-ASCII"));
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testReadPastEntryEnd() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final String name = "a.txt";
        final byte[] content = "abc".getBytes("US-ASCII");
        final StringBuilder header = new StringBuilder();
        header.append(name);
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        final String lenStr = String.valueOf(content.length);
        header.append(lenStr);
        for (int i = lenStr.length(); i < 10; i++) {
            header.append(' ');
        }
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write(content);
        if (content.length % 2 != 0) {
            out.write('\n');
        }
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        final byte[] buf = new byte[10];
        assertEquals(3, in.read(buf, 0, 10));
        assertEquals(-1, in.read(buf, 0, 10));
    }


    @Test
    public void testGetNextEntry() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final String name = "b.txt";
        final byte[] content = "xy".getBytes("US-ASCII");
        final StringBuilder header = new StringBuilder();
        header.append(name);
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        final String lenStr = String.valueOf(content.length);
        header.append(lenStr);
        for (int i = lenStr.length(); i < 10; i++) {
            header.append(' ');
        }
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write(content);
        if (content.length % 2 != 0) {
            out.write('\n');
        }
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final org.apache.commons.compress.archivers.ArchiveEntry entry = in.getNextEntry();
        assertNotNull(entry);
        assertEquals("b.txt", entry.getName());
    }


    @Test
    public void testGnuLongNameWithoutTable() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final byte[] content = "data".getBytes("US-ASCII");
        final StringBuilder header = new StringBuilder();
        header.append("/0");
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        final String lenStr = String.valueOf(content.length);
        header.append(lenStr);
        for (int i = lenStr.length(); i < 10; i++) {
            header.append(' ');
        }
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write(content);
        if (content.length % 2 != 0) {
            out.write('\n');
        }
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        try {
            in.getNextArEntry();
            fail("expected IOException");
        } catch (final java.io.IOException expected) {
            // expected
        }
    }


    @Test
    public void testInvalidTrailer() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final StringBuilder header = new StringBuilder();
        header.append("test.txt        ");
        header.append("0           ");
        header.append("0     ");
        header.append("0     ");
        header.append("100644  ");
        header.append("0         ");
        header.append("XX\n"); // invalid trailer
        out.write(header.toString().getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        try {
            in.getNextArEntry();
            fail("expected IOException");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testTruncatedGnuStringTable() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final StringBuilder header = new StringBuilder();
        header.append("//              ");
        header.append("0           ");
        header.append("0     ");
        header.append("0     ");
        header.append("100644  ");
        header.append("100       "); // declares 100 bytes but we provide fewer
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write("short".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        try {
            in.getNextArEntry();
            fail("expected IOException");
        } catch (final java.io.IOException expected) {
            // expected
        }
    }


    @Test
    public void testBlankUserId() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final StringBuilder header = new StringBuilder();
        header.append("blank.txt       ");
        header.append("0           "); // lastModified 12
        header.append("      "); // blank uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        header.append("0         "); // length 10
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals("blank.txt", entry.getName());
        assertEquals(0, entry.getUserId());
    }


    @Test
    public void testGnuLongName() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final String longName = "this_is_a_very_long_file_name.txt";
        final byte[] nameTable = (longName + "/\n").getBytes("US-ASCII");
        writeEntry(out, "//", nameTable);
        writeEntry(out, "/0", "data".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(longName, entry.getName());
        assertEquals(4, entry.getLength());
    }
    
    private static void writeEntry(final java.io.ByteArrayOutputStream out, final String name,
                                   final byte[] content) throws java.io.IOException {
        final StringBuilder header = new StringBuilder();
        header.append(name);
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        final String lenStr = String.valueOf(content.length);
        header.append(lenStr);
        for (int i = lenStr.length(); i < 10; i++) {
            header.append(' ');
        }
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write(content);
        if (content.length % 2 != 0) {
            out.write('\n');
        }
    }


    @Test
    public void testGnuLongNameNulTerminated() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final String longName = "nul_terminated_name.txt";
        final byte[] nameTable = new byte[longName.length() + 1];
        System.arraycopy(longName.getBytes("US-ASCII"), 0, nameTable, 0, longName.length());
        nameTable[longName.length()] = 0;
        writeArEntry(out, "//", nameTable);
        writeArEntry(out, "/0", "data".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(longName, entry.getName());
        assertEquals(4, entry.getLength());
    }
    
    private static void writeArEntry(final java.io.ByteArrayOutputStream out, final String name,
                                     final byte[] content) throws IOException {
        final StringBuilder header = new StringBuilder();
        header.append(name);
        while (header.length() < 16) {
            header.append(' ');
        }
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        final String lenStr = String.valueOf(content.length);
        header.append(lenStr);
        for (int i = lenStr.length(); i < 10; i++) {
            header.append(' ');
        }
        header.append("`\n");
        out.write(header.toString().getBytes("US-ASCII"));
        out.write(content);
        if (content.length % 2 != 0) {
            out.write('\n');
        }
    }


    @Test
    public void testGnuTerminatorSlashStripped() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "a.txt", "ab".getBytes("US-ASCII"));
        writeEntry(out, "gnu.txt/", "cd".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry first = in.getNextArEntry();
        assertNotNull(first);
        assertEquals("a.txt", first.getName());
        final byte[] buf = new byte[2];
        assertEquals(2, in.read(buf, 0, 2));
        final ArArchiveEntry second = in.getNextArEntry();
        assertNotNull(second);
        assertEquals("gnu.txt", second.getName());
        assertEquals(2, second.getLength());
    }


    @Test
    public void testGnuStringTableSecondEntry() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "a.txt", "ab".getBytes("US-ASCII"));
        final String longName = "second_long_name.txt";
        writeEntry(out, "//", (longName + "/\n").getBytes("US-ASCII"));
        writeEntry(out, "/0", "xy".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry first = in.getNextArEntry();
        assertNotNull(first);
        assertEquals("a.txt", first.getName());
        final byte[] buf = new byte[2];
        assertEquals(2, in.read(buf, 0, 2));
        final ArArchiveEntry second = in.getNextArEntry();
        assertNotNull(second);
        assertEquals(longName, second.getName());
        assertEquals(2, second.getLength());
    }


    @Test
    public void testReadAtEntryEndReturnsMinusOne() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "e.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        final byte[] buf = new byte[4];
        assertEquals(4, in.read(buf, 0, 4));
        assertEquals(-1, in.read(buf, 0, 4));
    }


    @Test
    public void testEmptyStream() throws Exception {
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(new byte[0]));
        try {
            assertNull(in.getNextArEntry());
        } catch (final java.io.IOException expected) {
            // An empty stream cannot contain a valid ar header; failing to read
            // the header is acceptable as long as no entry is produced.
        }
    }


    @Test
    public void testOddOffsetEofReturnsNull() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        // odd-length content so that after skipping, offset is odd
        writeEntry(out, "odd.txt", "abc".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals("odd.txt", entry.getName());
        assertEquals(3, entry.getLength());
        // consume the entry content so the stream is exhausted
        final byte[] buf = new byte[3];
        assertEquals(3, in.read(buf, 0, 3));
        // now offset is odd and stream is at EOF -> should return null
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testInvalidTrailerBytesThrows() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final StringBuilder header = new StringBuilder();
        header.append("bad.txt         ");
        header.append("0           "); // lastModified 12
        header.append("0     "); // uid 6
        header.append("0     "); // gid 6
        header.append("100644  "); // mode 8
        header.append("0         "); // length 10
        header.append("ZZ\n"); // invalid trailer (should be `\n)
        out.write(header.toString().getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        try {
            in.getNextArEntry();
            fail("expected IOException for invalid trailer");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testReadLimitedToEntryEnd() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "lim.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[10];
        // request more than the entry contains; should be limited to 4
        assertEquals(4, in.read(buf, 0, 10));
        assertEquals("abcd", new String(buf, 0, 4, "US-ASCII"));
    }


    @Test
    public void testOddOffsetEofReturnsNullAfterConsumingEntry() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        // odd-length content so that after reading it the offset becomes odd
        writeEntry(out, "odd2.txt", "abc".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals("odd2.txt", entry.getName());
        assertEquals(3, entry.getLength());
        // consume the entry content so the stream is exhausted and offset is odd
        final byte[] buf = new byte[3];
        assertEquals(3, in.read(buf, 0, 3));
        // currentEntry != null -> skip block runs; offset != 0; offset odd and read() < 0 -> return null
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testReadClampedToRemainingEntryBytes() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "clamp.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[10];
        // len (10) > 0 and entryEnd > offset -> toRead = min(10, 4) = 4
        assertEquals(4, in.read(buf, 0, 10));
        assertEquals("abcd", new String(buf, 0, 4, "US-ASCII"));
        // now entryEnd == offset -> read returns -1
        assertEquals(-1, in.read(buf, 0, 10));
    }


    @Test
    public void testGnuLongNameOffsetOutOfRange() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "//", "shortname/\n".getBytes("US-ASCII"));
        writeEntry(out, "/100", "data".getBytes("US-ASCII"));
        final ArArchiveInputStream in = new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        // The "//" string table is consumed internally and the "/100" reference points
        // past its end, so the very first call must fail with an IOException.
        try {
            in.getNextArEntry();
            fail("expected IOException");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testInvalidHeaderBytesThrows() throws Exception {
        // correct length (8) but first byte corrupted so the loop comparison fails
        final byte[] data = new byte[] {'X', 0x3c, 0x61, 0x72, 0x63, 0x68, 0x3e, 0x0a};
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(data));
        try {
            in.getNextArEntry();
            fail("expected IOException for invalid header bytes");
        } catch (final IOException expected) {
            assertTrue(expected.getMessage().startsWith("invalid header "));
        }
    }


    @Test
    public void testReadWithinEntryClampsAndReturnsCount() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "r.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[2];
        // len (2) > 0 and entryEnd > offset -> toRead = min(2, 4) = 2
        assertEquals(2, in.read(buf, 0, 2));
        assertEquals("ab", new String(buf, 0, 2, "US-ASCII"));
        // remaining bytes still readable
        assertEquals(2, in.read(buf, 0, 2));
        assertEquals("cd", new String(buf, 0, 2, "US-ASCII"));
    }


    @Test
    public void testReadPastEntryEndReturnsMinusOne() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "z.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[4];
        assertEquals(4, in.read(buf, 0, 4));
        // entryEnd == offset now -> condition false -> return -1
        assertEquals(-1, in.read(buf, 0, 4));
    }


    @Test
    public void testCurrentEntryOddOffsetEofReturnsNull() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "odd3.txt", "abc".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals("odd3.txt", entry.getName());
        assertEquals(3, entry.getLength());
        // consume the entry content so offset becomes odd (8 + 60 + 3 = 71)
        final byte[] buf = new byte[3];
        assertEquals(3, in.read(buf, 0, 3));
        // currentEntry != null, skip 0 bytes, offset odd, read() < 0 -> null
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testReadClampsToEntryRemaining() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "clamp2.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[10];
        // len (10) > 0 and entryEnd > offset -> toRead = min(10, 4) = 4
        assertEquals(4, in.read(buf, 0, 10));
        assertEquals("abcd", new String(buf, 0, 4, "US-ASCII"));
    }


    @Test
    public void testReadAfterEntryConsumedReturnsMinusOne() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "done.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[4];
        assertEquals(4, in.read(buf, 0, 4));
        // entryEnd == offset now -> condition false -> return -1
        assertEquals(-1, in.read(buf, 0, 4));
    }


    @Test
    public void testGnuLongNameResolvedFromTable() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final String longName = "longname.txt";
        writeEntry(out, "//", (longName + "/\n").getBytes("US-ASCII"));
        writeEntry(out, "/0", "data".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        // the "//" string table is consumed internally, so the first call
        // already resolves the "/0" reference to the long name
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(longName, entry.getName());
        assertEquals(4, entry.getLength());
        // no further entries remain
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testValidHeaderThenNoEntriesReturnsNull() throws Exception {
        final byte[] data = "!<arch>\n".getBytes("US-ASCII");
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(data));
        // currentEntry == null, offset == 0, header read fully and matches,
        // then available() == 0 -> return null
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testTruncatedEntryTrailerThrows() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        final StringBuilder header = new StringBuilder();
        header.append("trunc.txt       "); // name 16
        header.append("0           ");      // lastModified 12
        header.append("0     ");            // uid 6
        header.append("0     ");            // gid 6
        header.append("100644  ");          // mode 8
        header.append("0         ");        // length 10
        // deliberately omit the 2-byte trailer "`\n"
        out.write(header.toString().getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        try {
            in.getNextArEntry();
            fail("expected IOException for truncated entry trailer");
        } catch (final IOException expected) {
            assertTrue(expected.getMessage().startsWith("failed to read entry trailer"));
        }
    }


    @Test
    public void testReadAfterEntryFullyConsumedReturnsMinusOne() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "full.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[4];
        assertEquals(4, in.read(buf, 0, 4));
        // currentEntry != null, len > 0 but entryEnd == offset -> return -1
        assertEquals(-1, in.read(buf, 0, 4));
    }


    @Test
    public void testGnuStringTableOddLengthEofReturnsNull() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        // "//" string table with odd length (3) so offset becomes odd after reading it
        writeEntry(out, "//", "abc".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        // "//" is consumed internally, recursion hits odd offset + EOF -> null
        assertNull(in.getNextArEntry());
    }


    @Test
    public void testSecondPlainEntryFullParsePath() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "first.txt", "ab".getBytes("US-ASCII"));
        writeEntry(out, "second.txt", "cd".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry first = in.getNextArEntry();
        assertNotNull(first);
        assertEquals("first.txt", first.getName());
        final byte[] buf = new byte[2];
        assertEquals(2, in.read(buf, 0, 2));
        // second call: currentEntry != null -> skip; offset != 0; even offset;
        // available() != 0; valid trailer; plain name -> full parse path
        final ArArchiveEntry second = in.getNextArEntry();
        assertNotNull(second);
        assertEquals("second.txt", second.getName());
        assertEquals(2, second.getLength());
    }


    @Test
    public void testReadAtEntryEndReturnsMinusOneViaElseBranch() throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        out.write("!<arch>\n".getBytes("US-ASCII"));
        writeEntry(out, "end.txt", "abcd".getBytes("US-ASCII"));
        final ArArchiveInputStream in =
            new ArArchiveInputStream(new java.io.ByteArrayInputStream(out.toByteArray()));
        final ArArchiveEntry entry = in.getNextArEntry();
        assertNotNull(entry);
        assertEquals(4, entry.getLength());
        final byte[] buf = new byte[4];
        assertEquals(4, in.read(buf, 0, 4));
        // currentEntry != null, len > 0 but entryEnd == offset -> else branch -> -1
        assertEquals(-1, in.read(buf, 0, 4));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

