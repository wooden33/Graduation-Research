/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.csv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.Test;

/**
 * Tests for {@link CSVParser}.
 */
public class CSVParserTest {

    private static final String CRLF = "\r\n";

    private static final Charset UTF_8 = StandardCharsets.UTF_8;

    private Path createTempFile(final String contents) throws IOException {
        final File file = File.createTempFile("csvparser", ".csv");
        file.deleteOnExit();
        Files.write(file.toPath(), contents.getBytes(UTF_8));
        return file.toPath();
    }

    // -------------------------------------------------------------------
    // Static factory methods
    // -------------------------------------------------------------------

    @Test
    public void testParseString() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b,c\n1,2,3\n", CSVFormat.DEFAULT);
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(2, records.size());
        assertEquals("a", records.get(0).get(0));
        assertEquals("3", records.get(1).get(2));
        parser.close();
    }

    @Test
    public void testParseStringNullString() {
        try {
            CSVParser.parse((String) null, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("string"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParseStringNullFormat() {
        try {
            CSVParser.parse("a,b", null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("format"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParseReader() throws Exception {
        final Reader in = new StringReader("a,b\n1,2");
        final CSVParser parser = CSVParser.parse(in, CSVFormat.DEFAULT);
        assertEquals(2, parser.getRecords().size());
        parser.close();
    }

    @Test
    public void testParseFile() throws Exception {
        final Path path = createTempFile("a,b\n1,2\n");
        final CSVParser parser = CSVParser.parse(path.toFile(), UTF_8, CSVFormat.DEFAULT);
        assertEquals(2, parser.getRecords().size());
        parser.close();
    }

    @Test
    public void testParseFileNullFile() {
        try {
            CSVParser.parse((File) null, UTF_8, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("file"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParseFileNullFormat() {
        try {
            CSVParser.parse(new File("does-not-matter"), UTF_8, null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("format"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParsePath() throws Exception {
        final Path path = createTempFile("x,y\n3,4\n");
        final CSVParser parser = CSVParser.parse(path, UTF_8, CSVFormat.DEFAULT);
        assertEquals(2, parser.getRecords().size());
        parser.close();
    }

    @Test
    public void testParsePathNullPath() {
        try {
            CSVParser.parse((Path) null, UTF_8, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("path"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParsePathNullFormat() {
        try {
            CSVParser.parse(new File("x").toPath(), UTF_8, null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("format"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParseInputStream() throws Exception {
        final InputStream in = new java.io.ByteArrayInputStream("a,b\n1,2\n".getBytes(UTF_8));
        final CSVParser parser = CSVParser.parse(in, UTF_8, CSVFormat.DEFAULT);
        assertEquals(2, parser.getRecords().size());
        parser.close();
    }

    @Test
    public void testParseInputStreamNull() {
        try {
            CSVParser.parse((InputStream) null, UTF_8, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("inputStream"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParseInputStreamNullFormat() {
        try {
            CSVParser.parse(new java.io.ByteArrayInputStream(new byte[0]), UTF_8, null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("format"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParseURL() throws Exception {
        final Path path = createTempFile("a,b\n1,2\n");
        final URL url = path.toUri().toURL();
        final CSVParser parser = CSVParser.parse(url, UTF_8, CSVFormat.DEFAULT);
        assertEquals(2, parser.getRecords().size());
        parser.close();
    }

    @Test
    public void testParseURLNullURL() {
        try {
            CSVParser.parse((URL) null, UTF_8, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("url"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    @Test
    public void testParseURLNullCharset() {
        try {
            CSVParser.parse(new File("x").toURI().toURL(), null, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
            assertTrue(e.getMessage().contains("charset"));
        }
    }

    @Test
    public void testParseURLNullFormat() {
        try {
            CSVParser.parse(new File("x").toURI().toURL(), UTF_8, null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("format"));
        } catch (final IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }

    // -------------------------------------------------------------------
    // Constructor null checks
    // -------------------------------------------------------------------

    @Test
    public void testConstructorNullReader() {
        try {
            new CSVParser(null, CSVFormat.DEFAULT);
            fail("Expected IllegalArgumentException");
        } catch (final Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
            assertTrue(e.getMessage().contains("reader"));
        }
    }

    @Test
    public void testConstructorNullFormat() {
        try {
            new CSVParser(new StringReader(""), null);
            fail("Expected IllegalArgumentException");
        } catch (final Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
            assertTrue(e.getMessage().contains("format"));
        }
    }

    // -------------------------------------------------------------------
    // Header handling
    // -------------------------------------------------------------------

    @Test
    public void testHeaderFromFormat() throws Exception {
        final CSVParser parser = CSVParser.parse("1,2,3\n", CSVFormat.DEFAULT.withHeader("a", "b", "c"));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("1", record.get("a"));
        assertEquals("2", record.get("b"));
        assertEquals("3", record.get("c"));
        assertEquals(1, record.getRecordNumber());
        assertEquals(3, record.size());
        assertTrue(record.isConsistent());
        parser.close();
    }

    @Test
    public void testHeaderFromFirstLine() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b,c\n1,2,3\n", CSVFormat.DEFAULT.withFirstRecordAsHeader());
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("1", record.get("a"));
        assertEquals("3", record.get("c"));
        parser.close();
    }

    @Test
    public void testSkipHeaderRecord() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b,c\n1,2,3\n",
                CSVFormat.DEFAULT.withHeader("x", "y", "z").withSkipHeaderRecord());
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(1, records.size());
        assertEquals("1", records.get(0).get("x"));
        parser.close();
    }

    @Test
    public void testGetHeaderMapColumnOrder() throws Exception {
        final CSVParser parser = CSVParser.parse("1,2,3\n", CSVFormat.DEFAULT.withHeader("a", "b", "c"));
        final Map<String, Integer> headerMap = parser.getHeaderMap();
        assertNotNull(headerMap);
        assertEquals(Integer.valueOf(0), headerMap.get("a"));
        assertEquals(Integer.valueOf(1), headerMap.get("b"));
        assertEquals(Integer.valueOf(2), headerMap.get("c"));
        final Iterator<String> keys = headerMap.keySet().iterator();
        assertEquals("a", keys.next());
        assertEquals("b", keys.next());
        assertEquals("c", keys.next());
        parser.close();
    }

    @Test
    public void testGetHeaderMapNull() throws Exception {
        final CSVParser parser = CSVParser.parse("1,2,3\n", CSVFormat.DEFAULT);
        assertNull(parser.getHeaderMap());
        parser.close();
    }

    @Test
    public void testIgnoreHeaderCase() throws Exception {
        final CSVParser parser = CSVParser.parse("1,2,3\n",
                CSVFormat.DEFAULT.withHeader("a", "b", "c").withIgnoreHeaderCase());
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("1", record.get("A"));
        assertEquals("2", record.get("B"));
        parser.close();
    }

    @Test
    public void testEmptyHeaderDuplicateAllowed() throws Exception {
        // empty header names are allowed to repeat when allowMissingColumnNames is on
        final CSVParser parser = CSVParser.parse("1,2\n",
                CSVFormat.DEFAULT.withAllowMissingColumnNames().withHeader("a", ""));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals(2, record.size());
        assertEquals("1", record.get("a"));
        assertEquals("2", record.get(""));
        parser.close();
    }

    @Test
    public void testNullHeaderDuplicateAllowed() throws Exception {
        final CSVParser parser = CSVParser.parse("1,2\n",
                CSVFormat.DEFAULT.withAllowMissingColumnNames().withHeader("x", null));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals(2, record.size());
        assertEquals("1", record.get("x"));
        assertEquals("2", record.get((String) null));
        parser.close();
    }

    @Test
    public void testEmptyHeaderMapWhenNoHeaderRecord() throws Exception {
        // format header of length 0 but empty input => headerRecord stays null
        final CSVParser parser = CSVParser.parse("", CSVFormat.DEFAULT.withHeader());
        assertNotNull(parser.getHeaderMap());
        assertTrue(parser.getHeaderMap().isEmpty());
        assertTrue(parser.getRecords().isEmpty());
        parser.close();
    }

    // -------------------------------------------------------------------
    // nextRecord / token handling
    // -------------------------------------------------------------------

    @Test
    public void testNextRecordEmptyReturnsNull() throws Exception {
        final CSVParser parser = CSVParser.parse("", CSVFormat.DEFAULT);
        assertNull(parser.nextRecord());
        assertNull(parser.nextRecord());
        parser.close();
    }

    @Test
    public void testGetRecordsTrailingLineKeepEmptyLines() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b,c\n1,2,\n", CSVFormat.DEFAULT.withIgnoreEmptyLines(false));
        final CSVRecord record = parser.getRecords().get(1);
        assertEquals(3, record.size());
        assertEquals("", record.get(2));
        parser.close();
    }

    @Test
    public void testTrailingDelimiter() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b,\n", CSVFormat.DEFAULT.withTrailingDelimiter());
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals(2, record.size());
        assertEquals("a", record.get(0));
        assertEquals("b", record.get(1));
        parser.close();
    }

    @Test
    public void testTrailingDelimiterKeepsOtherEmpty() throws Exception {
        final CSVParser parser = CSVParser.parse("a,,b,\n", CSVFormat.DEFAULT.withTrailingDelimiter());
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals(3, record.size());
        assertEquals("a", record.get(0));
        assertEquals("", record.get(1));
        assertEquals("b", record.get(2));
        parser.close();
    }

    @Test
    public void testTrim() throws Exception {
        final CSVParser parser = CSVParser.parse(" a , b \n", CSVFormat.DEFAULT.withTrim());
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("a", record.get(0));
        assertEquals("b", record.get(1));
        parser.close();
    }

    @Test
    public void testNullString() throws Exception {
        final CSVParser parser = CSVParser.parse("a,N/A,c\n", CSVFormat.DEFAULT.withNullString("N/A"));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("a", record.get(0));
        assertNull(record.get(1));
        assertEquals("c", record.get(2));
        parser.close();
    }

    @Test
    public void testNullStringWithTrim() throws Exception {
        final CSVParser parser = CSVParser.parse("a, N/A ,c\n",
                CSVFormat.DEFAULT.withTrim().withNullString("N/A"));
        final CSVRecord record = parser.getRecords().get(0);
        assertNull(record.get(1));
        parser.close();
    }

    @Test
    public void testQuotedMultilineValue() throws Exception {
        final CSVParser parser = CSVParser.parse("a,\"b\nc\",d\n", CSVFormat.DEFAULT);
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals(3, record.size());
        assertEquals("b\nc", record.get(1));
        parser.close();
    }

    @Test
    public void testCommentSingleLine() throws Exception {
        final CSVParser parser = CSVParser.parse("#comment\na,b\n", CSVFormat.DEFAULT.withCommentMarker('#'));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("a", record.get(0));
        // the lexer trims the comment line, which also drops the comment marker itself
        assertEquals("comment", record.getComment());
        assertTrue(record.hasComment());
        parser.close();
    }

    @Test
    public void testCommentsMultipleAppended() throws Exception {
        final CSVParser parser = CSVParser.parse("#one\n#two\na,b\n",
                CSVFormat.DEFAULT.withCommentMarker('#'));
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals("one\ntwo", record.getComment());
        parser.close();
    }

    @Test
    public void testCommentOnlyNoRecord() throws Exception {
        final CSVParser parser = CSVParser.parse("#only comment\n",
                CSVFormat.DEFAULT.withCommentMarker('#'));
        assertTrue(parser.getRecords().isEmpty());
        parser.close();
    }

    // -------------------------------------------------------------------
    // recordNumber / line numbers / characterOffset
    // -------------------------------------------------------------------

    @Test
    public void testRecordNumbers() throws Exception {
        final CSVParser parser = CSVParser.parse("a\nb\nc\n", CSVFormat.DEFAULT);
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(1, records.get(0).getRecordNumber());
        assertEquals(2, records.get(1).getRecordNumber());
        assertEquals(3, records.get(2).getRecordNumber());
        assertEquals(3, parser.getRecordNumber());
        parser.close();
    }

    @Test
    public void testCharacterOffsetAndRecordNumber() throws Exception {
        final CSVParser parser = new CSVParser(new StringReader("a,b\n"), CSVFormat.DEFAULT, 100L, 5L);
        final CSVRecord record = parser.getRecords().get(0);
        assertEquals(100L, record.getCharacterPosition());
        assertEquals(5L, record.getRecordNumber());
        parser.close();
    }

    @Test
    public void testGetCurrentLineNumber() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b\nc,d\n", CSVFormat.DEFAULT);
        parser.getRecords();
        assertEquals(2, parser.getCurrentLineNumber());
        parser.close();
    }

    @Test
    public void testGetFirstEndOfLine() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b" + CRLF + "c,d" + CRLF, CSVFormat.DEFAULT);
        parser.getRecords();
        assertEquals(CRLF, parser.getFirstEndOfLine());
        parser.close();
    }

    // -------------------------------------------------------------------
    // Lifecycle: close / isClosed / iterator
    // -------------------------------------------------------------------

    @Test
    public void testCloseAndIsClosed() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT);
        assertFalse(parser.isClosed());
        parser.close();
        assertTrue(parser.isClosed());
    }

    @Test
    public void testIteratorAfterCloseHasNextFalse() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT);
        parser.close();
        assertFalse(parser.iterator().hasNext());
    }

    @Test
    public void testIteratorAfterCloseNextThrows() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT);
        parser.close();
        try {
            parser.iterator().next();
            fail("Expected NoSuchElementException");
        } catch (final NoSuchElementException e) {
            assertTrue(e.getMessage().contains("closed"));
        }
    }

    @Test
    public void testIteratorExhaustedNextThrows() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = parser.iterator();
        assertTrue(it.hasNext());
        assertNotNull(it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (final NoSuchElementException e) {
            assertTrue(e.getMessage().contains("No more CSV records"));
        }
        parser.close();
    }

    @Test
    public void testIteratorNextWithoutHasNext() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = parser.iterator();
        final CSVRecord record = it.next();
        assertEquals("a", record.get(0));
        parser.close();
    }

    @Test
    public void testIteratorRemoveUnsupported() throws Exception {
        final CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = parser.iterator();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
        parser.close();
    }

    @Test
    public void testIteratorReuseReturnsSameIterator() throws Exception {
        final CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT);
        assertTrue(parser.iterator() == parser.iterator());
        parser.close();
    }

    // -------------------------------------------------------------------
    // parse() from CSVFormat fluent API
    // -------------------------------------------------------------------

    @Test
    public void testFormatParseReader() throws Exception {
        final CSVParser parser = CSVFormat.DEFAULT.parse(new StringReader("a,b\n"));
        assertEquals(1, parser.getRecords().size());
        parser.close();
    }

    @Test
    public void testGetRecordsAfterPartialIteration() throws Exception {
        final CSVParser parser = CSVParser.parse("a\nb\nc\n", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = parser.iterator();
        assertEquals("a", it.next().get(0));
        final List<CSVRecord> remaining = parser.getRecords();
        assertEquals(2, remaining.size());
        assertEquals("b", remaining.get(0).get(0));
        parser.close();
    }

    @Test
    public void testEmptyLinesIgnored() throws Exception {
        final CSVParser parser = CSVParser.parse("\n\na,b\n\n\n", CSVFormat.DEFAULT);
        final List<CSVRecord> records = parser.getRecords();
        assertEquals(1, records.size());
        assertEquals("a", records.get(0).get(0));
        parser.close();
    }
}
