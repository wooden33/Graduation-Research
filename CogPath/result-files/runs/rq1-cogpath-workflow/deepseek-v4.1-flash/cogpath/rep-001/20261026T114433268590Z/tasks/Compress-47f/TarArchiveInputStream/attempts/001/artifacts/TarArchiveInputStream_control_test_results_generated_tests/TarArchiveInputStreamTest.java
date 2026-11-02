package org.apache.commons.compress.archivers.tar;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;

public class TarArchiveInputStreamTest {


    @Test
    public void testDefaultConstructorAndRecordSize() throws Exception {
        final TarArchiveInputStream in = new TarArchiveInputStream(new java.io.ByteArrayInputStream(new byte[0]));
        assertEquals(TarConstants.DEFAULT_RCDSIZE, in.getRecordSize());
        in.close();
    }


    @Test
    public void testConstructorVariants() throws Exception {
        final TarArchiveInputStream in1 = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]), "UTF-8");
        assertEquals(TarConstants.DEFAULT_RCDSIZE, in1.getRecordSize());
        in1.close();
    
        final TarArchiveInputStream in2 = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]), 512);
        assertEquals(TarConstants.DEFAULT_RCDSIZE, in2.getRecordSize());
        in2.close();
    
        final TarArchiveInputStream in3 = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]), 512, "UTF-8");
        assertEquals(TarConstants.DEFAULT_RCDSIZE, in3.getRecordSize());
        in3.close();
    
        final TarArchiveInputStream in4 = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]), 512, 1024);
        assertEquals(1024, in4.getRecordSize());
        in4.close();
    
        final TarArchiveInputStream in5 = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]), 512, 1024, "UTF-8");
        assertEquals(1024, in5.getRecordSize());
        in5.close();
    }


    @Test
    public void testMarkAndAvailableWithoutEntry() throws Exception {
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        assertFalse(in.markSupported());
        in.mark(10);
        in.reset();
        assertEquals(0, in.available());
        assertNull(in.getCurrentEntry());
        in.close();
    }


    @Test
    public void testSkipNonPositive() throws Exception {
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        assertEquals(0, in.skip(0));
        assertEquals(0, in.skip(-5));
        in.close();
    }


    @Test
    public void testGetNextTarEntryEmptyStream() throws Exception {
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        assertNull(in.getNextTarEntry());
        assertNull(in.getNextEntry());
        in.close();
    }


    @Test
    public void testReadAtEOF() throws Exception {
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        final byte[] buf = new byte[10];
        assertEquals(-1, in.read(buf, 0, 10));
        in.close();
    }


    @Test
    public void testCanReadEntryData() throws Exception {
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        assertFalse(in.canReadEntryData(new org.apache.commons.compress.archivers.ArchiveEntry() {
            public String getName() { return "x"; }
            public long getSize() { return 0; }
            public boolean isDirectory() { return false; }
            public java.util.Date getLastModifiedDate() { return new java.util.Date(); }
        }));
        final TarArchiveEntry entry = new TarArchiveEntry("test.txt");
        assertTrue(in.canReadEntryData(entry));
        in.close();
    }


    @Test
    public void testMatches() {
        assertFalse(TarArchiveInputStream.matches(new byte[10], 10));
    
        final byte[] header = new byte[TarConstants.VERSION_OFFSET + TarConstants.VERSIONLEN];
        System.arraycopy(TarConstants.MAGIC_POSIX.getBytes(), 0, header, TarConstants.MAGIC_OFFSET, TarConstants.MAGICLEN);
        System.arraycopy(TarConstants.VERSION_POSIX.getBytes(), 0, header, TarConstants.VERSION_OFFSET, TarConstants.VERSIONLEN);
        assertTrue(TarArchiveInputStream.matches(header, header.length));
    
        final byte[] gnuHeader = new byte[TarConstants.VERSION_OFFSET + TarConstants.VERSIONLEN];
        System.arraycopy(TarConstants.MAGIC_GNU.getBytes(), 0, gnuHeader, TarConstants.MAGIC_OFFSET, TarConstants.MAGICLEN);
        System.arraycopy(TarConstants.VERSION_GNU_SPACE.getBytes(), 0, gnuHeader, TarConstants.VERSION_OFFSET, TarConstants.VERSIONLEN);
        assertTrue(TarArchiveInputStream.matches(gnuHeader, gnuHeader.length));
    
        final byte[] antHeader = new byte[TarConstants.VERSION_OFFSET + TarConstants.VERSIONLEN];
        System.arraycopy(TarConstants.MAGIC_ANT.getBytes(), 0, antHeader, TarConstants.MAGIC_OFFSET, TarConstants.MAGICLEN);
        System.arraycopy(TarConstants.VERSION_ANT.getBytes(), 0, antHeader, TarConstants.VERSION_OFFSET, TarConstants.VERSIONLEN);
        assertTrue(TarArchiveInputStream.matches(antHeader, antHeader.length));
    
        assertFalse(TarArchiveInputStream.matches(new byte[header.length], header.length));
    }


    @Test
    public void testReadSingleEntryArchive() throws Exception {
        final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        final TarArchiveOutputStream out = new TarArchiveOutputStream(baos);
        final byte[] content = "hello world".getBytes("UTF-8");
        final TarArchiveEntry entry = new TarArchiveEntry("test.txt");
        entry.setSize(content.length);
        out.putArchiveEntry(entry);
        out.write(content);
        out.closeArchiveEntry();
        out.close();
    
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(baos.toByteArray()));
        final TarArchiveEntry e = in.getNextTarEntry();
        assertNotNull(e);
        assertEquals("test.txt", e.getName());
        assertEquals(content.length, e.getSize());
        assertEquals(content.length, in.available());
    
        final byte[] buf = new byte[100];
        int total = 0;
        int r;
        while ((r = in.read(buf, total, buf.length - total)) != -1) {
            total += r;
        }
        assertEquals(content.length, total);
        assertEquals("hello world", new String(buf, 0, total, "UTF-8"));
    
        assertNull(in.getNextTarEntry());
        in.close();
    }


    @Test
    public void testAvailableForDirectory() throws Exception {
        final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        final TarArchiveOutputStream out = new TarArchiveOutputStream(baos);
        final TarArchiveEntry entry = new TarArchiveEntry("dir/");
        out.putArchiveEntry(entry);
        out.closeArchiveEntry();
        out.close();
    
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(baos.toByteArray()));
        final TarArchiveEntry e = in.getNextTarEntry();
        assertNotNull(e);
        assertTrue(e.isDirectory());
        assertEquals(0, in.available());
        assertEquals(0, in.skip(10));
        final byte[] buf = new byte[10];
        assertEquals(-1, in.read(buf, 0, 10));
        in.close();
    }


    @Test(expected = java.io.IOException.class)
    public void testParsePaxHeadersTruncated() throws Exception {
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(new byte[0]));
        final String pax = "100 path=foo\n";
        in.parsePaxHeaders(new ByteArrayInputStream(pax.getBytes("UTF-8")));
        in.close();
    }


    @Test
    public void testPaxHeader() throws Exception {
        final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        final TarArchiveOutputStream out = new TarArchiveOutputStream(baos);
        out.setLongFileMode(TarArchiveOutputStream.LONGFILE_POSIX);
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 120; i++) {
            sb.append('b');
        }
        final String longName = sb.toString();
        final byte[] content = "y".getBytes("UTF-8");
        final TarArchiveEntry entry = new TarArchiveEntry(longName);
        entry.setSize(content.length);
        out.putArchiveEntry(entry);
        out.write(content);
        out.closeArchiveEntry();
        out.close();
    
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(baos.toByteArray()));
        final TarArchiveEntry e = in.getNextTarEntry();
        assertNotNull(e);
        assertEquals(longName, e.getName());
        in.close();
    }


    @Test
    public void testAdvanceSkipsRemainingData() throws Exception {
        final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        final TarArchiveOutputStream out = new TarArchiveOutputStream(baos);
        final byte[] content1 = new byte[50];
        final TarArchiveEntry entry1 = new TarArchiveEntry("a.txt");
        entry1.setSize(content1.length);
        out.putArchiveEntry(entry1);
        out.write(content1);
        out.closeArchiveEntry();
        final byte[] content2 = new byte[30];
        final TarArchiveEntry entry2 = new TarArchiveEntry("b.txt");
        entry2.setSize(content2.length);
        out.putArchiveEntry(entry2);
        out.write(content2);
        out.closeArchiveEntry();
        out.close();
    
        final TarArchiveInputStream in = new TarArchiveInputStream(new ByteArrayInputStream(baos.toByteArray()));
        final TarArchiveEntry e1 = in.getNextTarEntry();
        assertNotNull(e1);
        assertEquals("a.txt", e1.getName());
        final TarArchiveEntry e2 = in.getNextTarEntry();
        assertNotNull(e2);
        assertEquals("b.txt", e2.getName());
        assertNull(in.getNextTarEntry());
        in.close();
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

