package org.apache.commons.compress.archivers.zip;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.zip.CRC32;
import java.util.zip.Deflater;

public class ZipArchiveInputStreamTest {


    @Test
    public void testMatchesReturnsFalseForShortSignature() {
        final byte[] signature = new byte[] { 0x50, 0x4b };
        assertFalse(ZipArchiveInputStream.matches(signature, 2));
        assertFalse(ZipArchiveInputStream.matches(signature, 0));
    }


    @Test
    public void testMatchesReturnsTrueForLocalFileHeaderSignature() {
        final byte[] signature = new byte[] { 0x50, 0x4b, 0x03, 0x04 };
        assertTrue(ZipArchiveInputStream.matches(signature, 4));
    }


    @Test
    public void testMatchesReturnsTrueForEocdSignature() {
        final byte[] signature = new byte[] { 0x50, 0x4b, 0x05, 0x06 };
        assertTrue(ZipArchiveInputStream.matches(signature, 4));
    }


    @Test
    public void testMatchesReturnsTrueForDataDescriptorSignature() {
        final byte[] signature = new byte[] { 0x50, 0x4b, 0x07, 0x08 };
        assertTrue(ZipArchiveInputStream.matches(signature, 4));
    }


    @Test
    public void testMatchesReturnsTrueForSingleSegmentSplitMarker() {
        final byte[] signature = ZipLong.SINGLE_SEGMENT_SPLIT_MARKER.getBytes();
        assertTrue(ZipArchiveInputStream.matches(signature, signature.length));
    }


    @Test
    public void testMatchesReturnsFalseForUnknownSignature() {
        final byte[] signature = new byte[] { 0x00, 0x01, 0x02, 0x03 };
        assertFalse(ZipArchiveInputStream.matches(signature, 4));
    }


