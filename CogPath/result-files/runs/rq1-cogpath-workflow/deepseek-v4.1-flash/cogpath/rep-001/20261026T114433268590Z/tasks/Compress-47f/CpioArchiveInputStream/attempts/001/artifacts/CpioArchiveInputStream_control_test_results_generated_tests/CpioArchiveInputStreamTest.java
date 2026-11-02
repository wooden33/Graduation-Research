package org.apache.commons.compress.archivers.cpio;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayInputStream;
import org.apache.commons.compress.archivers.ArchiveEntry;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import org.apache.commons.compress.archivers.cpio.CpioArchiveEntry;
import org.apache.commons.compress.archivers.cpio.CpioArchiveInputStream;

public class CpioArchiveInputStreamTest {


    @Test
    public void testMatchesReturnsFalseForShortSignature() {
        assertFalse(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x30, 0x37, 0x30}, 5));
        assertFalse(CpioArchiveInputStream.matches(new byte[0], 0));
    }


    @Test
    public void testMatchesOldBinaryMagic() {
        final byte[] sig1 = new byte[] {0x71, (byte) 0xc7, 0, 0, 0, 0};
        assertTrue(CpioArchiveInputStream.matches(sig1, 6));
        final byte[] sig2 = new byte[] {(byte) 0xc7, 0x71, 0, 0, 0, 0};
        assertTrue(CpioArchiveInputStream.matches(sig2, 6));
    }


    @Test
    public void testMatchesAsciiMagic() {
        assertTrue(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x30, 0x37, 0x30, 0x31}, 6));
        assertTrue(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x30, 0x37, 0x30, 0x32}, 6));
        assertTrue(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x30, 0x37, 0x30, 0x37}, 6));
    }


    @Test
    public void testMatchesInvalidSignatures() {
        // first byte not 0x30
        assertFalse(CpioArchiveInputStream.matches(new byte[] {0x31, 0x37, 0x30, 0x37, 0x30, 0x31}, 6));
        // second byte not 0x37
        assertFalse(CpioArchiveInputStream.matches(new byte[] {0x30, 0x38, 0x30, 0x37, 0x30, 0x31}, 6));
        // third byte not 0x30
        assertFalse(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x31, 0x37, 0x30, 0x31}, 6));
        // fourth byte not 0x37
        assertFalse(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x30, 0x38, 0x30, 0x31}, 6));
        // fifth byte not 0x30
        assertFalse(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x30, 0x37, 0x31, 0x31}, 6));
        // last byte not 1, 2 or 7
        assertFalse(CpioArchiveInputStream.matches(new byte[] {0x30, 0x37, 0x30, 0x37, 0x30, 0x33}, 6));
    }


    @Test
    public void testCloseIsIdempotent() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        in.close();
        in.close();
    }


    @Test
    public void testReadInvalidArguments() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            in.read(new byte[4], -1, 2);
            fail("Expected IndexOutOfBoundsException");
        } catch (final IndexOutOfBoundsException expected) {
            // expected
        }
        try {
            in.read(new byte[4], 0, -1);
            fail("Expected IndexOutOfBoundsException");
        } catch (final IndexOutOfBoundsException expected) {
            // expected
        }
        try {
            in.read(new byte[4], 3, 2);
            fail("Expected IndexOutOfBoundsException");
        } catch (final IndexOutOfBoundsException expected) {
            // expected
        }
        in.close();
    }


    @Test
    public void testReadZeroLengthReturnsZero() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        assertEquals(0, in.read(new byte[4], 0, 0));
        in.close();
    }


    @Test
    public void testReadWithoutEntryReturnsMinusOne() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        assertEquals(-1, in.read(new byte[4], 0, 4));
        in.close();
    }


    @Test
    public void testSkipNegativeThrows() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            in.skip(-1);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
        in.close();
    }


    @Test
    public void testAvailableAfterCloseThrows() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        in.close();
        try {
            in.available();
            fail("Expected IOException");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testSkipAfterCloseThrows() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        in.close();
        try {
            in.skip(1);
            fail("Expected IOException");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testGetNextCPIOEntryUnknownMagic() throws Exception {
        final byte[] bad = new byte[] {0x41, 0x42, 0x43, 0x44, 0x45, 0x46};
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(bad));
        try {
            in.getNextCPIOEntry();
            fail("Expected IOException");
        } catch (final IOException expected) {
            // expected
        }
        in.close();
    }


    @Test
    public void testGetNextCPIOEntryTruncatedThrowsEof() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[] {0x30}));
        try {
            in.getNextCPIOEntry();
            fail("Expected EOFException");
        } catch (final EOFException expected) {
            // expected
        }
        in.close();
    }


    @Test
    public void testGetNextCPIOEntryAfterCloseThrows() throws Exception {
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        in.close();
        try {
            in.getNextCPIOEntry();
            fail("Expected IOException");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testGetNextEntryReadsNewAsciiEntry() throws Exception {
        final byte[] content = "hello".getBytes("US-ASCII");
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // header: magic + 13 fields of 8 hex chars each
        bos.write("070701".getBytes("US-ASCII"));
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // ino
        bos.write(String.format("%08x", 0100644).getBytes("US-ASCII")); // mode
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // uid
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // gid
        bos.write(String.format("%08x", 1).getBytes("US-ASCII")); // nlink
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // mtime
        bos.write(String.format("%08x", content.length).getBytes("US-ASCII")); // filesize
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devminor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevminor
        bos.write(String.format("%08x", nameBytes.length + 1).getBytes("US-ASCII")); // namesize
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // check
        bos.write(nameBytes);
        bos.write(0); // NUL terminator
        // pad header to 4-byte boundary: header is 110 bytes + name(8) + NUL(1) = 119 -> pad 1
        bos.write(0);
        bos.write(content);
        // pad data to 4-byte boundary: 5 bytes -> pad 3
        bos.write(0);
        bos.write(0);
        bos.write(0);
    
        // trailer entry
        final String trailer = "TRAILER!!!";
        final byte[] trailerBytes = trailer.getBytes("US-ASCII");
        bos.write("070701".getBytes("US-ASCII"));
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // ino
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // mode
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // uid
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // gid
        bos.write(String.format("%08x", 1).getBytes("US-ASCII")); // nlink
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // mtime
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // filesize
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devminor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevminor
        bos.write(String.format("%08x", trailerBytes.length + 1).getBytes("US-ASCII")); // namesize
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // check
        bos.write(trailerBytes);
        bos.write(0); // NUL terminator
        // header 110 + 11 = 121 -> pad 3
        bos.write(0);
        bos.write(0);
        bos.write(0);
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ArchiveEntry entry = in.getNextEntry();
            assertNotNull(entry);
            assertEquals("file.txt", entry.getName());
            final byte[] buf = new byte[16];
            final int n = in.read(buf, 0, buf.length);
            assertEquals(5, n);
            assertEquals("hello", new String(buf, 0, n, "US-ASCII"));
            assertEquals(-1, in.read(buf, 0, buf.length));
            assertNull(in.getNextEntry());
        } finally {
            in.close();
        }
    }


    @Test
    public void testReadNewCrcEntryChecksumMismatch() throws Exception {
        final byte[] content = "hello".getBytes("US-ASCII");
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // header: magic + 13 fields of 8 hex chars each
        bos.write("070702".getBytes("US-ASCII"));
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // ino
        bos.write(String.format("%08x", 0100644).getBytes("US-ASCII")); // mode
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // uid
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // gid
        bos.write(String.format("%08x", 1).getBytes("US-ASCII")); // nlink
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // mtime
        bos.write(String.format("%08x", content.length).getBytes("US-ASCII")); // filesize
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devminor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevminor
        bos.write(String.format("%08x", nameBytes.length + 1).getBytes("US-ASCII")); // namesize
        bos.write(String.format("%08x", 0xDEADBEEFL).getBytes("US-ASCII")); // check (wrong)
        bos.write(nameBytes);
        bos.write(0); // NUL terminator
        // pad header to 4-byte boundary: header is 110 bytes + name(8) + NUL(1) = 119 -> pad 1
        bos.write(0);
        bos.write(content);
        // pad data to 4-byte boundary: 5 bytes -> pad 3
        bos.write(0);
        bos.write(0);
        bos.write(0);
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            final byte[] buf = new byte[16];
            assertEquals(5, in.read(buf, 0, buf.length));
            try {
                in.read(buf, 0, buf.length);
                fail("Expected IOException for CRC mismatch");
            } catch (final IOException expected) {
                // expected
            }
        } finally {
            in.close();
        }
    }


    @Test
    public void testReadNewCrcEntryChecksumMatch() throws Exception {
        final byte[] content = "hello".getBytes("US-ASCII");
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
    
        long crc = 0;
        for (final byte b : content) {
            crc += b & 0xFF;
            crc &= 0xFFFFFFFFL;
        }
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // header: magic + 13 fields of 8 hex chars each
        bos.write("070702".getBytes("US-ASCII"));
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // ino
        bos.write(String.format("%08x", 0100644).getBytes("US-ASCII")); // mode
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // uid
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // gid
        bos.write(String.format("%08x", 1).getBytes("US-ASCII")); // nlink
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // mtime
        bos.write(String.format("%08x", content.length).getBytes("US-ASCII")); // filesize
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // devminor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevmajor
        bos.write(String.format("%08x", 0).getBytes("US-ASCII")); // rdevminor
        bos.write(String.format("%08x", nameBytes.length + 1).getBytes("US-ASCII")); // namesize
        bos.write(String.format("%08x", crc).getBytes("US-ASCII")); // check (correct)
        bos.write(nameBytes);
        bos.write(0); // NUL terminator
        // pad header to 4-byte boundary: header is 110 bytes + name(8) + NUL(1) = 119 -> pad 1
        bos.write(0);
        bos.write(content);
        // pad data to 4-byte boundary: 5 bytes -> pad 3
        bos.write(0);
        bos.write(0);
        bos.write(0);
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            assertEquals("file.txt", entry.getName());
            final byte[] buf = new byte[16];
            assertEquals(5, in.read(buf, 0, buf.length));
            assertEquals("hello", new String(buf, 0, 5, "US-ASCII"));
            assertEquals(-1, in.read(buf, 0, buf.length));
        } finally {
            in.close();
        }
    }


    @Test
    public void testReadOldAsciiEntryModeZeroNonTrailerThrows() throws Exception {
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
        final byte[] content = "hi".getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // old ASCII magic
        bos.write("070707".getBytes("US-ASCII"));
        bos.write(String.format("%06o", 0).getBytes("US-ASCII")); // dev
        bos.write(String.format("%06o", 0).getBytes("US-ASCII")); // ino
        bos.write(String.format("%06o", 0).getBytes("US-ASCII")); // mode (0 -> non-trailer)
        bos.write(String.format("%06o", 0).getBytes("US-ASCII")); // uid
        bos.write(String.format("%06o", 0).getBytes("US-ASCII")); // gid
        bos.write(String.format("%06o", 1).getBytes("US-ASCII")); // nlink
        bos.write(String.format("%06o", 0).getBytes("US-ASCII")); // rdev
        bos.write(String.format("%011o", 0).getBytes("US-ASCII")); // mtime
        bos.write(String.format("%06o", nameBytes.length + 1).getBytes("US-ASCII")); // namesize
        bos.write(String.format("%011o", content.length).getBytes("US-ASCII")); // filesize
        bos.write(nameBytes);
        bos.write(0); // NUL terminator
        bos.write(content);
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            in.getNextCPIOEntry();
            fail("Expected IOException for mode 0 non-trailer");
        } catch (final IOException expected) {
            // expected
        }
        in.close();
    }


    @Test
    public void testReadOldBinaryEntryModeZeroNonTrailerThrows() throws Exception {
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
        final byte[] content = "hi".getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // old binary magic 070707 (0x71C7) in big-endian byte order
        bos.write(0x71);
        bos.write(0xC7);
        // 13 binary fields, each 2 bytes except mtime and filesize (4 bytes)
        writeShort(bos, 0); // c_dev
        writeShort(bos, 0); // c_ino
        writeShort(bos, 0); // c_mode (0 -> non-trailer)
        writeShort(bos, 0); // c_uid
        writeShort(bos, 0); // c_gid
        writeShort(bos, 1); // c_nlink
        writeShort(bos, 0); // c_rdev
        writeInt(bos, 0); // c_mtime
        writeShort(bos, nameBytes.length + 1); // c_namesize
        writeInt(bos, content.length); // c_filesize
        bos.write(nameBytes);
        bos.write(0); // NUL terminator
        bos.write(content);
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            in.getNextCPIOEntry();
            fail("Expected IOException for mode 0 non-trailer");
        } catch (final IOException expected) {
            // expected
        }
        in.close();
    }
    
    private static void writeShort(final java.io.ByteArrayOutputStream bos, final int value) {
        bos.write((value >>> 8) & 0xFF);
        bos.write(value & 0xFF);
    }
    
    private static void writeInt(final java.io.ByteArrayOutputStream bos, final int value) {
        bos.write((value >>> 24) & 0xFF);
        bos.write((value >>> 16) & 0xFF);
        bos.write((value >>> 8) & 0xFF);
        bos.write(value & 0xFF);
    }


    @Test
    public void testReadOldBinaryEntrySwappedModeZeroNonTrailerThrows() throws Exception {
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
        final byte[] content = "hi".getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // old binary magic 070707 (0x71C7) in swapped (little-endian) byte order
        bos.write(0xC7);
        bos.write(0x71);
        // 13 binary fields, each 2 bytes except mtime and filesize (4 bytes),
        // written in swapped (little-endian) byte order
        writeShortSwapped(bos, 0); // c_dev
        writeShortSwapped(bos, 0); // c_ino
        writeShortSwapped(bos, 0); // c_mode (0 -> non-trailer)
        writeShortSwapped(bos, 0); // c_uid
        writeShortSwapped(bos, 0); // c_gid
        writeShortSwapped(bos, 1); // c_nlink
        writeShortSwapped(bos, 0); // c_rdev
        writeIntSwapped(bos, 0); // c_mtime
        writeShortSwapped(bos, nameBytes.length + 1); // c_namesize
        writeIntSwapped(bos, content.length); // c_filesize
        bos.write(nameBytes);
        bos.write(0); // NUL terminator
        bos.write(content);
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            in.getNextCPIOEntry();
            fail("Expected IOException for mode 0 non-trailer");
        } catch (final IOException expected) {
            // expected
        }
        in.close();
    }
    
    private static void writeShortSwapped(final java.io.ByteArrayOutputStream bos, final int value) {
        bos.write(value & 0xFF);
        bos.write((value >>> 8) & 0xFF);
    }
    
    private static void writeIntSwapped(final java.io.ByteArrayOutputStream bos, final int value) {
        bos.write(value & 0xFF);
        bos.write((value >>> 8) & 0xFF);
        bos.write((value >>> 16) & 0xFF);
        bos.write((value >>> 24) & 0xFF);
    }


    @Test
    public void testReadOldBinaryEntryValid() throws Exception {
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
        final byte[] content = "hi".getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // old binary magic 070707 (0x71C7) in big-endian byte order
        bos.write(0x71);
        bos.write(0xC7);
        // 13 binary fields, each 2 bytes except mtime and filesize (4 bytes)
        writeShort(bos, 0); // c_dev
        writeShort(bos, 0); // c_ino
        writeShort(bos, 0100644); // c_mode (regular file)
        writeShort(bos, 0); // c_uid
        writeShort(bos, 0); // c_gid
        writeShort(bos, 1); // c_nlink
        writeShort(bos, 0); // c_rdev
        writeInt(bos, 0); // c_mtime
        writeShort(bos, nameBytes.length + 1); // c_namesize
        writeInt(bos, content.length); // c_filesize
        bos.write(nameBytes);
        bos.write(0); // NUL terminator
        // pad header to 2-byte boundary: header 26 + name(8) + NUL(1) = 35 -> pad 1
        bos.write(0);
        bos.write(content);
        // pad data to 2-byte boundary: 2 bytes -> no pad
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            assertEquals("file.txt", entry.getName());
            assertEquals(content.length, entry.getSize());
            final byte[] buf = new byte[16];
            final int n = in.read(buf, 0, buf.length);
            assertEquals(2, n);
            assertEquals("hi", new String(buf, 0, n, "US-ASCII"));
            assertEquals(-1, in.read(buf, 0, buf.length));
        } finally {
            in.close();
        }
    }


    @Test
    public void testAvailableBeforeAndAfterEof() throws Exception {
        final byte[] archive = buildNewAsciiArchive("file.txt", "hello".getBytes("US-ASCII"));
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertEquals(1, in.available());
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            assertEquals("file.txt", entry.getName());
            assertNull(in.getNextCPIOEntry());
            assertEquals(0, in.available());
        } finally {
            in.close();
        }
    }
    
    private static byte[] buildNewAsciiArchive(final String name, final byte[] data) throws Exception {
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        writeNewAsciiEntry(out, name, data, 0100644);
        writeNewAsciiEntry(out, "TRAILER!!!", new byte[0], 0);
        // pad to block size (512)
        while (out.size() % 512 != 0) {
            out.write(0);
        }
        return out.toByteArray();
    }
    
    private static void writeNewAsciiEntry(final java.io.ByteArrayOutputStream out,
                                           final String name, final byte[] data,
                                           final int mode) throws Exception {
        final byte[] nameBytes = name.getBytes("US-ASCII");
        final int namesize = nameBytes.length + 1;
        final int headerSize = 110;
        final int headerPad = (4 - (headerSize + namesize) % 4) % 4;
        final int dataPad = (4 - data.length % 4) % 4;
        out.write("070701".getBytes("US-ASCII")); // magic
        writeHex(out, 0, 8);                 // inode
        writeHex(out, mode, 8);              // mode
        writeHex(out, 0, 8);                 // uid
        writeHex(out, 0, 8);                 // gid
        writeHex(out, 1, 8);                 // nlink
        writeHex(out, 0, 8);                 // mtime
        writeHex(out, data.length, 8);       // filesize
        writeHex(out, 0, 8);                 // devmajor
        writeHex(out, 0, 8);                 // devminor
        writeHex(out, 0, 8);                 // rdevmajor
        writeHex(out, 0, 8);                 // rdevminor
        writeHex(out, namesize, 8);          // namesize
        writeHex(out, 0, 8);                 // check
        out.write(nameBytes);
        out.write(0);
        for (int i = 0; i < headerPad; i++) {
            out.write(0);
        }
        out.write(data);
        for (int i = 0; i < dataPad; i++) {
            out.write(0);
        }
    }
    
    private static void writeHex(final java.io.ByteArrayOutputStream out,
                                 final long value, final int width) {
        final String hex = Long.toHexString(value);
        final StringBuilder sb = new StringBuilder();
        for (int i = hex.length(); i < width; i++) {
            sb.append('0');
        }
        sb.append(hex);
        final byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        out.write(bytes, 0, bytes.length);
    }


    @Test
    public void testMatchesNonAsciiNonBinaryFirstByteReturnsFalse() {
        final byte[] sig = new byte[] {0x41, 0x42, 0x43, 0x44, 0x45, 0x46};
        assertFalse(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testReadReturnsMinusOneWhenEntryBytesReadExceedsSize() throws Exception {
        final byte[] archive = buildNewAsciiArchive("file.txt", "hello".getBytes("US-ASCII"));
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            final java.lang.reflect.Field f = CpioArchiveInputStream.class.getDeclaredField("entryBytesRead");
            f.setAccessible(true);
            f.setLong(in, entry.getSize() + 10);
            final byte[] buf = new byte[16];
            assertEquals(-1, in.read(buf, 0, buf.length));
        } finally {
            in.close();
        }
    }


    @Test
    public void testGetNextCPIOEntryReadsOldAsciiEntry() throws Exception {
        final String name = "file.txt";
        final byte[] nameBytes = name.getBytes("US-ASCII");
        final byte[] content = "hi".getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write("070707".getBytes("US-ASCII"));
        bos.write(String.format("%06o", 0).getBytes("US-ASCII"));
        bos.write(String.format("%06o", 0).getBytes("US-ASCII"));
        bos.write(String.format("%06o", 0100644).getBytes("US-ASCII"));
        bos.write(String.format("%06o", 0).getBytes("US-ASCII"));
        bos.write(String.format("%06o", 0).getBytes("US-ASCII"));
        bos.write(String.format("%06o", 1).getBytes("US-ASCII"));
        bos.write(String.format("%06o", 0).getBytes("US-ASCII"));
        bos.write(String.format("%011o", 0).getBytes("US-ASCII"));
        bos.write(String.format("%06o", nameBytes.length + 1).getBytes("US-ASCII"));
        bos.write(String.format("%011o", content.length).getBytes("US-ASCII"));
        bos.write(nameBytes);
        bos.write(0);
        bos.write(content);
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            assertEquals("file.txt", entry.getName());
            assertEquals(content.length, entry.getSize());
        } finally {
            in.close();
        }
    }


    @Test
    public void testGetNextCPIOEntryUnknownSixByteMagicThrows() throws Exception {
        final byte[] bad = new byte[] {0x41, 0x42, 0x43, 0x44, 0x45, 0x46};
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(bad));
        try {
            in.getNextCPIOEntry();
            fail("Expected IOException");
        } catch (final IOException expected) {
            // expected
        } finally {
            in.close();
        }
    }


    @Test
    public void testSkipReadsEntryDataAndReturnsTotal() throws Exception {
        final byte[] archive = buildNewAsciiArchive("file.txt", "hello".getBytes("US-ASCII"));
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            assertEquals(5, in.skip(5));
        } finally {
            in.close();
        }
    }


    @Test
    public void testReadNewCrcZeroBytesReadReturnsZero() throws Exception {
        // A stream that reports 0 bytes read a few times (without blocking) and then EOF.
        final java.io.InputStream zeroIn = new java.io.InputStream() {
            private int zeroReads = 0;
    
            @Override
            public int read() {
                return -1;
            }
    
            @Override
            public int read(final byte[] b, final int off, final int len) {
                if (zeroReads < 3) {
                    zeroReads++;
                    return 0;
                }
                return -1;
            }
        };
        final CpioArchiveInputStream in = new CpioArchiveInputStream(zeroIn);
        try {
            in.getNextCPIOEntry();
            fail("Expected EOFException when underlying stream returns 0 bytes");
        } catch (final EOFException expected) {
            // expected: readFully cannot obtain the required header bytes
        } catch (final IOException expected) {
            // also acceptable: stream could not supply required bytes
        } finally {
            in.close();
        }
    }


    @Test
    public void testMatchesSwappedOldBinaryMagicReturnsTrue() {
        final byte[] sig = new byte[] {(byte) 0xc7, 0x71, 0x00, 0x00, 0x00, 0x00};
        assertTrue(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testMatchesBigEndianOldBinaryMagicReturnsTrue() {
        final byte[] sig = new byte[] {0x71, (byte) 0xc7, 0x00, 0x00, 0x00, 0x00};
        assertTrue(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testGetNextCPIOEntrySecondCallReadsOldBinaryEntry() throws Exception {
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        writeOldBinaryEntry(bos, "a.txt", "hi".getBytes("US-ASCII"));
        writeOldBinaryEntry(bos, "b.txt", "yo".getBytes("US-ASCII"));
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry first = in.getNextCPIOEntry();
            assertNotNull(first);
            assertEquals("a.txt", first.getName());
    
            // Second call: this.entry != null -> closeEntry() runs, then reads next old-binary entry
            final CpioArchiveEntry second = in.getNextCPIOEntry();
            assertNotNull(second);
            assertEquals("b.txt", second.getName());
            assertEquals(2, second.getSize());
    
            final byte[] buf = new byte[16];
            final int n = in.read(buf, 0, buf.length);
            assertEquals(2, n);
            assertEquals("yo", new String(buf, 0, n, "US-ASCII"));
        } finally {
            in.close();
        }
    }
    
    private static void writeOldBinaryEntry(final java.io.ByteArrayOutputStream bos,
                                            final String name, final byte[] content) throws Exception {
        final byte[] nameBytes = name.getBytes("US-ASCII");
        bos.write(0x71);
        bos.write(0xC7);
        writeShort(bos, 0);              // c_dev
        writeShort(bos, 0);              // c_ino
        writeShort(bos, 0100644);        // c_mode (regular file)
        writeShort(bos, 0);              // c_uid
        writeShort(bos, 0);              // c_gid
        writeShort(bos, 1);              // c_nlink
        writeShort(bos, 0);              // c_rdev
        writeInt(bos, 0);                // c_mtime
        writeShort(bos, nameBytes.length + 1); // c_namesize
        writeInt(bos, content.length);   // c_filesize
        bos.write(nameBytes);
        bos.write(0);                    // NUL terminator
        // pad header to 2-byte boundary: 26 + name + 1
        if ((26 + nameBytes.length + 1) % 2 != 0) {
            bos.write(0);
        }
        bos.write(content);
        // pad data to 2-byte boundary
        if (content.length % 2 != 0) {
            bos.write(0);
        }
    }


    @Test
    public void testMatchesAsciiPrefixWithInvalidLastByteReturnsFalse() {
        final byte[] sig = new byte[] {0x30, 0x37, 0x30, 0x37, 0x30, 0x33};
        assertFalse(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testGetNextCPIOEntryOldBinaryTrailerReturnsNull() throws Exception {
        final String trailer = "TRAILER!!!";
        final byte[] nameBytes = trailer.getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // old binary magic 070707 (0x71C7) in big-endian byte order
        bos.write(0x71);
        bos.write(0xC7);
        writeShort(bos, 0);              // c_dev
        writeShort(bos, 0);              // c_ino
        writeShort(bos, 0);              // c_mode (0 -> allowed only for trailer)
        writeShort(bos, 0);              // c_uid
        writeShort(bos, 0);              // c_gid
        writeShort(bos, 1);              // c_nlink
        writeShort(bos, 0);              // c_rdev
        writeInt(bos, 0);                // c_mtime
        writeShort(bos, nameBytes.length + 1); // c_namesize
        writeInt(bos, 0);                // c_filesize
        bos.write(nameBytes);
        bos.write(0);                    // NUL terminator
        // pad header to 2-byte boundary: 26 + name + 1
        if ((26 + nameBytes.length + 1) % 2 != 0) {
            bos.write(0);
        }
        // pad to a full 512-byte block so skipRemainderOfLastBlock has work to do
        while (bos.size() % 512 != 0) {
            bos.write(0);
        }
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNull(in.getNextCPIOEntry());
            assertEquals(0, in.available());
        } finally {
            in.close();
        }
    }


    @Test
    public void testMatchesAsciiPrefixWithWrongSecondByteReturnsFalse() {
        // length >= 6, first byte 0x30 (passes != 0x30 check), second byte 0x38 (!= 0x37)
        final byte[] sig = new byte[] {0x30, 0x38, 0x30, 0x37, 0x30, 0x31};
        assertFalse(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testGetNextCPIOEntryFirstCallReadsOldBinaryNonTrailerEntry() throws Exception {
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // Big-endian old-binary magic (0x71, 0xC7) + regular-file entry named "a.txt"
        writeOldBinaryEntry(bos, "a.txt", "hi".getBytes("US-ASCII"));
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            // entry field is null on first call, so closeEntry() is skipped
            final CpioArchiveEntry entry = in.getNextCPIOEntry();
            assertNotNull(entry);
            assertEquals("a.txt", entry.getName());
            assertEquals(2, entry.getSize());
            assertEquals(CpioConstants.FORMAT_OLD_BINARY, entry.getFormat());
        } finally {
            in.close();
        }
    }


    @Test
    public void testMatchesAsciiPrefixWithWrongFourthByteReturnsFalse() {
        // length >= 6, first byte 0x30, second 0x37, third 0x30, fourth 0x38 (!= 0x37)
        final byte[] sig = new byte[] {0x30, 0x37, 0x30, 0x38, 0x30, 0x31};
        assertFalse(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testGetNextCPIOEntrySecondCallReadsBigEndianOldBinaryNonTrailer() throws Exception {
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        writeOldBinaryEntry(bos, "a.txt", "hi".getBytes("US-ASCII"));
        writeOldBinaryEntry(bos, "b.txt", "yo".getBytes("US-ASCII"));
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            // First call: this.entry is null, so closeEntry() is skipped; reads "a.txt".
            final CpioArchiveEntry first = in.getNextCPIOEntry();
            assertNotNull(first);
            assertEquals("a.txt", first.getName());
    
            // Second call: this.entry != null -> closeEntry() runs, then reads big-endian
            // old-binary magic and dispatches to readOldBinaryEntry(false) for "b.txt".
            final CpioArchiveEntry second = in.getNextCPIOEntry();
            assertNotNull(second);
            assertEquals("b.txt", second.getName());
            assertEquals(2, second.getSize());
            assertEquals(CpioConstants.FORMAT_OLD_BINARY, second.getFormat());
    
            // Verify entryBytesRead/entryEOF/crc were reset: reading the entry data succeeds.
            final byte[] buf = new byte[16];
            final int n = in.read(buf, 0, buf.length);
            assertEquals(2, n);
            assertEquals("yo", new String(buf, 0, n, "US-ASCII"));
            assertEquals(-1, in.read(buf, 0, buf.length));
        } finally {
            in.close();
        }
    }


    @Test
    public void testMatchesNonAsciiFirstByteWithSufficientLengthReturnsFalse() {
        final byte[] sig = new byte[] {0x41, 0x42, 0x43, 0x44, 0x45, 0x46};
        assertFalse(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testMatchesAsciiPrefixWithLastByteTwoReturnsTrue() {
        final byte[] sig = new byte[] {0x30, 0x37, 0x30, 0x37, 0x30, 0x32};
        assertTrue(CpioArchiveInputStream.matches(sig, 6));
    }


    @Test
    public void testGetNextCPIOEntrySecondCallBigEndianOldBinaryNonTrailer() throws Exception {
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        writeOldBinaryEntry(bos, "a.txt", "hi".getBytes("US-ASCII"));
        writeOldBinaryEntry(bos, "b.txt", "yo".getBytes("US-ASCII"));
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final CpioArchiveEntry first = in.getNextCPIOEntry();
            assertNotNull(first);
            assertEquals("a.txt", first.getName());
    
            // Second call: entry != null -> closeEntry() runs, then reads big-endian
            // old-binary magic and dispatches to readOldBinaryEntry(false) for "b.txt".
            final CpioArchiveEntry second = in.getNextCPIOEntry();
            assertNotNull(second);
            assertEquals("b.txt", second.getName());
            assertEquals(2, second.getSize());
            assertEquals(CpioConstants.FORMAT_OLD_BINARY, second.getFormat());
        } finally {
            in.close();
        }
    }


    @Test
    public void testGetNextCPIOEntryFirstCallBigEndianOldBinaryTrailerReturnsNull() throws Exception {
        final String trailer = "TRAILER!!!";
        final byte[] nameBytes = trailer.getBytes("US-ASCII");
    
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // old binary magic 070707 (0x71C7) in big-endian byte order
        bos.write(0x71);
        bos.write(0xC7);
        writeShort(bos, 0);              // c_dev
        writeShort(bos, 0);              // c_ino
        writeShort(bos, 0);              // c_mode (0 -> allowed only for trailer)
        writeShort(bos, 0);              // c_uid
        writeShort(bos, 0);              // c_gid
        writeShort(bos, 1);              // c_nlink
        writeShort(bos, 0);              // c_rdev
        writeInt(bos, 0);                // c_mtime
        writeShort(bos, nameBytes.length + 1); // c_namesize
        writeInt(bos, 0);                // c_filesize
        bos.write(nameBytes);
        bos.write(0);                    // NUL terminator
        // pad header to 2-byte boundary: 26 + name + 1
        if ((26 + nameBytes.length + 1) % 2 != 0) {
            bos.write(0);
        }
        // pad to a full 512-byte block so skipRemainderOfLastBlock has work to do
        while (bos.size() % 512 != 0) {
            bos.write(0);
        }
    
        final byte[] archive = bos.toByteArray();
        final CpioArchiveInputStream in = new CpioArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            // entry is null on first call, so closeEntry() is skipped
            assertNull(in.getNextCPIOEntry());
            assertEquals(0, in.available());
        } finally {
            in.close();
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

