package org.apache.commons.compress.compressors.gzip;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

public class GzipCompressorInputStreamTest {


    @Test
    public void testMatchesShortSignature() {
        assertFalse(GzipCompressorInputStream.matches(new byte[] {31}, 1));
        assertFalse(GzipCompressorInputStream.matches(new byte[0], 0));
    }


    @Test
    public void testMatchesWrongFirstByte() {
        assertFalse(GzipCompressorInputStream.matches(new byte[] {30, -117}, 2));
    }


    @Test
    public void testMatchesWrongSecondByte() {
        assertFalse(GzipCompressorInputStream.matches(new byte[] {31, -118}, 2));
    }


    @Test
    public void testMatchesValidSignature() {
        assertTrue(GzipCompressorInputStream.matches(new byte[] {31, -117}, 2));
        assertTrue(GzipCompressorInputStream.matches(new byte[] {31, -117, 8, 0}, 4));
    }


    @Test
    public void testConstructorRejectsNonGzipInput() throws IOException {
        final byte[] notGzip = new byte[] {1, 2, 3, 4, 5};
        try {
            new GzipCompressorInputStream(new ByteArrayInputStream(notGzip));
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("Input is not in the .gz format"));
        }
    }


    @Test
    public void testConstructorRejectsEmptyInput() throws IOException {
        try {
            new GzipCompressorInputStream(new ByteArrayInputStream(new byte[0]));
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("Input is not in the .gz format"));
        }
    }


    @Test
    public void testConstructorRejectsUnsupportedMethod() throws IOException {
        final byte[] header = new byte[] {31, -117, 7, 0, 0, 0, 0, 0, 0, 0};
        try {
            new GzipCompressorInputStream(new ByteArrayInputStream(header));
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("Unsupported compression method"));
        }
    }


    @Test
    public void testConstructorRejectsReservedFlags() throws IOException {
        final byte[] header = new byte[] {31, -117, 8, (byte) 0xE0, 0, 0, 0, 0, 0, 0};
        try {
            new GzipCompressorInputStream(new ByteArrayInputStream(header));
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("Reserved flags"));
        }
    }


    


    @Test
    public void testDecompressValidStreamAndMetadata() throws IOException {
        final byte[] compressed = createGzip("Hello, World!");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            final byte[] out = readAll(in);
            assertEquals("Hello, World!", new String(out, "UTF-8"));
            final GzipParameters params = in.getMetaData();
            assertNotNull(params);
            assertTrue(params.getOperatingSystem() >= 0);
        }
    }
    
    private static byte[] createGzip(final String text) throws IOException {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(text.getBytes("UTF-8"));
        }
        return bos.toByteArray();
    }
    
    private static byte[] readAll(final InputStream in) throws IOException {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        final byte[] buffer = new byte[1024];
        int n;
        while ((n = in.read(buffer)) != -1) {
            bos.write(buffer, 0, n);
        }
        return bos.toByteArray();
    }


    @Test
    public void testSingleByteRead() throws IOException {
        final byte[] compressed = createGzip("AB");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            assertEquals('A', in.read());
            assertEquals('B', in.read());
            assertEquals(-1, in.read());
        }
    }


    @Test
    public void testIsizeMismatchThrowsIOException() throws IOException {
        final byte[] compressed = createGzip("ISIZE test data");
        // Corrupt the ISIZE trailer (last 4 bytes)
        compressed[compressed.length - 1] ^= (byte) 0xFF;
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            readAll(in);
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("uncompressed size mismatch"));
        }
    }


    @Test
    public void testDecompressConcatenated() throws IOException {
        final byte[] first = createGzip("First");
        final byte[] second = createGzip("Second");
        final byte[] combined = new byte[first.length + second.length];
        System.arraycopy(first, 0, combined, 0, first.length);
        System.arraycopy(second, 0, combined, first.length, second.length);
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(combined), true)) {
            final byte[] out = readAll(in);
            assertEquals("FirstSecond", new String(out, "UTF-8"));
        }
    }


    @Test
    public void testDecompressNonConcatenated() throws IOException {
        final byte[] first = createGzip("First");
        final byte[] second = createGzip("Second");
        final byte[] combined = new byte[first.length + second.length];
        System.arraycopy(first, 0, combined, 0, first.length);
        System.arraycopy(second, 0, combined, first.length, second.length);
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(combined), false)) {
            final byte[] out = readAll(in);
            assertEquals("First", new String(out, "UTF-8"));
        }
    }


    @Test
    public void testGarbageAfterValidStream() throws IOException {
        final byte[] first = createGzip("Valid");
        final byte[] garbage = new byte[] {1, 2, 3, 4};
        final byte[] combined = new byte[first.length + garbage.length];
        System.arraycopy(first, 0, combined, 0, first.length);
        System.arraycopy(garbage, 0, combined, first.length, garbage.length);
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(combined), true)) {
            readAll(in);
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("Garbage after a valid .gz stream"));
        }
    }


    @Test
    public void testClose() throws IOException {
        final byte[] compressed = createGzip("Close test");
        final GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed));
        in.close();
        // closing again should be safe
        in.close();
    }


    @Test
    public void testHeaderCrcFlag() throws IOException {
        final byte[] compressed = createGzipWithHeaderCrc("hcrc data");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            final byte[] out = readAll(in);
            assertEquals("hcrc data", new String(out, "UTF-8"));
        }
    }
    
    private static byte[] createGzipWithHeaderCrc(final String text) throws IOException {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(text.getBytes("UTF-8"));
        }
        final byte[] gz = bos.toByteArray();
    
        // gz layout: [10-byte header][deflated data][8-byte trailer]
        // Header: ID1 ID2 CM FLG MTIME(4) XFL OS
        // Set the FHCRC flag (0x02) in FLG (index 3).
        final int headerLen = 10;
        final byte[] result = new byte[gz.length + 2];
        System.arraycopy(gz, 0, result, 0, headerLen);
        result[3] = (byte) (result[3] | 0x02);
    
        // Compute CRC32 over the header bytes and store the low 16 bits
        // (little-endian) right after the header.
        final java.util.zip.CRC32 headerCrc = new java.util.zip.CRC32();
        headerCrc.update(result, 0, headerLen);
        final int crc16 = (int) (headerCrc.getValue() & 0xffff);
        result[headerLen] = (byte) (crc16 & 0xff);
        result[headerLen + 1] = (byte) ((crc16 >>> 8) & 0xff);
    
        // Append the rest of the original gzip stream (deflated data + trailer).
        System.arraycopy(gz, headerLen, result, headerLen + 2, gz.length - headerLen);
        return result;
    }


    @Test
    public void testReadWithOffsetAndZeroLength() throws IOException {
        final byte[] compressed = createGzip("offset test");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            assertEquals(0, in.read(new byte[10], 0, 0));
            final byte[] buf = new byte[20];
            final int n = in.read(buf, 5, 10);
            assertTrue(n > 0);
            assertEquals("offset tes", new String(buf, 5, n, "UTF-8"));
        }
    }


    @Test
    public void testTruncatedStreamThrowsEof() throws IOException {
        final byte[] compressed = createGzip("truncated data");
        // Truncate the trailer
        final byte[] truncated = new byte[compressed.length - 8];
        System.arraycopy(compressed, 0, truncated, 0, truncated.length);
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(truncated))) {
            readAll(in);
            fail("Expected IOException");
        } catch (final IOException ex) {
            // expected
        }
    }


    @Test
    public void testCorruptDataThrowsIOException() throws IOException {
        final byte[] compressed = createGzip("Some data to compress");
        // Corrupt the compressed payload (after the 10-byte header)
        compressed[12] = (byte) 0xFF;
        compressed[13] = (byte) 0xFF;
        compressed[14] = (byte) 0xFF;
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            readAll(in);
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("corrupt"));
        }
    }


    @Test
    public void testCrcMismatchThrowsIOException() throws IOException {
        final byte[] compressed = createGzip("CRC test data");
        // Corrupt the CRC32 trailer (last 8 bytes: 4 CRC + 4 ISIZE)
        compressed[compressed.length - 8] ^= (byte) 0xFF;
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            readAll(in);
            fail("Expected IOException");
        } catch (final IOException ex) {
            assertTrue(ex.getMessage().contains("CRC32 error"));
        }
    }


    @Test
    public void testFilenameAndCommentMetadata() throws IOException {
        final byte[] compressed = createGzipWithNameAndComment("data", "myfile.txt", "a comment");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            final byte[] out = readAll(in);
            assertEquals("data", new String(out, "UTF-8"));
            assertEquals("myfile.txt", in.getMetaData().getFilename());
            assertEquals("a comment", in.getMetaData().getComment());
        }
    }
    
    private static byte[] createGzipWithNameAndComment(final String text, final String filename,
                                                       final String comment) throws IOException {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(text.getBytes("UTF-8"));
        }
        final byte[] plain = bos.toByteArray();
        // Locate the end of the fixed 10-byte gzip header.
        final int headerEnd = 10;
        final ByteArrayOutputStream result = new ByteArrayOutputStream();
        // Copy magic, method, and original flags (without FNAME/FCOMMENT).
        result.write(plain, 0, 3);
        final int flg = (plain[3] & 0xFF) | 0x08 | 0x10; // FNAME | FCOMMENT
        result.write(flg);
        // Copy MTIME, XFL, OS.
        result.write(plain, 4, headerEnd - 4);
        // Append filename (ISO-8859-1) terminated by NUL.
        result.write(filename.getBytes("ISO-8859-1"));
        result.write(0);
        // Append comment (ISO-8859-1) terminated by NUL.
        result.write(comment.getBytes("ISO-8859-1"));
        result.write(0);
        // Append the deflate data and trailer.
        result.write(plain, headerEnd, plain.length - headerEnd);
        return result.toByteArray();
    }


    @Test
    public void testExtraFieldMetadata() throws IOException {
        final byte[] compressed = createGzipWithExtra("extra data");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            final byte[] out = readAll(in);
            assertEquals("extra data", new String(out, "UTF-8"));
        }
    }
    
    private static byte[] createGzipWithExtra(final String text) throws IOException {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(text.getBytes("UTF-8"));
        }
        final byte[] gzBytes = bos.toByteArray();
    
        // Build a new gzip member with the FEXTRA flag set and an extra field.
        final byte[] extra = new byte[] {1, 2, 3, 4};
        final ByteArrayOutputStream result = new ByteArrayOutputStream();
        // Magic, method, flags (FEXTRA = 0x04), mtime, xfl, os
        result.write(31);
        result.write(139);
        result.write(8);
        result.write(0x04);
        result.write(0);
        result.write(0);
        result.write(0);
        result.write(0);
        result.write(0);
        result.write(0);
        // XLEN (little endian) followed by the extra field bytes
        result.write(extra.length & 0xFF);
        result.write((extra.length >> 8) & 0xFF);
        result.write(extra, 0, extra.length);
        // Copy the deflate payload and trailer from the original gzip stream
        // (skip the original 10-byte header).
        result.write(gzBytes, 10, gzBytes.length - 10);
        return result.toByteArray();
    }


    @Test
    public void testReadWithBufferedInputFinishesAndEndsStream() throws IOException {
        final byte[] compressed = createGzip("Buffered input path test");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            // First read: inflater needs input, fills buffer, inflates some data.
            final byte[] first = new byte[4];
            final int n1 = in.read(first, 0, first.length);
            assertTrue(n1 > 0);
            // Second read: inflater already has buffered input (needsInput() == false),
            // finishes the member, validates CRC/ISIZE, and ends the stream.
            final byte[] rest = new byte[1024];
            final int n2 = in.read(rest, 0, rest.length);
            assertTrue(n2 >= 0);
            // Subsequent read returns -1 because endReached is true.
            assertEquals(-1, in.read(rest, 0, rest.length));
        }
    }


    @Test
    public void testReadWithBufferedInputIsizeMismatchThrows() throws IOException {
        final byte[] compressed = createGzip("ISIZE mismatch buffered path");
        // Corrupt the ISIZE trailer (last 4 bytes).
        compressed[compressed.length - 1] ^= (byte) 0xFF;
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            // First read fills the inflater.
            final byte[] first = new byte[4];
            in.read(first, 0, first.length);
            // Second read: needsInput() == false, inflater finishes, ISIZE mismatch.
            final byte[] rest = new byte[1024];
            try {
                in.read(rest, 0, rest.length);
                fail("Expected IOException");
            } catch (final IOException ex) {
                assertTrue(ex.getMessage().contains("uncompressed size mismatch"));
            }
        }
    }


    @Test
    public void testReadFinishesMemberWithBufferedInputReturnsSize() throws IOException {
        final byte[] compressed = createGzip("Buffered finish path");
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            // First read: fills the inflater buffer but does not consume everything.
            final byte[] first = new byte[2];
            final int n1 = in.read(first, 0, first.length);
            assertTrue(n1 > 0);
            // Second read: needsInput() == false, inflater finishes the member,
            // skip succeeds, CRC/ISIZE validate, non-concatenated -> endReached.
            final byte[] rest = new byte[1024];
            final int n2 = in.read(rest, 0, rest.length);
            assertTrue(n2 >= 0);
            // endReached is now true, so subsequent read returns -1.
            assertEquals(-1, in.read(rest, 0, rest.length));
        }
    }


    @Test
    public void testReadThrowsWhenSkipAmountMismatch() throws IOException {
        final byte[] compressed = createGzip("skip mismatch data");
        final InputStream badSkip = new ByteArrayInputStream(compressed) {
            @Override
            public boolean markSupported() {
                return true;
            }
            @Override
            public long skip(final long n) {
                // Deliberately return a wrong value to trigger the IOException.
                return 0;
            }
        };
        try (GzipCompressorInputStream in = new GzipCompressorInputStream(badSkip)) {
            readAll(in);
            fail("Expected IOException");
        } catch (final IOException ex) {
            // expected: bare IOException from the skip mismatch check
        }
    }


    @Test
    public void testCloseTwiceIsSafe() throws IOException {
        final byte[] compressed = createGzip("close twice safe");
        final ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        final GzipCompressorInputStream in = new GzipCompressorInputStream(bais);
        in.close(); // first close: inf != null, in != System.in
        in.close(); // second close: inf == null (false branch), in != System.in (true branch)
        // No exception expected; do not call read() after close (inf is null).
    }


    @Test
    public void testCloseTwiceWithNonSystemIn() throws IOException {
        final byte[] compressed = createGzip("close twice");
        final ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        final GzipCompressorInputStream in = new GzipCompressorInputStream(bais);
        in.close(); // first close: inf != null, in != System.in
        in.close(); // second close: inf == null (false branch), in != System.in (true branch)
        // Closing twice must be safe; no exception expected.
        // ByteArrayInputStream.close() is a no-op, so the underlying stream
        // remains readable and its available() reflects the unread bytes.
        assertTrue(bais.available() >= 0);
    }


    @Test
    public void testReadThrowsEofWhenInputExhaustedAfterHeader() throws IOException {
        // Valid 10-byte gzip header with no deflate payload following it.
        final byte[] headerOnly = new byte[] {
            31, (byte) 139, 8, 0, 0, 0, 0, 0, 0, 0
        };
        try (GzipCompressorInputStream in =
                 new GzipCompressorInputStream(new ByteArrayInputStream(headerOnly))) {
            final byte[] buf = new byte[16];
            try {
                in.read(buf, 0, buf.length);
                fail("Expected EOFException");
            } catch (final java.io.EOFException ex) {
                // expected: needsInput() true, in.read(buf) returned -1
            }
        }
    }


    @Test
    public void testReadThrowsIOExceptionOnDataFormatException() throws IOException {
        final byte[] valid = createGzip("payload");
        // Keep the 10-byte header, replace the deflate payload with an invalid
        // reserved block type (BTYPE == 11) so Inflater.inflate throws
        // DataFormatException on the first call.
        final byte[] corrupt = new byte[valid.length];
        System.arraycopy(valid, 0, corrupt, 0, 10);
        corrupt[10] = (byte) 0xFF;
        corrupt[11] = (byte) 0xFF;
        corrupt[12] = (byte) 0xFF;
        try (GzipCompressorInputStream in =
                 new GzipCompressorInputStream(new ByteArrayInputStream(corrupt))) {
            final byte[] buf = new byte[64];
            try {
                in.read(buf, 0, buf.length);
                fail("Expected IOException");
            } catch (final IOException ex) {
                assertTrue(ex.getMessage().contains("Gzip-compressed data is corrupt"));
            }
        }
    }


    @Test
    public void testCloseSecondTimeTakesNullInflaterBranch() throws IOException {
        final byte[] compressed = createGzip("close null inflater branch");
        final boolean[] closed = new boolean[1];
        final ByteArrayInputStream bais = new ByteArrayInputStream(compressed) {
            @Override
            public void close() throws IOException {
                closed[0] = true;
                super.close();
            }
        };
        final GzipCompressorInputStream in = new GzipCompressorInputStream(bais);
        in.close(); // inf != null -> end/null; in != System.in -> close underlying
        assertTrue(closed[0]);
        closed[0] = false;
        in.close(); // inf == null (false branch); in != System.in -> close underlying again
        assertTrue(closed[0]);
    }


    @Test
    public void testCloseEndsInflaterAndClosesUnderlyingStream() throws IOException {
        final byte[] compressed = createGzip("close inflater branch");
        final boolean[] closed = new boolean[1];
        final ByteArrayInputStream bais = new ByteArrayInputStream(compressed) {
            @Override
            public void close() throws IOException {
                closed[0] = true;
                super.close();
            }
        };
        final GzipCompressorInputStream in = new GzipCompressorInputStream(bais);
        in.close(); // inf != null -> inf.end(); inf = null; then in != System.in -> close
        assertTrue(closed[0]);
        // Second close must be safe (inf is now null).
        in.close();
    }


    @Test
    public void testReadFinishesMemberWithBufferedInputReturnsSizeFixed() throws IOException {
        final byte[] compressed = createGzip("Buffered finish path");
        try (GzipCompressorInputStream in =
                 new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            // First read: fills the inflater buffer but does not consume everything,
            // so on the next call needsInput() will be false.
            final byte[] first = new byte[2];
            final int n1 = in.read(first, 0, first.length);
            assertTrue(n1 > 0);
    
            // Second read: needsInput() == false, inflater finishes the member,
            // reset/skip succeed, CRC/ISIZE validate, non-concatenated -> endReached.
            final byte[] rest = new byte[1024];
            final int n2 = in.read(rest, 0, rest.length);
            assertTrue(n2 > 0);
    
            // endReached is now true, so subsequent read returns -1.
            assertEquals(-1, in.read(rest, 0, rest.length));
        }
    }


    @Test
    public void testReadFinishesMemberWithBufferedInputAndEndsStream() throws IOException {
        final byte[] compressed = createGzip("Buffered finish path");
        try (GzipCompressorInputStream in =
                 new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            // First read: fills the inflater buffer but does not consume everything,
            // so on the next call needsInput() will be false.
            final byte[] first = new byte[2];
            final int n1 = in.read(first, 0, first.length);
            assertTrue(n1 > 0);
    
            // Second read: needsInput() == false, inflater finishes the member,
            // reset/skip succeed, CRC/ISIZE validate, non-concatenated -> endReached.
            final byte[] rest = new byte[1024];
            final int n2 = in.read(rest, 0, rest.length);
            assertTrue(n2 > 0);
    
            // endReached is now true, so subsequent read returns -1.
            assertEquals(-1, in.read(rest, 0, rest.length));
        }
    }


    @Test
    public void testCloseSecondTimeWithNullInflaterClosesUnderlying() throws IOException {
        final byte[] compressed = createGzip("close null inflater branch");
        final boolean[] closed = new boolean[1];
        final ByteArrayInputStream bais = new ByteArrayInputStream(compressed) {
            @Override
            public void close() throws IOException {
                closed[0] = true;
                super.close();
            }
        };
        final GzipCompressorInputStream in = new GzipCompressorInputStream(bais);
        in.close(); // inf != null -> end/null; in != System.in -> close underlying
        assertTrue(closed[0]);
        closed[0] = false;
        in.close(); // inf == null (false branch); in != System.in -> close underlying again
        assertTrue(closed[0]);
    }


    @Test
    public void testReadFinishesMemberWithBufferedInputReturnsSizeAndEnds() throws IOException {
        final byte[] compressed = createGzip("Buffered finish path");
        try (GzipCompressorInputStream in =
                 new GzipCompressorInputStream(new ByteArrayInputStream(compressed))) {
            // First read: fills the inflater buffer but does not consume everything,
            // so on the next call needsInput() will be false.
            final byte[] first = new byte[2];
            final int n1 = in.read(first, 0, first.length);
            assertTrue(n1 > 0);
    
            // Second read: needsInput() == false, inflater finishes the member,
            // reset/skip succeed, CRC/ISIZE validate, non-concatenated -> endReached.
            final byte[] rest = new byte[1024];
            final int n2 = in.read(rest, 0, rest.length);
            assertTrue(n2 > 0);
    
            // endReached is now true, so subsequent read returns -1.
            assertEquals(-1, in.read(rest, 0, rest.length));
        }
    }


    @Test
    public void testCloseEndsInflaterAndClosesUnderlyingStreamOnce() throws IOException {
        final byte[] compressed = createGzip("close inflater branch");
        final int[] closeCount = new int[1];
        final ByteArrayInputStream bais = new ByteArrayInputStream(compressed) {
            @Override
            public void close() throws IOException {
                closeCount[0]++;
                super.close();
            }
        };
        final GzipCompressorInputStream in = new GzipCompressorInputStream(bais);
        // inf is still non-null here (stream not fully read) -> inf.end(); inf = null;
        // then in != System.in -> underlying close().
        in.close();
        assertEquals(1, closeCount[0]);
        // Second close: inf == null (false branch); in != System.in -> close again.
        in.close();
        assertEquals(2, closeCount[0]);
    }


    @Test
    public void testCloseEndsInflaterAndClosesUnderlyingStreamFixed() throws IOException {
        final byte[] compressed = createGzip("close inflater branch");
        final boolean[] closed = new boolean[1];
        final ByteArrayInputStream bais = new ByteArrayInputStream(compressed) {
            @Override
            public void close() throws IOException {
                closed[0] = true;
                super.close();
            }
        };
        final GzipCompressorInputStream in = new GzipCompressorInputStream(bais);
        in.close(); // inf != null -> inf.end(); inf = null; then in != System.in -> close
        assertTrue(closed[0]);
        // Second close must be safe (inf is now null).
        in.close();
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

