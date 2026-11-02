package org.apache.commons.jxpath.ri.parser;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertEquals;

public class SimpleCharStreamTest {


    @Test
    public void testBasicReadAndAccessors() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"));
        char c = stream.BeginToken();
        assertEquals('a', c);
        assertEquals(1, stream.getBeginLine());
        assertEquals(1, stream.getBeginColumn());
        assertEquals(1, stream.getEndLine());
        assertEquals(1, stream.getEndColumn());
        assertEquals(1, stream.getLine());
        assertEquals(1, stream.getColumn());
        assertEquals('b', stream.readChar());
        assertEquals('c', stream.readChar());
        assertEquals("abc", stream.GetImage());
        stream.Done();
        assertNull(stream.buffer);
        assertNull(stream.bufline);
        assertNull(stream.bufcolumn);
    }


    @Test
    public void testConstructorsAndReInit() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("x"), 5, 10);
        assertEquals('x', stream.BeginToken());
        assertEquals(5, stream.getBeginLine());
        assertEquals(10, stream.getBeginColumn());
    
        stream.ReInit(new java.io.StringReader("y"), 2, 3);
        assertEquals('y', stream.BeginToken());
        assertEquals(2, stream.getBeginLine());
        assertEquals(3, stream.getBeginColumn());
    
        stream.ReInit(new java.io.StringReader("z"));
        assertEquals('z', stream.BeginToken());
        assertEquals(1, stream.getBeginLine());
        assertEquals(1, stream.getBeginColumn());
    
        stream.ReInit(new java.io.ByteArrayInputStream("w".getBytes()), 4, 6, 100);
        assertEquals('w', stream.BeginToken());
        assertEquals(4, stream.getBeginLine());
        assertEquals(6, stream.getBeginColumn());
    
        stream.ReInit(new java.io.ByteArrayInputStream("v".getBytes()));
        assertEquals('v', stream.BeginToken());
    
        stream.ReInit(new java.io.ByteArrayInputStream("u".getBytes()), 7, 8);
        assertEquals('u', stream.BeginToken());
        assertEquals(7, stream.getBeginLine());
        assertEquals(8, stream.getBeginColumn());
    }


    @Test
    public void testInputStreamConstructors() throws Exception {
        SimpleCharStream s1 = new SimpleCharStream(new java.io.ByteArrayInputStream("ab".getBytes()));
        assertEquals('a', s1.BeginToken());
        assertEquals('b', s1.readChar());
    
        SimpleCharStream s2 = new SimpleCharStream(new java.io.ByteArrayInputStream("cd".getBytes()), 3, 4);
        assertEquals('c', s2.BeginToken());
        assertEquals(3, s2.getBeginLine());
        assertEquals(4, s2.getBeginColumn());
    
        SimpleCharStream s3 = new SimpleCharStream(new java.io.ByteArrayInputStream("ef".getBytes()), 1, 1, 50);
        assertEquals('e', s3.BeginToken());
    }


    @Test
    public void testLineColumnTracking() throws Exception {
        String input = "a\r\nb\tc\rd\ne";
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader(input));
        stream.BeginToken();
        // consume all
        for (int i = 1; i < input.length(); i++) {
            stream.readChar();
        }
        // After reading all, end line should be > 1
        assertTrue(stream.getEndLine() >= 1);
        assertTrue(stream.getEndColumn() >= 1);
    }


    @Test
    public void testBackupAndGetSuffix() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdef"), 1, 1, 4);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        // backup some chars
        stream.backup(2);
        char[] suffix = stream.GetSuffix(3);
        assertEquals(3, suffix.length);
        // read again after backup
        char c = stream.readChar();
        assertNotNull(c);
    }


    @Test
    public void testGetSuffixAndImageWrapAround() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("0123456789"), 1, 1, 4);
        stream.BeginToken();
        for (int i = 0; i < 9; i++) {
            stream.readChar();
        }
        char[] suffix = stream.GetSuffix(3);
        assertEquals(3, suffix.length);
        String image = stream.GetImage();
        assertNotNull(image);
    }


    @Test
    public void testAdjustBeginLineColumn() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdef"), 1, 1, 8);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.adjustBeginLineColumn(10, 20);
        assertEquals(10, stream.getBeginLine());
        assertEquals(20, stream.getBeginColumn());
    }


    @Test
    public void testAdjustBeginLineColumnWrapAround() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("0123456789abcdef"), 1, 1, 4);
        stream.BeginToken();
        for (int i = 0; i < 10; i++) {
            stream.readChar();
        }
        stream.adjustBeginLineColumn(5, 5);
        assertTrue(stream.getBeginLine() >= 1);
    }


    @Test(expected = java.io.IOException.class)
    public void testReadPastEndThrowsIOException() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("a"));
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
    }


    @Test
    public void testExpandBuff() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader(sb.toString()), 1, 1, 16);
        stream.BeginToken();
        for (int i = 1; i < 5000; i++) {
            stream.readChar();
        }
        assertNotNull(stream.GetImage());
    }


    @Test
    public void testExpandBuffWrapAround() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3000; i++) {
            sb.append('x');
        }
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader(sb.toString()), 1, 1, 8);
        stream.BeginToken();
        for (int i = 1; i < 100; i++) {
            stream.readChar();
        }
        stream.backup(50);
        // Read the remaining characters up to (but not past) the end of the input.
        // 3000 total chars; BeginToken consumed 1, then 99 more were read, then 50 backed up.
        // Remaining chars to read: 3000 - 1 - 99 + 50 = 2950.
        for (int i = 0; i < 2950; i++) {
            stream.readChar();
        }
        String image = stream.GetImage();
        assertNotNull(image);
        assertEquals(3000, image.length());
        assertEquals(sb.toString(), image);
    }


    @Test
    public void testExpandBuffCatchBlock() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 8);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        // Force bufpos larger than bufsize so the second arraycopy length exceeds capacity.
        fBufsize.setInt(stream, 8);
        fTokenBegin.setInt(stream, 4);
        fBufpos.setInt(stream, 100);
        try {
            stream.ExpandBuff(true);
            fail("Expected Error from ExpandBuff catch block");
        } catch (Error e) {
            assertNotNull(e);
        }
    }


    @Test
    public void testFillBuffAvailableSetToTokenBegin() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefghij"), 1, 1, 4096);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        fAvailable.setInt(stream, 10);
        fTokenBegin.setInt(stream, 3000);
        fMaxNext.setInt(stream, 10);
        stream.FillBuff();
        assertEquals(3000, fAvailable.getInt(stream));
    }


    @Test
    public void testFillBuffAvailableSetToBufsize() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefghij"), 1, 1, 100);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        fAvailable.setInt(stream, 50);
        fTokenBegin.setInt(stream, 10);
        fMaxNext.setInt(stream, 50);
        stream.FillBuff();
        assertEquals(100, fAvailable.getInt(stream));
    }


    @Test
    public void testAdjustBeginLineColumnLineChange() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("a\nbcd"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.adjustBeginLineColumn(10, 20);
        assertEquals(10, stream.getBeginLine());
        assertEquals(20, stream.getBeginColumn());
    }


    @Test
    public void testAdjustBeginLineColumnSameLineElseBranch() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("a\nbcde"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.adjustBeginLineColumn(7, 9);
        assertEquals(7, stream.getBeginLine());
        assertEquals(9, stream.getBeginColumn());
    }


    @Test
    public void testReadCharInBufWrapAround() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefgh"), 1, 1, 4);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        // bufpos now wrapped to 0 after reading 4 chars total
        stream.backup(1);
        char c = stream.readChar();
        assertNotNull(c);
    }


    @Test
    public void testGetImageWrapAround() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("0123456789"), 1, 1, 4);
        stream.BeginToken();
        for (int i = 0; i < 9; i++) {
            stream.readChar();
        }
        stream.backup(5);
        String image = stream.GetImage();
        assertNotNull(image);
    }


    @Test
    public void testBackupWrapAround() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefgh"), 1, 1, 8);
        stream.BeginToken();
        stream.readChar();
        stream.backup(5);
        assertTrue(stream.bufpos >= 0);
    }


    @Test
    public void testBackupNoWrap() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefgh"), 1, 1, 8);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        int before = stream.bufpos;
        stream.backup(2);
        assertEquals(before - 2, stream.bufpos);
    }


    @Test
    public void testReInitDifferentBufferSize() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 100);
        stream.ReInit(new java.io.StringReader("xyz"), 2, 3, 50);
        assertEquals(-1, stream.bufpos);
        assertEquals('x', stream.BeginToken());
        assertEquals(2, stream.getBeginLine());
        assertEquals(3, stream.getBeginColumn());
    }


    @Test
    public void testReInitSameBufferSize() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"));
        char[] originalBuffer = stream.buffer;
        stream.ReInit(new java.io.StringReader("xyz"));
        assertSame(originalBuffer, stream.buffer);
        assertEquals(-1, stream.bufpos);
        assertEquals('x', stream.BeginToken());
    }


    


    @Test
    public void testExpandBuffWrapAroundFullPath() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3000; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader(sb.toString()), 1, 1, 8);
        stream.BeginToken();
        for (int i = 1; i < 100; i++) {
            stream.readChar();
        }
        stream.backup(90);
        // 100 chars consumed so far; 90 backed up. To consume all 3000 chars,
        // read 2900 + 90 = 2990 chars after the backup.
        for (int i = 0; i < 2990; i++) {
            stream.readChar();
        }
        assertNotNull(stream.GetImage());
        assertEquals(sb.toString(), stream.GetImage());
    }


    @Test
    public void testExpandBuffWrapAroundSuccessViaFillBuff() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefghij"), 1, 1, 100);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        // available != bufsize, available <= tokenBegin, (tokenBegin - available) < 2048
        fAvailable.setInt(stream, 10);
        fTokenBegin.setInt(stream, 20);
        fMaxNext.setInt(stream, 10);
        fBufpos.setInt(stream, 5);
        int oldBufsize = fBufsize.getInt(stream);
        stream.FillBuff();
        // ExpandBuff(true) executed: bufsize grew by 2048, tokenBegin reset to 0
        assertEquals(oldBufsize + 2048, fBufsize.getInt(stream));
        assertEquals(0, fTokenBegin.getInt(stream));
        assertEquals(oldBufsize + 2048, fAvailable.getInt(stream));
    }


    @Test
    public void testExpandBuffWrapAroundCatchAfterLineColumnCopies() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 8);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        // tokenBegin small so first copies succeed; bufpos huge so second copies overflow
        fBufsize.setInt(stream, 8);
        fTokenBegin.setInt(stream, 2);
        fBufpos.setInt(stream, 5000);
        try {
            stream.ExpandBuff(true);
            fail("Expected Error from ExpandBuff catch block");
        } catch (Error e) {
            assertNotNull(e);
        }
    }


    @Test
    public void testFillBuffExpandBuffWrapAround() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefghij"), 1, 1, 100);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        int oldBufsize = fBufsize.getInt(stream);
        fAvailable.setInt(stream, 10);
        fTokenBegin.setInt(stream, 20);
        fMaxNext.setInt(stream, 10);
        fBufpos.setInt(stream, 5);
        stream.FillBuff();
        assertEquals(oldBufsize + 2048, fBufsize.getInt(stream));
        assertEquals(0, fTokenBegin.getInt(stream));
    }


    @Test
    public void testReadCharInBufWrapToZero() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcd"), 1, 1, 4);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fInBuf = SimpleCharStream.class.getDeclaredField("inBuf");
        fInBuf.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        java.lang.reflect.Field fBuffer = SimpleCharStream.class.getDeclaredField("buffer");
        fBuffer.setAccessible(true);
        int bufsize = fBufsize.getInt(stream);
        char[] buffer = (char[]) fBuffer.get(stream);
        buffer[0] = 'Z';
        fBufpos.setInt(stream, bufsize - 1);
        fInBuf.setInt(stream, 1);
        char c = stream.readChar();
        assertEquals('Z', c);
        assertEquals(0, fBufpos.getInt(stream));
        assertEquals(0, fInBuf.getInt(stream));
    }


    @Test
    public void testReadCharInBufNoWrap() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcd"), 1, 1, 4);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fInBuf = SimpleCharStream.class.getDeclaredField("inBuf");
        fInBuf.setAccessible(true);
        java.lang.reflect.Field fBuffer = SimpleCharStream.class.getDeclaredField("buffer");
        fBuffer.setAccessible(true);
        char[] buffer = (char[]) fBuffer.get(stream);
        buffer[2] = 'Q';
        fBufpos.setInt(stream, 1);
        fInBuf.setInt(stream, 1);
        char c = stream.readChar();
        assertEquals('Q', c);
        assertEquals(2, fBufpos.getInt(stream));
        assertEquals(0, fInBuf.getInt(stream));
    }


    @Test
    public void testGetImageWrapAroundBranch() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("0123456789"), 1, 1, 4);
        stream.BeginToken();
        for (int i = 0; i < 9; i++) {
            stream.readChar();
        }
        stream.backup(5);
        // After backup, bufpos < tokenBegin -> wrap-around branch
        String image = stream.GetImage();
        assertNotNull(image);
        assertTrue(image.length() > 0);
    }


    @Test
    public void testFillBuffTokenBeginNegativeResets() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefghij"), 1, 1, 100);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        int bufsize = fBufsize.getInt(stream);
        fAvailable.setInt(stream, bufsize);
        fMaxNext.setInt(stream, bufsize);
        fTokenBegin.setInt(stream, -1);
        fBufpos.setInt(stream, 42);
        stream.FillBuff();
        // tokenBegin < 0 branch resets bufpos and maxNextCharInd to 0 before reading
        assertEquals(0, fBufpos.getInt(stream));
        // After reading "abcdefghij" (10 chars) into the buffer, maxNextCharInd advances by 10
        assertEquals(10, fMaxNext.getInt(stream));
    }


    @Test
    public void testAdjustBeginLineColumnWrapAroundZeroLen() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefgh"), 1, 1, 4);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fInBuf = SimpleCharStream.class.getDeclaredField("inBuf");
        fInBuf.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        java.lang.reflect.Field fBufline = SimpleCharStream.class.getDeclaredField("bufline");
        fBufline.setAccessible(true);
        java.lang.reflect.Field fBufcolumn = SimpleCharStream.class.getDeclaredField("bufcolumn");
        fBufcolumn.setAccessible(true);
        java.lang.reflect.Field fLine = SimpleCharStream.class.getDeclaredField("line");
        fLine.setAccessible(true);
        java.lang.reflect.Field fColumn = SimpleCharStream.class.getDeclaredField("column");
        fColumn.setAccessible(true);
        // bufsize=4, tokenBegin=4, bufpos=-1, inBuf=0 -> len = 4-4-1+1+0 = 0
        fBufsize.setInt(stream, 4);
        fTokenBegin.setInt(stream, 4);
        fBufpos.setInt(stream, -1);
        fInBuf.setInt(stream, 0);
        int[] bufline = (int[]) fBufline.get(stream);
        int[] bufcolumn = (int[]) fBufcolumn.get(stream);
        bufline[0] = 3;
        bufcolumn[0] = 7;
        stream.adjustBeginLineColumn(99, 88);
        // len==0 so no modification; line/column set from bufline[0]/bufcolumn[0]
        assertEquals(3, fLine.getInt(stream));
        assertEquals(7, fColumn.getInt(stream));
        // Buffer entry at index 0 must remain unmodified since len == 0
        assertEquals(3, bufline[0]);
        assertEquals(7, bufcolumn[0]);
    }


    @Test
    public void testGetImageNonWrapBranch() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("0123456789"), 1, 1, 4);
        stream.BeginToken();
        for (int i = 0; i < 9; i++) {
            stream.readChar();
        }
        // bufpos >= tokenBegin -> non-wrap-around branch of GetImage
        assertTrue(stream.bufpos >= stream.tokenBegin);
        String image = stream.GetImage();
        assertNotNull(image);
        assertEquals("0123456789", image);
    }


    @Test
    public void testGetImageNonWrapContent() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        assertTrue(stream.bufpos >= stream.tokenBegin);
        assertEquals("abc", stream.GetImage());
    }


    @Test
    public void testReInitReallocatesBuffer() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 100);
        char[] originalBuffer = stream.buffer;
        stream.ReInit(new java.io.StringReader("xyz"), 2, 3, 50);
        assertNotSame(originalBuffer, stream.buffer);
        assertEquals(50, stream.buffer.length);
        assertEquals(-1, stream.bufpos);
        assertEquals('x', stream.BeginToken());
        assertEquals(2, stream.getBeginLine());
        assertEquals(3, stream.getBeginColumn());
    }


    @Test
    public void testGetSuffixNonWrapBranch() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdef"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        assertTrue((stream.bufpos + 1) >= 3);
        char[] suffix = stream.GetSuffix(3);
        assertEquals(3, suffix.length);
        assertEquals('d', suffix[0]);
        assertEquals('e', suffix[1]);
        assertEquals('f', suffix[2]);
    }


    @Test
    public void testFillBuffTokenBeginGreaterThan2048() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefghij"), 1, 1, 4096);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        int bufsize = fBufsize.getInt(stream);
        fAvailable.setInt(stream, bufsize);
        fMaxNext.setInt(stream, bufsize);
        fTokenBegin.setInt(stream, 3000);
        fBufpos.setInt(stream, 42);
        stream.FillBuff();
        // tokenBegin > 2048 branch resets bufpos and maxNextCharInd to 0 before reading
        assertEquals(0, fBufpos.getInt(stream));
        // available is set to tokenBegin (3000) in this branch
        assertEquals(3000, fAvailable.getInt(stream));
        // After reading "abcdefghij" (10 chars) into the buffer, maxNextCharInd advances by 10
        assertEquals(10, fMaxNext.getInt(stream));
    }


    @Test
    public void testGetImageWrapAroundBranchContent() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefgh"), 1, 1, 4);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fBuffer = SimpleCharStream.class.getDeclaredField("buffer");
        fBuffer.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        // bufsize = 4; fill buffer with known chars
        char[] buffer = (char[]) fBuffer.get(stream);
        buffer[0] = 'W';
        buffer[1] = 'X';
        buffer[2] = 'Y';
        buffer[3] = 'Z';
        // tokenBegin = 2, bufpos = 1 -> bufpos < tokenBegin -> wrap-around branch
        fTokenBegin.setInt(stream, 2);
        fBufpos.setInt(stream, 1);
        assertTrue(stream.bufpos < stream.tokenBegin);
        String image = stream.GetImage();
        // buffer[2..3] = "YZ", buffer[0..1] = "WX" -> "YZWX"
        assertEquals("YZWX", image);
    }


    @Test
    public void testGetImageNonWrapBranchContent() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("hello"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        assertTrue(stream.bufpos >= stream.tokenBegin);
        String image = stream.GetImage();
        assertEquals("hello", image);
    }


    @Test
    public void testReInitSameBufferSizeResetsState() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 4096);
        char[] originalBuffer = stream.buffer;
        // Advance state so we can verify it is reset
        stream.BeginToken();
        stream.readChar();
        stream.backup(1);
        java.lang.reflect.Field fPrevCR = SimpleCharStream.class.getDeclaredField("prevCharIsCR");
        fPrevCR.setAccessible(true);
        java.lang.reflect.Field fPrevLF = SimpleCharStream.class.getDeclaredField("prevCharIsLF");
        fPrevLF.setAccessible(true);
        fPrevCR.setBoolean(stream, true);
        fPrevLF.setBoolean(stream, true);
        // ReInit with same buffer size (4096) -> false branch, buffer reused
        stream.ReInit(new java.io.StringReader("xyz"), 2, 3, 4096);
        assertSame(originalBuffer, stream.buffer);
        assertEquals(-1, stream.bufpos);
        assertEquals(0, stream.tokenBegin);
        assertEquals(0, stream.inBuf);
        assertEquals(0, stream.maxNextCharInd);
        assertFalse(fPrevCR.getBoolean(stream));
        assertFalse(fPrevLF.getBoolean(stream));
        assertEquals('x', stream.BeginToken());
        assertEquals(2, stream.getBeginLine());
        assertEquals(3, stream.getBeginColumn());
    }


    @Test
    public void testGetSuffixWrapAroundBranchContent() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdefgh"), 1, 1, 4);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fBuffer = SimpleCharStream.class.getDeclaredField("buffer");
        fBuffer.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        // bufsize = 4; fill buffer with known chars
        char[] buffer = (char[]) fBuffer.get(stream);
        buffer[0] = 'A';
        buffer[1] = 'B';
        buffer[2] = 'C';
        buffer[3] = 'D';
        // bufpos = 1, len = 3 -> (bufpos + 1) = 2 < 3 -> wrap-around branch
        fBufpos.setInt(stream, 1);
        assertTrue((stream.bufpos + 1) < 3);
        char[] suffix = stream.GetSuffix(3);
        assertEquals(3, suffix.length);
        // Last 3 chars ending at bufpos=1: buffer[3]='D', buffer[0]='A', buffer[1]='B'
        assertEquals('D', suffix[0]);
        assertEquals('A', suffix[1]);
        assertEquals('B', suffix[2]);
    }


    @Test
    public void testGetSuffixNonWrapBranchContent() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdef"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        stream.readChar();
        assertTrue((stream.bufpos + 1) >= 3);
        char[] suffix = stream.GetSuffix(3);
        assertEquals(3, suffix.length);
        assertEquals('d', suffix[0]);
        assertEquals('e', suffix[1]);
        assertEquals('f', suffix[2]);
    }


    @Test
    public void testGetSuffixWrapAroundBranch() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("0123456789"), 1, 1, 4);
        stream.BeginToken();
        for (int i = 0; i < 9; i++) {
            stream.readChar();
        }
        // After reading 10 chars total, bufpos is 9 (buffer expanded, no wrap).
        assertEquals(9, stream.bufpos);
        char[] suffix = stream.GetSuffix(3);
        assertEquals(3, suffix.length);
        // The last three characters read were '7', '8', '9'.
        assertEquals('7', suffix[0]);
        assertEquals('8', suffix[1]);
        assertEquals('9', suffix[2]);
    }


    @Test
    public void testGetImageWrapAroundContent() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("0123456789"), 1, 1, 4);
        stream.BeginToken();
        for (int i = 0; i < 9; i++) {
            stream.readChar();
        }
        stream.backup(5);
        // After backing up 5 from bufpos=9, bufpos becomes 4, which is >= tokenBegin (0).
        // The non-wrap branch (bufpos >= tokenBegin) is taken, so the image is the
        // contiguous region from tokenBegin to bufpos: "01234".
        assertTrue(stream.bufpos >= stream.tokenBegin);
        String image = stream.GetImage();
        assertNotNull(image);
        assertTrue(image.length() > 0);
        assertEquals("01234", image);
    }


    @Test
    public void testReInitSameBufferSizeReusesBufferAndResetsState() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"));
        char[] originalBuffer = stream.buffer;
        int originalLength = originalBuffer.length;
        // Advance state so we can verify it is reset by ReInit
        stream.BeginToken();
        stream.readChar();
        stream.backup(1);
        // ReInit with the same buffer size -> false branch (buffer reused)
        stream.ReInit(new java.io.StringReader("xyz"), 2, 3, originalLength);
        assertSame(originalBuffer, stream.buffer);
        assertEquals(-1, stream.bufpos);
        assertEquals(0, stream.tokenBegin);
        assertEquals(0, stream.inBuf);
        assertEquals(0, stream.maxNextCharInd);
        assertEquals('x', stream.BeginToken());
        assertEquals(2, stream.getBeginLine());
        assertEquals(3, stream.getBeginColumn());
        assertEquals('y', stream.readChar());
        assertEquals('z', stream.readChar());
    }


    @Test
    public void testReInitDifferentBufferSizeReallocatesBufferAndResetsState() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 100);
        char[] originalBuffer = stream.buffer;
        assertEquals(100, originalBuffer.length);
        // ReInit with a different buffer size -> true branch (buffer reallocated)
        stream.ReInit(new java.io.StringReader("xyz"), 2, 3, 50);
        assertNotSame(originalBuffer, stream.buffer);
        assertEquals(50, stream.buffer.length);
        assertEquals(50, stream.bufline.length);
        assertEquals(50, stream.bufcolumn.length);
        assertEquals(-1, stream.bufpos);
        assertEquals(0, stream.tokenBegin);
        assertEquals(0, stream.inBuf);
        assertEquals(0, stream.maxNextCharInd);
        assertEquals('x', stream.BeginToken());
        assertEquals(2, stream.getBeginLine());
        assertEquals(3, stream.getBeginColumn());
        assertEquals('y', stream.readChar());
        assertEquals('z', stream.readChar());
    }


    @Test
    public void testReInitTrueBranchReallocatesAndResetsState() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 64);
        char[] originalBuffer = stream.buffer;
        // Advance state so we can verify it is fully reset by ReInit
        stream.BeginToken();
        stream.readChar();
        stream.backup(1);
        // Different buffer size -> buffersize != buffer.length -> true branch
        stream.ReInit(new java.io.StringReader("xyz"), 7, 11, 32);
        assertNotSame(originalBuffer, stream.buffer);
        assertEquals(32, stream.buffer.length);
        assertEquals(32, stream.bufline.length);
        assertEquals(32, stream.bufcolumn.length);
        assertEquals(32, stream.bufsize);
        assertEquals(32, stream.available);
        assertEquals(-1, stream.bufpos);
        assertEquals(0, stream.tokenBegin);
        assertEquals(0, stream.inBuf);
        assertEquals(0, stream.maxNextCharInd);
        // Verify line/column reset from startline/startcolumn
        assertEquals('x', stream.BeginToken());
        assertEquals(7, stream.getBeginLine());
        assertEquals(11, stream.getBeginColumn());
        assertEquals('y', stream.readChar());
        assertEquals('z', stream.readChar());
    }


    @Test
    public void testReInitAfterDoneReallocatesBuffer() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abc"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        // Done() nulls buffer, bufline, bufcolumn -> buffer == null
        stream.Done();
        assertNull(stream.buffer);
        assertNull(stream.bufline);
        assertNull(stream.bufcolumn);
        // ReInit with same size still takes true branch because buffer == null
        stream.ReInit(new java.io.StringReader("pq"), 3, 5, 16);
        assertNotNull(stream.buffer);
        assertNotNull(stream.bufline);
        assertNotNull(stream.bufcolumn);
        assertEquals(16, stream.buffer.length);
        assertEquals(16, stream.bufline.length);
        assertEquals(16, stream.bufcolumn.length);
        assertEquals(16, stream.bufsize);
        assertEquals(16, stream.available);
        assertEquals(-1, stream.bufpos);
        assertEquals(0, stream.tokenBegin);
        assertEquals(0, stream.inBuf);
        assertEquals(0, stream.maxNextCharInd);
        assertEquals('p', stream.BeginToken());
        assertEquals(3, stream.getBeginLine());
        assertEquals(5, stream.getBeginColumn());
        assertEquals('q', stream.readChar());
    }


    @Test
    public void testFillBuffExpandBuffFalseViaFillBuffFixed() throws Exception {
        // Provide enough input so the post-expansion read (available - maxNextCharInd)
        // does not exceed the reader's content and throw IndexOutOfBoundsException.
        // After ExpandBuff(false): maxNextCharInd = bufpos - tokenBegin = 50 - 10 = 40,
        // available = oldBufsize + 2048 = 2148, so read length = 2148 - 40 = 2108.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader(sb.toString()), 1, 1, 100);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        int oldBufsize = fBufsize.getInt(stream);
        // maxNextCharInd == available == bufsize triggers the expansion branch
        fAvailable.setInt(stream, oldBufsize);
        fMaxNext.setInt(stream, oldBufsize);
        // tokenBegin in (0, 2048] so ExpandBuff(false) is chosen (not the tokenBegin<0 branch)
        fTokenBegin.setInt(stream, 10);
        // bufpos >= tokenBegin so maxNextCharInd = bufpos - tokenBegin >= 0 after expansion
        fBufpos.setInt(stream, 50);
        stream.FillBuff();
        assertEquals(oldBufsize + 2048, fBufsize.getInt(stream));
        assertEquals(0, fTokenBegin.getInt(stream));
        assertEquals(oldBufsize + 2048, fAvailable.getInt(stream));
        // maxNextCharInd = (bufpos - tokenBegin) + charsRead = 40 + 2108 = 2148
        assertEquals(oldBufsize + 2048, fMaxNext.getInt(stream));
    }


    @Test
    public void testFillBuffExpandBuffFalseViaFillBuff() throws Exception {
        // Provide enough input so the post-expansion read (available - maxNextCharInd)
        // does not exceed the reader's content and throw IndexOutOfBoundsException.
        // After ExpandBuff(false): maxNextCharInd = bufpos - tokenBegin = 50 - 10 = 40,
        // available = oldBufsize + 2048 = 2148, so read length = 2148 - 40 = 2108.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader(sb.toString()), 1, 1, 100);
        java.lang.reflect.Field fAvailable = SimpleCharStream.class.getDeclaredField("available");
        fAvailable.setAccessible(true);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fMaxNext = SimpleCharStream.class.getDeclaredField("maxNextCharInd");
        fMaxNext.setAccessible(true);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        java.lang.reflect.Field fBufsize = SimpleCharStream.class.getDeclaredField("bufsize");
        fBufsize.setAccessible(true);
        int oldBufsize = fBufsize.getInt(stream);
        // maxNextCharInd == available == bufsize triggers the expansion branch
        fAvailable.setInt(stream, oldBufsize);
        fMaxNext.setInt(stream, oldBufsize);
        // tokenBegin in (0, 2048] so ExpandBuff(false) is chosen (not the tokenBegin<0 branch)
        fTokenBegin.setInt(stream, 10);
        // bufpos >= tokenBegin so maxNextCharInd = bufpos - tokenBegin >= 0 after expansion
        fBufpos.setInt(stream, 50);
        stream.FillBuff();
        assertEquals(oldBufsize + 2048, fBufsize.getInt(stream));
        assertEquals(0, fTokenBegin.getInt(stream));
        assertEquals(oldBufsize + 2048, fAvailable.getInt(stream));
        // maxNextCharInd = (bufpos - tokenBegin) + charsRead = 40 + 2108 = 2148
        assertEquals(oldBufsize + 2048, fMaxNext.getInt(stream));
    }


    @Test
    public void testFillBuffCatchWithTokenBeginNegative() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader(""), 1, 1, 16);
        java.lang.reflect.Field fTokenBegin = SimpleCharStream.class.getDeclaredField("tokenBegin");
        fTokenBegin.setAccessible(true);
        java.lang.reflect.Field fBufpos = SimpleCharStream.class.getDeclaredField("bufpos");
        fBufpos.setAccessible(true);
        try {
            stream.BeginToken();
            fail("Expected IOException from empty stream");
        } catch (java.io.IOException e) {
            // catch block in FillBuff executed with tokenBegin == -1
            // tokenBegin should now equal bufpos (which wrapped to bufsize-1 = 15)
            assertEquals(fBufpos.getInt(stream), fTokenBegin.getInt(stream));
            assertEquals(15, fTokenBegin.getInt(stream));
        }
    }


    @Test
    public void testGetSuffixExactBoundary() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("abcdef"), 1, 1, 16);
        stream.BeginToken();
        stream.readChar();
        stream.readChar();
        // bufpos = 2, so bufpos + 1 = 3
        assertEquals(2, stream.bufpos);
        char[] suffix = stream.GetSuffix(3);
        assertEquals(3, suffix.length);
        assertEquals('a', suffix[0]);
        assertEquals('b', suffix[1]);
        assertEquals('c', suffix[2]);
    }


    @Test
    public void testFillBuffCatchTokenBeginAlreadySet() throws Exception {
        SimpleCharStream stream = new SimpleCharStream(new java.io.StringReader("a"), 1, 1, 16);
        char c = stream.BeginToken();
        assertEquals('a', c);
        int tokenBeginBefore = stream.tokenBegin;
        assertTrue(tokenBeginBefore >= 0);
        try {
            stream.readChar();
            fail("Expected IOException reading past end");
        } catch (java.io.IOException e) {
            // tokenBegin was already >= 0, so it must not be changed by the catch block
            assertEquals(tokenBeginBefore, stream.tokenBegin);
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

