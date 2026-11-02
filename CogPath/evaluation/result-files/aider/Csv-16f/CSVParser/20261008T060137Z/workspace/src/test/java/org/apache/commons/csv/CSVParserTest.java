package org.apache.commons.csv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.Test;

public class CSVParserTest {

    private static final Charset UTF_8 = StandardCharsets.UTF_8;

    @Test
    public void testParseString() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b,c\n1,2,3", CSVFormat.DEFAULT);
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(2, records.size());
        assertEquals("a", records.get(0).get(0));
        assertEquals("3", records.get(1).get(2));
        parser.close();
    }

    @Test
    public void testParseReader() throws IOException {
        final Reader in = new StringReader("a,b\nc,d");
        final CSVParser parser = CSVParser.parse(in, CSVFormat.DEFAULT);
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(2, records.size());
        assertEquals("d", records.get(1).get(1));
        parser.close();
    }

    @Test
    public void testParseFile() throws IOException {
        final File file = File.createTempFile("csvparser", ".csv");
        file.deleteOnExit();
        Files.write(file.toPath(), "a,b\n1,2".getBytes(UTF_8));
        final CSVParser parser = CSVParser.parse(file, UTF_8, CSVFormat.DEFAULT);
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(2, records.size());
        assertEquals("1", records.get(1).get(0));
        parser.close();
    }

    @Test
    public void testParsePath() throws IOException {
        final Path path = Files.createTempFile("csvparser", ".csv");
        path.toFile().deleteOnExit();
        Files.write(path, "x,y\n7,8".getBytes(UTF_8));
        final CSVParser parser = CSVParser.parse(path, UTF_8, CSVFormat.DEFAULT);
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(2, records.size());
        assertEquals("8", records.get(1).get(1));
        parser.close();
    }

    @Test
    public void testIterator() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b\nc,d", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = parser.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next().get(0));
        assertTrue(it.hasNext());
        assertEquals("c", it.next().get(0));
        assertFalse(it.hasNext());
        parser.close();
    }

    @Test
    public void testIteratorNoSuchElement() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = parser.iterator();
        assertNotNull(it.next());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (final NoSuchElementException expected) {
            // expected
        }
        parser.close();
    }

    @Test
    public void testIteratorRemoveUnsupported() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = parser.iterator();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
        parser.close();
    }

    @Test
    public void testHeaderFromFirstLine() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b,c\n1,2,3", CSVFormat.DEFAULT.withHeader());
        final Map<String, Integer> headerMap = parser.getHeaderMap();
        assertNotNull(headerMap);
        assertEquals(Integer.valueOf(0), headerMap.get("a"));
        assertEquals(Integer.valueOf(2), headerMap.get("c"));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("2", record.get("b"));
        parser.close();
    }

    @Test
    public void testHeaderFromFormat() throws IOException {
        final CSVParser parser = CSVParser.parse("1,2,3", CSVFormat.DEFAULT.withHeader("x", "y", "z"));
        final Map<String, Integer> headerMap = parser.getHeaderMap();
        assertEquals(Integer.valueOf(1), headerMap.get("y"));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("3", record.get("z"));
        parser.close();
    }

    @Test
    public void testNoHeaderMap() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b", CSVFormat.DEFAULT);
        assertNull(parser.getHeaderMap());
        parser.close();
    }

    @Test
    public void testDuplicateHeaderThrows() throws IOException {
        try {
            CSVParser.parse("a,a\n1,2", CSVFormat.DEFAULT.withHeader());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testRecordNumber() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b\nc,d\ne,f", CSVFormat.DEFAULT);
        assertEquals(0, parser.getRecordNumber());
        parser.nextRecord();
        assertEquals(1, parser.getRecordNumber());
        parser.nextRecord();
        assertEquals(2, parser.getRecordNumber());
        parser.close();
    }

    @Test
    public void testCurrentLineNumber() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b\nc,d", CSVFormat.DEFAULT);
        assertEquals(0, parser.getCurrentLineNumber());
        parser.nextRecord();
        assertEquals(1, parser.getCurrentLineNumber());
        parser.nextRecord();
        assertEquals(1, parser.getCurrentLineNumber());
        parser.close();
    }

    @Test
    public void testNullString() throws IOException {
        final CSVParser parser = CSVParser.parse("a,,c", CSVFormat.DEFAULT.withNullString(""));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("a", record.get(0));
        assertNull(record.get(1));
        assertEquals("c", record.get(2));
        parser.close();
    }

    @Test
    public void testTrim() throws IOException {
        final CSVParser parser = CSVParser.parse(" a , b ", CSVFormat.DEFAULT.withTrim());
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("a", record.get(0));
        assertEquals("b", record.get(1));
        parser.close();
    }

    @Test
    public void testComment() throws IOException {
        final CSVParser parser = CSVParser.parse("#comment\na,b", CSVFormat.DEFAULT.withCommentMarker('#'));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("a", record.get(0));
        assertEquals("comment", record.getComment());
        parser.close();
    }

    @Test
    public void testIsClosed() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b", CSVFormat.DEFAULT);
        assertFalse(parser.isClosed());
        parser.close();
        assertTrue(parser.isClosed());
    }

    @Test
    public void testGetFirstEndOfLine() throws IOException {
        final CSVParser parser = CSVParser.parse("a,b\r\nc,d", CSVFormat.DEFAULT);
        parser.getRecords();
        assertEquals("\r\n", parser.getFirstEndOfLine());
        parser.close();
    }

    @Test
    public void testParseNullStringThrows() throws IOException {
        try {
            CSVParser.parse((String) null, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testParseNullFormatThrows() throws IOException {
        try {
            CSVParser.parse("a,b", null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }
}