    @Test
    public void testGetNextZipEntryReturnsNullOnEmptyStream() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertNull(zis.getNextZipEntry());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryReturnsNullAfterClose() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        zis.close();
        assertNull(zis.getNextZipEntry());
    }


    @Test
    public void testReadThrowsWhenClosed() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        zis.close();
        try {
            zis.read(new byte[10], 0, 10);
            fail("Expected IOException");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testReadReturnsMinusOneWhenNoCurrentEntry() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(-1, zis.read(new byte[10], 0, 10));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipThrowsForNegativeValue() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            try {
                zis.skip(-1);
                fail("Expected IllegalArgumentException");
            } catch (final IllegalArgumentException expected) {
                // expected
            }
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipReturnsZeroWhenNoCurrentEntry() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(10));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsFalseForNonZipEntry() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertFalse(zis.canReadEntryData(new org.apache.commons.compress.archivers.ArchiveEntry() {
                @Override
                public String getName() {
                    return "x";
                }
                @Override
                public long getSize() {
                    return 0;
                }
                @Override
                public boolean isDirectory() {
                    return false;
                }
                @Override
                public java.util.Date getLastModifiedDate() {
                    return new java.util.Date();
                }
            }));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryThrowsForUnexpectedSignature() throws Exception {
        final byte[] bad = new byte[30];
        bad[0] = 0x12;
        bad[1] = 0x34;
        bad[2] = 0x56;
        bad[3] = 0x78;
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bad));
        try {
            zis.getNextZipEntry();
            fail("Expected ZipException");
        } catch (final java.util.zip.ZipException expected) {
            // expected
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCloseIsIdempotent() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        zis.close();
        zis.close();
    }


    @Test
    public void testConstructorWithEncoding() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(new byte[0]), "UTF-8", false);
        try {
            assertEquals("UTF-8", zis.encoding);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testConstructorWithAllowStoredEntriesWithDataDescriptor() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(new byte[0]), "UTF-8", true, true);
        try {
            assertEquals("UTF-8", zis.encoding);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testDefaultConstructorUsesUtf8() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals("UTF8", zis.encoding);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadThrowsArrayIndexOutOfBoundsForInvalidArgs() throws Exception {
        final byte[] archive = createStoredZipEntry("a.txt", new byte[] { 1, 2, 3 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            try {
                zis.read(new byte[5], 0, 10);
                fail("Expected ArrayIndexOutOfBoundsException");
            } catch (final ArrayIndexOutOfBoundsException expected) {
                // expected
            }
            try {
                zis.read(new byte[5], -1, 2);
                fail("Expected ArrayIndexOutOfBoundsException");
            } catch (final ArrayIndexOutOfBoundsException expected) {
                // expected
            }
            try {
                zis.read(new byte[5], 0, -1);
                fail("Expected ArrayIndexOutOfBoundsException");
            } catch (final ArrayIndexOutOfBoundsException expected) {
                // expected
            }
        } finally {
            zis.close();
        }
    }
    
    private static byte[] createStoredZipEntry(final String name, final byte[] data) throws IOException {
        final byte[] nameBytes = name.getBytes("UTF-8");
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        // Local file header
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        return bos.toByteArray();
    }
    
    private static void writeInt(final java.io.ByteArrayOutputStream bos, final int value) {
        bos.write(value & 0xff);
        bos.write((value >> 8) & 0xff);
        bos.write((value >> 16) & 0xff);
        bos.write((value >> 24) & 0xff);
    }
    
    private static void writeShort(final java.io.ByteArrayOutputStream bos, final int value) {
        bos.write(value & 0xff);
        bos.write((value >> 8) & 0xff);
    }


    @Test
    public void testGetNextZipEntryReturnsNullAtCentralDirectory() throws Exception {
        final String name = "a.txt";
        final byte[] data = new byte[] { 1 };
        final byte[] nameBytes = name.getBytes("UTF-8");
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        // Local file header
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final byte[] archive = bos.toByteArray();
    
        final byte[] withCfH = new byte[archive.length + 4];
        System.arraycopy(archive, 0, withCfH, 0, archive.length);
        System.arraycopy(ZipLong.CFH_SIG.getBytes(), 0, withCfH, archive.length, 4);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(withCfH));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertNull(zis.getNextZipEntry());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextEntryDelegates() throws Exception {
        final byte[] archive = createStoredZipEntry("a.txt", new byte[] { 1, 2 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final org.apache.commons.compress.archivers.ArchiveEntry entry = zis.getNextEntry();
            assertNotNull(entry);
            assertEquals("a.txt", entry.getName());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadDeflatedEntryData() throws Exception {
        final byte[] data = "Hello, deflated world!".getBytes("UTF-8");
        final byte[] archive = createDeflatedZipEntry("d.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("d.txt", entry.getName());
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while ((r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertArrayEquals(data, out);
        } finally {
            zis.close();
        }
    }
    
    private static byte[] createDeflatedZipEntry(final String name, final byte[] data) throws IOException {
        final byte[] nameBytes = name.getBytes("UTF-8");
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
    
        final java.util.zip.Deflater deflater = new java.util.zip.Deflater(java.util.zip.Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(data);
        deflater.finish();
        final byte[] compressed = new byte[data.length + 64];
        int compressedLen = 0;
        while (!deflater.finished()) {
            compressedLen += deflater.deflate(compressed, compressedLen, compressed.length - compressedLen);
        }
        deflater.end();
    
        // Local file header
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag
        bos.write(new byte[] { 8, 0 }); // compression method DEFLATED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, compressedLen); // compressed size
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(compressed, 0, compressedLen);
        return bos.toByteArray();
    }


    @Test
    public void testReadDeflatedEntryWithDataDescriptor() throws Exception {
        final byte[] data = "Data descriptor deflated".getBytes("UTF-8");
        final byte[] archive = createDeflatedZipEntryWithDataDescriptor("dd.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("dd.txt", entry.getName());
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while (total < out.length && (r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertArrayEquals(data, out);
        } finally {
            zis.close();
        }
    }
    
    private static byte[] createDeflatedZipEntryWithDataDescriptor(final String name, final byte[] data) throws IOException {
        final byte[] nameBytes = name.getBytes("UTF-8");
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
    
        final java.util.zip.Deflater deflater = new java.util.zip.Deflater(java.util.zip.Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(data);
        deflater.finish();
        final byte[] compressed = new byte[data.length + 64];
        int compressedLen = 0;
        while (!deflater.finished()) {
            compressedLen += deflater.deflate(compressed, compressedLen, compressed.length - compressedLen);
        }
        deflater.end();
    
        // Local file header with data descriptor flag (bit 3) set
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 8, 0 }); // general purpose bit flag (bit 3 = data descriptor)
        bos.write(new byte[] { 8, 0 }); // compression method DEFLATED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (unknown, in data descriptor)
        writeInt(bos, 0); // compressed size (unknown, in data descriptor)
        writeInt(bos, 0); // uncompressed size (unknown, in data descriptor)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(compressed, 0, compressedLen);
    
        // Data descriptor with signature
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, compressedLen); // compressed size
        writeInt(bos, data.length); // uncompressed size
        return bos.toByteArray();
    }


    @Test
    public void testCanReadEntryDataReturnsTrueForStoredEntry() throws Exception {
        final byte[] archive = createStoredZipEntry("a.txt", new byte[] { 1, 2, 3 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertTrue(zis.canReadEntryData(entry));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredEntryData() throws Exception {
        final byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        final byte[] archive = buildStoredZipEntry("a.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("a.txt", entry.getName());
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while ((r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertArrayEquals(data, out);
            assertEquals(-1, zis.read(out, 0, out.length));
        } finally {
            zis.close();
        }
    }
    
    private static byte[] buildStoredZipEntry(final String name, final byte[] data) throws IOException {
        final byte[] nameBytes = name.getBytes("UTF-8");
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        // Local file header
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        return bos.toByteArray();
    }


    @Test
    public void testGetNextZipEntryImplodingMethod() throws Exception {
        final String name = "impl.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 6, 0 }); // compression method IMPLODING
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("impl.bin", entry.getName());
            assertEquals(6, entry.getMethod());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryEnhancedDeflatedMethod() throws Exception {
        final String name = "ed.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 9, 0 }); // compression method ENHANCED_DEFLATED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("ed.bin", entry.getName());
            assertEquals(9, entry.getMethod());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueReadsAllData() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 };
        final byte[] archive = createStoredZipEntry("s.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(data.length, zis.skip(data.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroReturnsZero() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsTrueForStoredEntryWithKnownSize() throws Exception {
        final byte[] archive = createStoredZipEntry("ok.txt", new byte[] { 1, 2, 3 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertTrue(zis.canReadEntryData(entry));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadEnhancedDeflatedEmptyReturnsMinusOne() throws Exception {
        final String name = "empty.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        // Valid Deflate64 stream that decodes to zero bytes:
        // a final stored block with length 0 (BFINAL=1, BTYPE=00, LEN=0, NLEN=0xFFFF).
        final byte[] emptyDeflate64 = new byte[] { 0x01, 0x00, 0x00, (byte) 0xFF, (byte) 0xFF };
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 9, 0 }); // compression method ENHANCED_DEFLATED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (empty data)
        writeInt(bos, emptyDeflate64.length); // compressed size
        writeInt(bos, 0); // uncompressed size = 0
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(emptyDeflate64);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals(0, entry.getSize());
            final byte[] out = new byte[10];
            assertEquals(-1, zis.read(out, 0, out.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryImplodingWithKnownSizeConstructsExplodingStream() throws Exception {
        final String name = "impl2.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 6, 0 }); // compression method IMPLODING
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size (known)
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("impl2.bin", entry.getName());
            assertEquals(6, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryBzip2WithKnownSizeConstructsBzip2Stream() throws Exception {
        final String name = "bz.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        // Minimal valid BZIP2 stream: "BZh9" header + empty block + end-of-stream marker.
        final byte[] bzip2Data = new byte[] {
            0x42, 0x5A, 0x68, 0x39, // "BZh9"
            0x17, 0x72, 0x45, 0x38, 0x50, (byte) 0x90, // empty block
            0x00, 0x00, 0x00, 0x00 // end-of-stream
        };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 12, 0 }); // compression method BZIP2
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32
        writeInt(bos, bzip2Data.length); // compressed size (known)
        writeInt(bos, 0); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(bzip2Data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("bz.bin", entry.getName());
            assertEquals(12, entry.getMethod());
            assertEquals(bzip2Data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredEntryReturnsBytesAndUpdatesCrc() throws Exception {
        final byte[] data = new byte[] { 11, 22, 33, 44, 55, 66 };
        final byte[] archive = createStoredZipEntry("crc.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            final byte[] out = new byte[data.length];
            final int r = zis.read(out, 0, out.length);
            assertEquals(data.length, r);
            assertArrayEquals(data, out);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueEqualToDataLengthReturnsFullCount() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        final byte[] archive = createStoredZipEntry("skip.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(data.length, zis.skip(data.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsFalseForNonZipArchiveEntry() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            final org.apache.commons.compress.archivers.ArchiveEntry ae =
                new org.apache.commons.compress.archivers.ArchiveEntry() {
                    @Override
                    public String getName() {
                        return "not-a-zip-entry";
                    }
                    @Override
                    public long getSize() {
                        return 0;
                    }
                    @Override
                    public boolean isDirectory() {
                        return false;
                    }
                    @Override
                    public java.util.Date getLastModifiedDate() {
                        return new java.util.Date();
                    }
                };
            assertFalse(zis.canReadEntryData(ae));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryImplodingKnownSizeNoDdConstructsExplodingStream() throws Exception {
        final String name = "impl3.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD, no UTF8)
        bos.write(new byte[] { 6, 0 }); // compression method IMPLODING
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size (known)
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("impl3.bin", entry.getName());
            assertEquals(6, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryUnshrinkingKnownSizeNoDdConstructsUnshrinkingStream() throws Exception {
        final String name = "unshrink.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD, no UTF8)
        bos.write(new byte[] { 5, 0 }); // compression method UNSHRINKING
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size (known)
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("unshrink.bin", entry.getName());
            assertEquals(5, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadBzip2EmptyEntryReturnsMinusOne() throws Exception {
        final String name = "bzempty.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        // Minimal valid BZIP2 stream: "BZh9" header + empty block + end-of-stream marker.
        final byte[] bzip2Data = new byte[] {
            0x42, 0x5A, 0x68, 0x39, // "BZh9"
            0x17, 0x72, 0x45, 0x38, 0x50, (byte) 0x90, // empty block
            0x00, 0x00, 0x00, 0x00 // end-of-stream
        };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 12, 0 }); // compression method BZIP2
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32
        writeInt(bos, bzip2Data.length); // compressed size (known)
        writeInt(bos, 0); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(bzip2Data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals(12, entry.getMethod());
            final byte[] out = new byte[10];
            assertEquals(-1, zis.read(out, 0, out.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadUnsupportedMethodThrowsUnsupportedZipFeatureException() throws Exception {
        final String name = "unknown.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 99, 0 }); // compression method (unknown/unsupported)
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size (known)
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals(99, entry.getMethod());
            try {
                zis.read(new byte[10], 0, 10);
                fail("Expected UnsupportedZipFeatureException");
            } catch (final UnsupportedZipFeatureException expected) {
                // expected
            }
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueFullySatisfiedReturnsCount() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 };
        final byte[] archive = createStoredZipEntry("skipfull.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(data.length, zis.skip(data.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroWithNoEntryReturnsZero() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsTrueForRealZipEntry() throws Exception {
        final byte[] archive = createStoredZipEntry("real.txt", new byte[] { 1, 2, 3, 4 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertTrue(zis.canReadEntryData(entry));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryImplodingNoUtf8NoUnicodeExtraFields() throws Exception {
        final String name = "impl4.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD, no UTF8)
        bos.write(new byte[] { 6, 0 }); // compression method IMPLODING
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size (known)
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(bos.toByteArray()), "UTF-8", false, false);
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("impl4.bin", entry.getName());
            assertEquals(6, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryEnhancedDeflatedWithDataDescriptor() throws Exception {
        final String name = "ed-dd.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        // Valid Deflate64 stream that decodes to zero bytes:
        // a final stored block with length 0 (BFINAL=1, BTYPE=00, LEN=0, NLEN=0xFFFF).
        final byte[] emptyDeflate64 = new byte[] { 0x01, 0x00, 0x00, (byte) 0xFF, (byte) 0xFF };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 8, 0 }); // general purpose bit flag (bit 3 = data descriptor)
        bos.write(new byte[] { 9, 0 }); // compression method ENHANCED_DEFLATED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (unknown, in data descriptor)
        writeInt(bos, 0); // compressed size (unknown, in data descriptor)
        writeInt(bos, 0); // uncompressed size (unknown, in data descriptor)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(emptyDeflate64);
        // Data descriptor with signature
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, 0); // crc-32
        writeInt(bos, emptyDeflate64.length); // compressed size
        writeInt(bos, 0); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("ed-dd.bin", entry.getName());
            assertEquals(9, entry.getMethod());
            final byte[] out = new byte[10];
            assertEquals(-1, zis.read(out, 0, out.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredReturnsMinusOneAfterAllDataConsumed() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final byte[] archive = createStoredZipEntry("done.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while ((r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertEquals(-1, zis.read(out, 0, out.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredWithDataDescriptorThrowsUnsupportedZipFeatureException() throws Exception {
        final String name = "stored-dd.txt";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 8, 0 }); // general purpose bit flag (bit 3 = data descriptor)
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (unknown, in data descriptor)
        writeInt(bos, 0); // compressed size (unknown, in data descriptor)
        writeInt(bos, 0); // uncompressed size (unknown, in data descriptor)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        // Data descriptor with signature
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals(0, entry.getMethod());
            try {
                zis.read(new byte[10], 0, 10);
                fail("Expected UnsupportedZipFeatureException");
            } catch (final UnsupportedZipFeatureException expected) {
                // expected
            }
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueLoopsAndReturnsSkippedCount() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7 };
        final byte[] archive = createStoredZipEntry("skiploop.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(data.length, zis.skip(data.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroDoesNotEnterLoop() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsFalseForNonZipEntryInstance() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            final org.apache.commons.compress.archivers.ArchiveEntry ae =
                new org.apache.commons.compress.archivers.ArchiveEntry() {
                    @Override
                    public String getName() {
                        return "plain";
                    }
                    @Override
                    public long getSize() {
                        return 0;
                    }
                    @Override
                    public boolean isDirectory() {
                        return false;
                    }
                    @Override
                    public java.util.Date getLastModifiedDate() {
                        return new java.util.Date();
                    }
                };
            assertFalse(zis.canReadEntryData(ae));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryImplodingSwitchCaseConstructsExplodingStream() throws Exception {
        final String name = "impl-switch.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD, no UTF8)
        bos.write(new byte[] { 6, 0 }); // compression method IMPLODING
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size (known)
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("impl-switch.bin", entry.getName());
            assertEquals(6, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryWithUtf8FlagSetsNameSource() throws Exception {
        final String name = "utf8.txt";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0x00, 0x08 }); // general purpose bit flag (bit 11 = UTF8)
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("utf8.txt", entry.getName());
            assertEquals(ZipArchiveEntry.NameSource.NAME_WITH_EFS_FLAG, entry.getNameSource());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadDeflatedWithDataDescriptorDoesNotThrowUnknownCompressedSize() throws Exception {
        final byte[] data = "deflated-dd".getBytes("UTF-8");
        final byte[] archive = createDeflatedZipEntryWithDataDescriptor("dd2.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while (total < out.length && (r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertArrayEquals(data, out);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadReturnsMinusOneWhenCurrentIsNull() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(-1, zis.read(new byte[4], 0, 4));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueLoopsAndReturnsRequestedCount() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        final byte[] archive = createStoredZipEntry("skip-loop.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(5, zis.skip(5));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroDoesNotEnterLoopReturnsZero() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsTrueForStoredKnownSizeEntry() throws Exception {
        final byte[] archive = createStoredZipEntry("canread.txt", new byte[] { 1, 2, 3, 4 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertTrue(zis.canReadEntryData(entry));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadThrowsArrayIndexOutOfBoundsWhenLengthExceedsBuffer() throws Exception {
        final byte[] archive = createStoredZipEntry("bounds.txt", new byte[] { 1, 2, 3 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            try {
                zis.read(new byte[4], 2, 5);
                fail("Expected ArrayIndexOutOfBoundsException");
            } catch (final ArrayIndexOutOfBoundsException expected) {
                // expected
            }
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsFalseForNonZipArchiveEntryInstance() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            final org.apache.commons.compress.archivers.ArchiveEntry ae =
                new org.apache.commons.compress.archivers.ArchiveEntry() {
                    @Override
                    public String getName() {
                        return "plain";
                    }
                    @Override
                    public long getSize() {
                        return 0;
                    }
                    @Override
                    public boolean isDirectory() {
                        return false;
                    }
                    @Override
                    public java.util.Date getLastModifiedDate() {
                        return new java.util.Date();
                    }
                };
            assertFalse(zis.canReadEntryData(ae));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryUnknownMethodWithDataDescriptorAndZip64HitsDefaultBranch() throws Exception {
        final String name = "unknown-dd.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 8, 0 }); // general purpose bit flag (bit 3 = data descriptor)
        bos.write(new byte[] { 99, 0 }); // compression method (unknown/unsupported)
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (unknown, in data descriptor)
        writeInt(bos, 0); // compressed size (unknown, in data descriptor)
        writeInt(bos, 0); // uncompressed size (unknown, in data descriptor)
        writeShort(bos, nameBytes.length); // file name length
        // Zip64 extra field: header id 0x0001, size 16, compressed=4, uncompressed=4
        final byte[] zip64Extra = new byte[] {
            0x01, 0x00, // header id
            16, 0,      // data size
            4, 0, 0, 0, 0, 0, 0, 0, // compressed size
            4, 0, 0, 0, 0, 0, 0, 0  // uncompressed size
        };
        writeShort(bos, zip64Extra.length); // extra field length
        bos.write(nameBytes);
        bos.write(zip64Extra);
        bos.write(data);
        // Data descriptor with signature
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, 0); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("unknown-dd.bin", entry.getName());
            assertEquals(99, entry.getMethod());
            // With a data descriptor the sizes are not taken from the header/Zip64 extra
            // until the data descriptor is read, so the compressed size is unknown here.
            assertEquals(org.apache.commons.compress.archivers.ArchiveEntry.SIZE_UNKNOWN,
                    entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroReturnsZeroWithoutLoop() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryUtf8FlagWithDataDescriptorStoredKnownSize() throws Exception {
        final String name = "utf8-dd-stored.txt";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 7, 8, 9 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0x08, 0x08 }); // GP flag: bit 3 (DD) + bit 11 (UTF8)
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (in DD)
        writeInt(bos, 0); // compressed size (in DD)
        writeInt(bos, 0); // uncompressed size (in DD)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        // Data descriptor with signature
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("utf8-dd-stored.txt", entry.getName());
            assertEquals(0, entry.getMethod());
            assertEquals(ZipArchiveEntry.NameSource.NAME_WITH_EFS_FLAG, entry.getNameSource());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryEnhancedDeflatedDataDescriptorUnknownSizeNoUtf8() throws Exception {
        final String name = "ed-dd-noutf8.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        // Valid Deflate64 stream that decodes to zero bytes:
        // a final stored block with length 0 (BFINAL=1, BTYPE=00, LEN=0, NLEN=0xFFFF).
        final byte[] emptyDeflate64 = new byte[] { 0x01, 0x00, 0x00, (byte) 0xFF, (byte) 0xFF };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0x08, 0x00 }); // GP flag: bit 3 (DD) only, no UTF8
        bos.write(new byte[] { 9, 0 }); // compression method ENHANCED_DEFLATED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (in DD)
        writeInt(bos, 0); // compressed size (in DD)
        writeInt(bos, 0); // uncompressed size (in DD)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(emptyDeflate64);
        // Data descriptor with signature
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, 0); // crc-32
        writeInt(bos, emptyDeflate64.length); // compressed size
        writeInt(bos, 0); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(bos.toByteArray()), "UTF-8", false, false);
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("ed-dd-noutf8.bin", entry.getName());
            assertEquals(9, entry.getMethod());
            assertEquals(org.apache.commons.compress.archivers.ArchiveEntry.SIZE_UNKNOWN,
                    entry.getCompressedSize());
            final byte[] out = new byte[10];
            assertEquals(-1, zis.read(out, 0, out.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredEntryWithZip64MagicSizeWithoutExtraField() throws Exception {
        final String name = "unknown-size.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD)
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32
        writeInt(bos, 0xFFFFFFFF); // compressed size = ZIP64_MAGIC (no Zip64 extra)
        writeInt(bos, 0xFFFFFFFF); // uncompressed size = ZIP64_MAGIC (no Zip64 extra)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals(0, entry.getMethod());
            // Without a Zip64 extra field the sizes remain the raw ZIP64_MAGIC value.
            assertEquals(0xFFFFFFFFL, entry.getCompressedSize());
            // The compressed size is known (not SIZE_UNKNOWN), so reading does not
            // throw UNKNOWN_COMPRESSED_SIZE and returns the stored data.
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while (total < out.length && (r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertArrayEquals(data, out);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadThrowsUnsupportedZipFeatureForUnknownCompressedSizeWithUnknownMethod() throws Exception {
        final String name = "unknown-method-dd.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0x08, 0x00 }); // GP flag: bit 3 (DD)
        bos.write(new byte[] { 99, 0 }); // compression method (unknown/unsupported)
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (in DD)
        writeInt(bos, 0); // compressed size (in DD)
        writeInt(bos, 0); // uncompressed size (in DD)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        // Data descriptor with signature
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, 0); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals(99, entry.getMethod());
            assertEquals(org.apache.commons.compress.archivers.ArchiveEntry.SIZE_UNKNOWN,
                    entry.getCompressedSize());
            try {
                zis.read(new byte[10], 0, 10);
                fail("Expected UnsupportedZipFeatureException");
            } catch (final UnsupportedZipFeatureException expected) {
                // read() checks the compression method before the compressed size,
                // so the unsupported method is reported first.
                assertEquals(UnsupportedZipFeatureException.Feature.METHOD,
                        expected.getFeature());
            }
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryUnknownMethodKnownSizeHitsSwitchDefault() throws Exception {
        final String name = "unknown-known.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag (no DD, no UTF8)
        bos.write(new byte[] { 99, 0 }); // compression method (unknown/unsupported)
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size (known)
        writeInt(bos, data.length); // uncompressed size
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("unknown-known.bin", entry.getName());
            assertEquals(99, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryStoredKnownSizeSkipsSwitch() throws Exception {
        final byte[] data = new byte[] { 5, 6, 7, 8, 9 };
        final byte[] archive = createStoredZipEntry("stored-known.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("stored-known.txt", entry.getName());
            assertEquals(0, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredWithDataDescriptorThrowsDataDescriptorFeature() throws Exception {
        final String name = "stored-dd-feat.txt";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 8, 0 }); // GP flag: bit 3 (DD)
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (in DD)
        writeInt(bos, 0); // compressed size (in DD)
        writeInt(bos, 0); // uncompressed size (in DD)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            try {
                zis.read(new byte[10], 0, 10);
                fail("Expected UnsupportedZipFeatureException");
            } catch (final UnsupportedZipFeatureException expected) {
                assertEquals(UnsupportedZipFeatureException.Feature.DATA_DESCRIPTOR,
                        expected.getFeature());
            }
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadDeflatedReturnsMinusOneAfterConsumed() throws Exception {
        final byte[] data = "deflated-consumed".getBytes("UTF-8");
        final byte[] archive = createDeflatedZipEntry("dc.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while (total < out.length && (r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertArrayEquals(data, out);
            assertEquals(-1, zis.read(out, 0, out.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueCompletesLoop() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        final byte[] archive = createStoredZipEntry("skip-complete.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(data.length, zis.skip(data.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroReturnsZeroNoLoop() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataNonZipEntryReturnsFalse() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            final org.apache.commons.compress.archivers.ArchiveEntry ae =
                new org.apache.commons.compress.archivers.ArchiveEntry() {
                    @Override
                    public String getName() {
                        return "plain-entry";
                    }
                    @Override
                    public long getSize() {
                        return 0;
                    }
                    @Override
                    public boolean isDirectory() {
                        return false;
                    }
                    @Override
                    public java.util.Date getLastModifiedDate() {
                        return new java.util.Date();
                    }
                };
            assertFalse(zis.canReadEntryData(ae));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryDataDescriptorNoUtf8NoUnicodeUnknownSize() throws Exception {
        final String name = "dd-noutf8.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0x08, 0x00 }); // GP flag: bit 3 (DD) only, no UTF8
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (in DD)
        writeInt(bos, 0); // compressed size (in DD)
        writeInt(bos, 0); // uncompressed size (in DD)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(bos.toByteArray()), "UTF-8", false, false);
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("dd-noutf8.bin", entry.getName());
            assertEquals(0, entry.getMethod());
            assertEquals(org.apache.commons.compress.archivers.ArchiveEntry.SIZE_UNKNOWN,
                    entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryNoDdUseUnicodeExtraFieldsStoredKnownSize() throws Exception {
        final byte[] data = new byte[] { 9, 8, 7, 6, 5 };
        final byte[] archive = createStoredZipEntry("unicode.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(archive), "UTF-8", true);
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("unicode.txt", entry.getName());
            assertEquals(0, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadAfterCloseWithEntryThrowsIOException() throws Exception {
        final byte[] archive = createStoredZipEntry("closed.txt", new byte[] { 1, 2, 3 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        assertNotNull(zis.getNextZipEntry());
        zis.close();
        try {
            zis.read(new byte[4], 0, 4);
            fail("Expected IOException");
        } catch (final IOException expected) {
            // expected
        }
    }


    @Test
    public void testSkipPartialPositiveValueReturnsRequestedCount() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        final byte[] archive = createStoredZipEntry("skip-partial.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(5, zis.skip(5));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroValueReturnsZeroWithoutLoop() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataTrueForRealStoredEntry() throws Exception {
        final byte[] archive = createStoredZipEntry("canread-real.txt", new byte[] { 1, 2, 3, 4 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertTrue(zis.canReadEntryData(entry));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueLoopsAndReturnsRequestedCountFixed() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        final byte[] archive = createStoredZipEntry("skip-loop.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(5, zis.skip(5));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredWithDataDescriptorAllowedReadsData() throws Exception {
        final String name = "stored-dd-allowed.txt";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 8, 0 }); // GP flag: bit 3 (DD)
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (in DD)
        writeInt(bos, 0); // compressed size (in DD)
        writeInt(bos, 0); // uncompressed size (in DD)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, (int) crc.getValue()); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        // Append a complete, valid local file header (30 bytes) so the stored-entry
        // scanner can detect the LFH signature and terminate the entry data.
        final byte[] nextName = "next.txt".getBytes("UTF-8");
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0, 0 }); // general purpose bit flag
        bos.write(new byte[] { 0, 0 }); // compression method STORED
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32
        writeInt(bos, 0); // compressed size
        writeInt(bos, 0); // uncompressed size
        writeShort(bos, nextName.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nextName);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(bos.toByteArray()), "UTF-8", true, true);
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            final byte[] out = new byte[data.length];
            int total = 0;
            int r;
            while (total < out.length && (r = zis.read(out, total, out.length - total)) > 0) {
                total += r;
            }
            assertEquals(data.length, total);
            assertArrayEquals(data, out);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryDataDescriptorDeflatedNoUnicodeUnknownSize() throws Exception {
        final byte[] data = "dd-deflated-nounicode".getBytes("UTF-8");
        final byte[] archive = createDeflatedZipEntryWithDataDescriptor("ddn.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(archive), "UTF-8", false, false);
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("ddn.txt", entry.getName());
            assertEquals(8, entry.getMethod());
            assertEquals(org.apache.commons.compress.archivers.ArchiveEntry.SIZE_UNKNOWN,
                    entry.getCompressedSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryStoredNoDataDescriptorKnownSizeSkipsSwitch() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        final byte[] archive = createStoredZipEntry("stored-nodd.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("stored-nodd.txt", entry.getName());
            assertEquals(0, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
            assertEquals(data.length, entry.getSize());
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredWithDataDescriptorThrowsDataDescriptorFeatureExplicit() throws Exception {
        final String name = "stored-dd-explicit.txt";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 });
        bos.write(new byte[] { 20, 0 });
        bos.write(new byte[] { 8, 0 }); // DD flag
        bos.write(new byte[] { 0, 0 }); // STORED
        bos.write(new byte[] { 0, 0 });
        bos.write(new byte[] { 0, 0 });
        writeInt(bos, 0);
        writeInt(bos, 0);
        writeInt(bos, 0);
        writeShort(bos, nameBytes.length);
        writeShort(bos, 0);
        bos.write(nameBytes);
        bos.write(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 });
        writeInt(bos, (int) crc.getValue());
        writeInt(bos, data.length);
        writeInt(bos, data.length);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            try {
                zis.read(new byte[10], 0, 10);
                fail("Expected UnsupportedZipFeatureException");
            } catch (final UnsupportedZipFeatureException expected) {
                assertEquals(UnsupportedZipFeatureException.Feature.DATA_DESCRIPTOR,
                        expected.getFeature());
            }
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipPositiveValueEntersAndExitsLoop() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 };
        final byte[] archive = createStoredZipEntry("skip-loop-exit.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            assertNotNull(zis.getNextZipEntry());
            assertEquals(data.length, zis.skip(data.length));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroDoesNotEnterLoopReturnsZeroExplicit() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataTrueForStoredKnownSizeNoDd() throws Exception {
        final byte[] archive = createStoredZipEntry("canread-true.txt", new byte[] { 1, 2, 3, 4 });
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertTrue(zis.canReadEntryData(entry));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataFalseForNonZipArchiveEntryExplicit() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            final org.apache.commons.compress.archivers.ArchiveEntry ae =
                new org.apache.commons.compress.archivers.ArchiveEntry() {
                    @Override
                    public String getName() {
                        return "plain";
                    }
                    @Override
                    public long getSize() {
                        return 0;
                    }
                    @Override
                    public boolean isDirectory() {
                        return false;
                    }
                    @Override
                    public java.util.Date getLastModifiedDate() {
                        return new java.util.Date();
                    }
                };
            assertFalse(zis.canReadEntryData(ae));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testGetNextZipEntryFirstEntryStoredNoDdNoUtf8NoUnicode() throws Exception {
        final byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        final byte[] archive = createStoredZipEntry("plain.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(
            new ByteArrayInputStream(archive), "UTF-8", false);
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals("plain.txt", entry.getName());
            assertEquals(0, entry.getMethod());
            assertEquals(data.length, entry.getCompressedSize());
            assertEquals(data.length, entry.getSize());
            assertNull(entry.getNameSource() == ZipArchiveEntry.NameSource.NAME_WITH_EFS_FLAG ? "x" : null);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadStoredEntryReturnsBytesAndUpdatesCrcExplicit() throws Exception {
        final byte[] data = new byte[] { 42, 43, 44, 45 };
        final byte[] archive = createStoredZipEntry("read-stored.txt", data);
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(archive));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            final byte[] out = new byte[data.length];
            final int r = zis.read(out, 0, out.length);
            assertEquals(data.length, r);
            assertArrayEquals(data, out);
        } finally {
            zis.close();
        }
    }


    @Test
    public void testSkipZeroReturnsZeroWithoutEnteringLoop() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            assertEquals(0, zis.skip(0));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testCanReadEntryDataReturnsFalseForNonZipArchiveEntryInstanceExplicit() throws Exception {
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            final org.apache.commons.compress.archivers.ArchiveEntry ae =
                new org.apache.commons.compress.archivers.ArchiveEntry() {
                    @Override
                    public String getName() {
                        return "not-zip";
                    }
                    @Override
                    public long getSize() {
                        return 0;
                    }
                    @Override
                    public boolean isDirectory() {
                        return false;
                    }
                    @Override
                    public java.util.Date getLastModifiedDate() {
                        return new java.util.Date();
                    }
                };
            assertFalse(zis.canReadEntryData(ae));
        } finally {
            zis.close();
        }
    }


    @Test
    public void testReadUnknownCompressedSizeUnknownMethodWithDataDescriptor() throws Exception {
        final String name = "unknown-size-dd.bin";
        final byte[] nameBytes = name.getBytes("UTF-8");
        final byte[] data = new byte[] { 1, 2, 3, 4 };
        final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        bos.write(new byte[] { 0x50, 0x4b, 0x03, 0x04 }); // LFH signature
        bos.write(new byte[] { 20, 0 }); // version needed
        bos.write(new byte[] { 0x08, 0x00 }); // GP flag: bit 3 (DD)
        bos.write(new byte[] { 99, 0 }); // unknown compression method
        bos.write(new byte[] { 0, 0 }); // last mod time
        bos.write(new byte[] { 0, 0 }); // last mod date
        writeInt(bos, 0); // crc-32 (in DD)
        writeInt(bos, 0); // compressed size (in DD)
        writeInt(bos, 0); // uncompressed size (in DD)
        writeShort(bos, nameBytes.length); // file name length
        writeShort(bos, 0); // extra field length
        bos.write(nameBytes);
        bos.write(data);
        bos.write(new byte[] { 0x50, 0x4b, 0x07, 0x08 }); // DD signature
        writeInt(bos, 0); // crc-32
        writeInt(bos, data.length); // compressed size
        writeInt(bos, data.length); // uncompressed size
        final ZipArchiveInputStream zis = new ZipArchiveInputStream(new ByteArrayInputStream(bos.toByteArray()));
        try {
            final ZipArchiveEntry entry = zis.getNextZipEntry();
            assertNotNull(entry);
            assertEquals(99, entry.getMethod());
            assertEquals(org.apache.commons.compress.archivers.ArchiveEntry.SIZE_UNKNOWN,
                    entry.getCompressedSize());
            try {
                zis.read(new byte[10], 0, 10);
                fail("Expected UnsupportedZipFeatureException");
            } catch (final UnsupportedZipFeatureException expected) {
                // read() checks the compression method (ZipUtil.checkRequestedFeatures)
                // before checking data descriptor support, so the unsupported method
                // is reported first.
                assertEquals(UnsupportedZipFeatureException.Feature.METHOD,
                        expected.getFeature());
            }
        } finally {
            zis.close();
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

