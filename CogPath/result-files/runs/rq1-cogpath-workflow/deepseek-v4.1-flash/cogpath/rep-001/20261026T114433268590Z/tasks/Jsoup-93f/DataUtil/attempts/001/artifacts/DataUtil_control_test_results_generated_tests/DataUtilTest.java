package org.jsoup.helper;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class DataUtilTest {


    @Test
    public void testGetCharsetFromContentTypeNullAndMissing() {
        assertNull(DataUtil.getCharsetFromContentType(null));
        assertNull(DataUtil.getCharsetFromContentType("text/html"));
        assertNull(DataUtil.getCharsetFromContentType("text/html; boundary=xyz"));
    }


    @Test
    public void testMimeBoundary() {
        String boundary = DataUtil.mimeBoundary();
        assertNotNull(boundary);
        assertEquals(DataUtil.boundaryLength, boundary.length());
        String allowed = "-_1234567890abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        for (int i = 0; i < boundary.length(); i++) {
            assertTrue(allowed.indexOf(boundary.charAt(i)) >= 0);
        }
        // two calls should generally differ
        assertNotEquals(boundary, DataUtil.mimeBoundary());
    }


    @Test
    public void testEmptyByteBuffer() {
        java.nio.ByteBuffer buffer = DataUtil.emptyByteBuffer();
        assertNotNull(buffer);
        assertEquals(0, buffer.capacity());
        assertEquals(0, buffer.remaining());
    }


    @Test
    public void testReadToByteBuffer() throws Exception {
        try {
            DataUtil.readToByteBuffer(new java.io.ByteArrayInputStream(new byte[0]), -1);
            fail("Expected IllegalArgumentException for negative maxSize");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    
        byte[] data = "Hello, World!".getBytes("UTF-8");
        java.nio.ByteBuffer unlimited = DataUtil.readToByteBuffer(new java.io.ByteArrayInputStream(data), 0);
        assertEquals(data.length, unlimited.remaining());
    
        java.nio.ByteBuffer limited = DataUtil.readToByteBuffer(new java.io.ByteArrayInputStream(data), 5);
        assertEquals(5, limited.remaining());
    }


    @Test
    public void testCrossStreams() throws Exception {
        byte[] data = "some data to copy across streams".getBytes("UTF-8");
        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream(data);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        DataUtil.crossStreams(in, out);
        assertArrayEquals(data, out.toByteArray());
    }


    @Test
    public void testParseInputStreamNull() throws Exception {
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(null, null, "http://example.com/", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("http://example.com/", doc.baseUri());
        assertEquals(0, doc.childNodeSize());
    }


    @Test
    public void testParseInputStreamUtf8Bom() throws Exception {
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] body = "<html><body><p>Hello</p></body></html>".getBytes("UTF-8");
        byte[] all = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, all, 0, bom.length);
        System.arraycopy(body, 0, all, bom.length, body.length);
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(all), null, "", org.jsoup.parser.Parser.htmlParser());
        assertEquals("Hello", doc.select("p").text());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamUtf16Bom() throws Exception {
        byte[] bom = new byte[]{(byte) 0xFF, (byte) 0xFE};
        byte[] body = "<html><body><p>Hi</p></body></html>".getBytes("UTF-16LE");
        byte[] all = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, all, 0, bom.length);
        System.arraycopy(body, 0, all, bom.length, body.length);
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(all), null, "", org.jsoup.parser.Parser.htmlParser());
        assertEquals("Hi", doc.select("p").text());
    }


    @Test
    public void testParseInputStreamMetaCharset() throws Exception {
        String html = "<html><head><meta charset=\"ISO-8859-1\"></head><body><p>caf\u00e9</p></body></html>";
        byte[] data = html.getBytes("ISO-8859-1");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertEquals("caf\u00e9", doc.select("p").text());
        assertEquals("ISO-8859-1", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamHttpEquivCharset() throws Exception {
        String html = "<html><head><meta http-equiv=\"Content-Type\" content=\"text/html; charset=ISO-8859-1\"></head><body><p>caf\u00e9</p></body></html>";
        byte[] data = html.getBytes("ISO-8859-1");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertEquals("caf\u00e9", doc.select("p").text());
    }


    @Test
    public void testParseInputStreamXmlDeclarationCharset() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?><root><p>caf\u00e9</p></root>";
        byte[] data = xml.getBytes("ISO-8859-1");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.xmlParser());
        assertEquals("caf\u00e9", doc.select("p").text());
    }


    @Test
    public void testParseInputStreamExplicitCharset() throws Exception {
        String html = "<html><body><p>caf\u00e9</p></body></html>";
        byte[] data = html.getBytes("ISO-8859-1");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), "ISO-8859-1", "", org.jsoup.parser.Parser.htmlParser());
        assertEquals("caf\u00e9", doc.select("p").text());
        assertEquals("ISO-8859-1", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamEmptyCharset() throws Exception {
        try {
            DataUtil.parseInputStream(new java.io.ByteArrayInputStream(new byte[0]), "", "", org.jsoup.parser.Parser.htmlParser());
            fail("Expected IllegalArgumentException for empty charset");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }


    @Test
    public void testLoadFromFile() throws Exception {
        java.io.File file = java.io.File.createTempFile("datautil", ".html");
        try {
            java.io.FileOutputStream fos = new java.io.FileOutputStream(file);
            fos.write("<html><body><p>file content</p></body></html>".getBytes("UTF-8"));
            fos.close();
            org.jsoup.nodes.Document doc = DataUtil.load(file, "UTF-8", "http://base/");
            assertEquals("file content", doc.select("p").text());
            assertEquals("http://base/", doc.baseUri());
        } finally {
            file.delete();
        }
    }


    @Test
    public void testLoadFromInputStream() throws Exception {
        byte[] data = "<html><body><p>stream content</p></body></html>".getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.load(new java.io.ByteArrayInputStream(data), "UTF-8", "");
        assertEquals("stream content", doc.select("p").text());
    
        byte[] xml = "<root><p>xml content</p></root>".getBytes("UTF-8");
        org.jsoup.nodes.Document xmlDoc = DataUtil.load(new java.io.ByteArrayInputStream(xml), "UTF-8", "", org.jsoup.parser.Parser.xmlParser());
        assertEquals("xml content", xmlDoc.select("p").text());
    }


    @Test
    public void testParseInputStreamNonEncodableCharset() throws Exception {
        // ISO-2022-CN can decode but not encode in many JVMs; guard with support check
        if (!java.nio.charset.Charset.isSupported("ISO-2022-CN")) {
            return;
        }
        java.nio.charset.Charset cs = java.nio.charset.Charset.forName("ISO-2022-CN");
        if (cs.canEncode()) {
            return;
        }
        byte[] data = "<html><body><p>test</p></body></html>".getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), "ISO-2022-CN", "", org.jsoup.parser.Parser.htmlParser());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamLargeStream() throws Exception {
        StringBuilder sb = new StringBuilder("<html><body>");
        for (int i = 0; i < 2000; i++) {
            sb.append("<p>line ").append(i).append("</p>");
        }
        sb.append("</body></html>");
        byte[] data = sb.toString().getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertEquals(2000, doc.select("p").size());
    }


    @Test
    public void testGetCharsetFromContentTypeVariants() {
        assertEquals("EUC-JP", DataUtil.getCharsetFromContentType("text/html; charset=EUC-JP"));
        assertEquals("UTF-8", DataUtil.getCharsetFromContentType("text/html; charset=\"UTF-8\""));
        assertEquals("UTF-8", DataUtil.getCharsetFromContentType("text/html; charset='UTF-8'"));
        assertEquals("utf-8", DataUtil.getCharsetFromContentType("text/html;charset=utf-8"));
        assertEquals("ISO-8859-1", DataUtil.getCharsetFromContentType("text/html; charset=ISO-8859-1"));
        // unsupported charset returns null
        assertNull(DataUtil.getCharsetFromContentType("text/html; charset=not-a-real-charset"));
        // illegal charset name returns null
        assertNull(DataUtil.getCharsetFromContentType("text/html; charset=bad charset!"));
    }


    @Test
    public void testParseInputStreamCommentXmlDeclNull() throws Exception {
        // Malformed XML declaration inside a comment: isXmlDeclaration() true, but asXmlDeclaration() returns null
        String html = "<!--?xml version=\"1.0\"?--><html><body><p>ok</p></body></html>";
        byte[] data = html.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("ok", doc.select("p").text());
        // The comment node should be present as the first child
        assertTrue(doc.childNodeSize() > 0);
        assertTrue(doc.childNode(0) instanceof org.jsoup.nodes.Comment);
    }


    @Test
    public void testParseInputStreamUncheckedIOExceptionOnStringParse() throws Exception {
        org.jsoup.parser.Parser throwingParser = new org.jsoup.parser.Parser(org.jsoup.parser.Parser.htmlParser().getTreeBuilder()) {
            @Override
            public org.jsoup.nodes.Document parseInput(String html, String baseUri) {
                throw new org.jsoup.UncheckedIOException(new java.io.IOException("boom"));
            }
        };
        byte[] data = "<html><body><p>x</p></body></html>".getBytes("UTF-8");
        try {
            DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), null, "", throwingParser);
            fail("Expected IOException to be propagated");
        } catch (java.io.IOException expected) {
            assertEquals("boom", expected.getMessage());
        }
    }


    @Test
    public void testParseInputStreamFullyReadMetaUtf8RetainsDoc() throws Exception {
        String html = "<html><head>"
            + "<meta charset=\"UTF-8\">"
            + "<meta name=\"viewport\" content=\"width=device-width\">"
            + "</head><body><p>hello</p></body></html>";
        byte[] data = html.getBytes("UTF-8");
        // small stream, fully read within firstReadBufferSize - 1 bytes
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("hello", doc.select("p").text());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamUncheckedIOExceptionOnReaderParse() throws Exception {
        org.jsoup.parser.Parser throwingParser = new org.jsoup.parser.Parser(org.jsoup.parser.Parser.htmlParser().getTreeBuilder()) {
            @Override
            public org.jsoup.nodes.Document parseInput(java.io.Reader input, String baseUri) {
                throw new org.jsoup.UncheckedIOException(new java.io.IOException("reader-boom"));
            }
        };
        byte[] data = "<html><body><p>x</p></body></html>".getBytes("UTF-8");
        try {
            DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), "UTF-8", "", throwingParser);
            fail("Expected IOException to be propagated");
        } catch (java.io.IOException expected) {
            assertEquals("reader-boom", expected.getMessage());
        }
    }


    @Test
    public void testParseInputStreamEmptyCharsetValidateThrows() throws Exception {
        byte[] data = "<html><body><p>x</p></body></html>".getBytes("UTF-8");
        try {
            DataUtil.parseInputStream(new java.io.ByteArrayInputStream(data), "", "", org.jsoup.parser.Parser.htmlParser());
            fail("Expected IllegalArgumentException for empty charset");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }


    @Test
    public void testParseInputStreamMetaHttpEquivWithoutCharsetRetainsDoc() throws Exception {
        String html = "<html><head>"
            + "<meta http-equiv=\"Content-Type\" content=\"text/html\">"
            + "</head><body><p>hello</p></body></html>";
        byte[] data = html.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("hello", doc.select("p").text());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamMetaCharsetTriggersRedecode() throws Exception {
        String html = "<html><head><meta charset=\"ISO-8859-1\"></head><body><p>caf\u00e9</p></body></html>";
        byte[] data = html.getBytes("ISO-8859-1");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("caf\u00e9", doc.select("p").text());
        assertEquals("ISO-8859-1", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamXmlDeclNonXmlNameFullyReadRetainsDoc() throws Exception {
        // Processing instruction <?foo ...?> becomes an XmlDeclaration named "foo" (not "xml"),
        // so foundCharset remains null. Small input => fullyRead == true => doc retained.
        String xml = "<?foo bar?><root><p>hi</p></root>";
        byte[] data = xml.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.xmlParser());
        assertNotNull(doc);
        assertEquals("hi", doc.select("p").text());
        assertTrue(doc.childNodeSize() > 0);
        assertTrue(doc.childNode(0) instanceof org.jsoup.nodes.XmlDeclaration);
        org.jsoup.nodes.XmlDeclaration decl = (org.jsoup.nodes.XmlDeclaration) doc.childNode(0);
        assertEquals("foo", decl.name());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamCommentNotXmlDeclFullyReadRetainsDoc() throws Exception {
        // Plain HTML comment (not an XML declaration) as the first child; no meta tags; small input.
        String html = "<!-- just a comment --><html><body><p>hello</p></body></html>";
        byte[] data = html.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("hello", doc.select("p").text());
        assertTrue(doc.childNodeSize() > 0);
        assertTrue(doc.childNode(0) instanceof org.jsoup.nodes.Comment);
        org.jsoup.nodes.Comment comment = (org.jsoup.nodes.Comment) doc.childNode(0);
        assertFalse(comment.isXmlDeclaration());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamXmlDeclUtf8FullyReadRetainsDoc() throws Exception {
        // XML declaration with UTF-8 encoding: foundCharset == defaultCharset (case-insensitive),
        // so no re-decode; small input => fullyRead == true => doc retained.
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root><p>hi</p></root>";
        byte[] data = xml.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.xmlParser());
        assertNotNull(doc);
        assertEquals("hi", doc.select("p").text());
        assertTrue(doc.childNodeSize() > 0);
        assertTrue(doc.childNode(0) instanceof org.jsoup.nodes.XmlDeclaration);
        org.jsoup.nodes.XmlDeclaration decl = (org.jsoup.nodes.XmlDeclaration) doc.childNode(0);
        assertEquals("xml", decl.name());
        assertEquals("UTF-8", decl.attr("encoding"));
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamXmlDeclNonXmlNamePathRetainsDoc() throws Exception {
        String xml = "<?foo bar?><root><p>hi</p></root>";
        byte[] data = xml.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.xmlParser());
        assertNotNull(doc);
        assertEquals("hi", doc.select("p").text());
        assertTrue(doc.childNodeSize() > 0);
        assertTrue(doc.childNode(0) instanceof org.jsoup.nodes.XmlDeclaration);
        org.jsoup.nodes.XmlDeclaration decl = (org.jsoup.nodes.XmlDeclaration) doc.childNode(0);
        assertEquals("foo", decl.name());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamFirstChildElementFullyReadRetainsDoc() throws Exception {
        String html = "<html><body><p>hello</p></body></html>";
        byte[] data = html.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("hello", doc.select("p").text());
        assertTrue(doc.childNodeSize() > 0);
        org.jsoup.nodes.Node first = doc.childNode(0);
        assertFalse(first instanceof org.jsoup.nodes.XmlDeclaration);
        assertFalse(first instanceof org.jsoup.nodes.Comment);
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamEmptyStreamNoBomNoMetaRetainsDoc() throws Exception {
        byte[] data = new byte[0];
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "http://base/", org.jsoup.parser.Parser.htmlParser());
        assertNotNull(doc);
        assertEquals("http://base/", doc.baseUri());
        assertEquals(1, doc.childNodeSize());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }


    @Test
    public void testParseInputStreamXmlDeclNonUtf8TriggersRedecode() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?><root><p>caf\u00e9</p></root>";
        byte[] data = xml.getBytes("ISO-8859-1");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.xmlParser());
        assertNotNull(doc);
        assertEquals("caf\u00e9", doc.select("p").text());
        assertEquals("ISO-8859-1", doc.outputSettings().charset().name());
        assertTrue(doc.childNodeSize() > 0);
        assertTrue(doc.childNode(0) instanceof org.jsoup.nodes.XmlDeclaration);
        org.jsoup.nodes.XmlDeclaration decl = (org.jsoup.nodes.XmlDeclaration) doc.childNode(0);
        assertEquals("xml", decl.name());
        assertEquals("ISO-8859-1", decl.attr("encoding"));
    }


    @Test
    public void testParseInputStreamXmlDeclNonXmlNameRetainsDoc() throws Exception {
        String xml = "<?foo bar?><root><p>hi</p></root>";
        byte[] data = xml.getBytes("UTF-8");
        org.jsoup.nodes.Document doc = DataUtil.parseInputStream(
            new java.io.ByteArrayInputStream(data), null, "", org.jsoup.parser.Parser.xmlParser());
        assertNotNull(doc);
        assertEquals("hi", doc.select("p").text());
        assertTrue(doc.childNodeSize() > 0);
        assertTrue(doc.childNode(0) instanceof org.jsoup.nodes.XmlDeclaration);
        org.jsoup.nodes.XmlDeclaration decl = (org.jsoup.nodes.XmlDeclaration) doc.childNode(0);
        assertEquals("foo", decl.name());
        assertEquals("UTF-8", doc.outputSettings().charset().name());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

