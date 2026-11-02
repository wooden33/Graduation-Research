package org.apache.commons.jxpath.ri.model.dom;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Text;
import org.w3c.dom.ProcessingInstruction;
import org.apache.commons.jxpath.ri.QName;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Text;
import org.w3c.dom.Comment;
import org.w3c.dom.ProcessingInstruction;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.Compiler;
import org.apache.commons.jxpath.ri.compiler.NodeNameTest;
import org.apache.commons.jxpath.ri.compiler.NodeTypeTest;
import org.apache.commons.jxpath.ri.compiler.ProcessingInstructionTest;

public class DOMNodePointerTest {


    @Test
    public void testGetNameVariants() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:x", "p:foo");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        org.apache.commons.jxpath.ri.QName qn = p.getName();
        assertEquals("p", qn.getPrefix());
        assertEquals("foo", qn.getName());
    
        org.w3c.dom.ProcessingInstruction pi = doc.createProcessingInstruction("tgt", "d");
        DOMNodePointer piPtr = new DOMNodePointer(pi, java.util.Locale.ENGLISH);
        org.apache.commons.jxpath.ri.QName piName = piPtr.getName();
        assertNull(piName.getPrefix());
        assertEquals("tgt", piName.getName());
    
        org.w3c.dom.Text text = doc.createTextNode("x");
        DOMNodePointer textPtr = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        org.apache.commons.jxpath.ri.QName textName = textPtr.getName();
        assertNull(textName.getPrefix());
        assertNull(textName.getName());
    }


    @Test
    public void testGetNamespaceURIVariants() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:def", "root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:foo", "urn:foo");
        doc.appendChild(root);
        DOMNodePointer p = new DOMNodePointer(root, java.util.Locale.ENGLISH);
    
        assertNull(p.getNamespaceURI((String) null));
        assertNull(p.getNamespaceURI(""));
        assertEquals(DOMNodePointer.XML_NAMESPACE_URI, p.getNamespaceURI("xml"));
        assertEquals(DOMNodePointer.XMLNS_NAMESPACE_URI, p.getNamespaceURI("xmlns"));
        assertEquals("urn:foo", p.getNamespaceURI("foo"));
        assertEquals("urn:foo", p.getNamespaceURI("foo"));
        assertNull(p.getNamespaceURI("unknown"));
    
        DOMNodePointer docPtr = new DOMNodePointer(doc, java.util.Locale.ENGLISH);
        assertNull(docPtr.getNamespaceURI("unknown2"));
    }


    @Test
    public void testGetDefaultNamespaceURI() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:def", "root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns", "urn:def");
        doc.appendChild(root);
        DOMNodePointer p = new DOMNodePointer(root, java.util.Locale.ENGLISH);
        assertEquals("urn:def", p.getDefaultNamespaceURI());
    
        org.w3c.dom.Element noNs = doc.createElement("plain");
        DOMNodePointer p2 = new DOMNodePointer(noNs, java.util.Locale.ENGLISH);
        assertNull(p2.getDefaultNamespaceURI());
    
        DOMNodePointer docPtr = new DOMNodePointer(doc, java.util.Locale.ENGLISH);
        assertEquals("urn:def", docPtr.getDefaultNamespaceURI());
    }


    @Test
    public void testBasicAccessors() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertSame(el, p.getBaseValue());
        assertSame(el, p.getImmediateNode());
        assertTrue(p.isActual());
        assertFalse(p.isCollection());
        assertEquals(1, p.getLength());
        assertTrue(p.isLeaf());
        assertEquals(el.hashCode(), p.hashCode());
        assertTrue(p.equals(p));
        assertFalse(p.equals(null));
        assertFalse(p.equals("x"));
        DOMNodePointer p2 = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertTrue(p.equals(p2));
        org.w3c.dom.Element el2 = doc.createElement("e2");
        DOMNodePointer p3 = new DOMNodePointer(el2, java.util.Locale.ENGLISH);
        assertFalse(p.equals(p3));
    }


    @Test
    public void testSetValueVariants() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer textPtr = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        textPtr.setValue("new");
        assertEquals("new", text.getNodeValue());
    
        org.w3c.dom.Text text2 = doc.createTextNode("old");
        root.appendChild(text2);
        DOMNodePointer textPtr2 = new DOMNodePointer(text2, java.util.Locale.ENGLISH);
        textPtr2.setValue("");
        assertNull(text2.getParentNode());
    
        org.w3c.dom.Element el = doc.createElement("el");
        root.appendChild(el);
        DOMNodePointer elPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        elPtr.setValue("hello");
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals("hello", el.getTextContent());
    
        org.w3c.dom.Element src = doc.createElement("src");
        src.appendChild(doc.createElement("a"));
        src.appendChild(doc.createElement("b"));
        elPtr.setValue(src);
        assertEquals(2, el.getChildNodes().getLength());
    
        org.w3c.dom.Text otherText = doc.createTextNode("t");
        elPtr.setValue(otherText);
        assertEquals(1, el.getChildNodes().getLength());
    
        elPtr.setValue(null);
        assertEquals(0, el.getChildNodes().getLength());
    }


    @Test
    public void testCreateAttributeVariants() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:def", "root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:p");
        doc.appendChild(root);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(root, java.util.Locale.ENGLISH);
    
        org.apache.commons.jxpath.Pointer attrPtr = p.createAttribute(ctx,
            new org.apache.commons.jxpath.ri.QName("plain"));
        assertNotNull(attrPtr);
        assertTrue(root.hasAttribute("plain"));
    
        org.apache.commons.jxpath.Pointer attrPtr2 = p.createAttribute(ctx,
            new org.apache.commons.jxpath.ri.QName("plain"));
        assertNotNull(attrPtr2);
    
        org.apache.commons.jxpath.Pointer attrPtr3 = p.createAttribute(ctx,
            new org.apache.commons.jxpath.ri.QName("p", "attr"));
        assertNotNull(attrPtr3);
        assertEquals("urn:p", root.getAttributeNodeNS("urn:p", "attr").getNamespaceURI());
    
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("bad", "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected
        }
    
        org.w3c.dom.Text text = doc.createTextNode("t");
        root.appendChild(text);
        DOMNodePointer textPtr = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            textPtr.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected exception");
        } catch (Exception ex) {
            // expected
        }
    }


    @Test
    public void testTestNodeNameTestMatching() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("p", "root"), "urn:test");
        assertTrue(DOMNodePointer.testNode(root, nt));
    
        javax.xml.parsers.DocumentBuilderFactory dbf2 = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc2 = dbf2.newDocumentBuilder().newDocument();
        org.w3c.dom.Element plain = doc2.createElement("root");
        doc2.appendChild(plain);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt2 =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("root"), null);
        assertTrue(DOMNodePointer.testNode(plain, nt2));
    }


    @Test
    public void testTestNodeNodeTypeNode() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_NODE);
        assertTrue(DOMNodePointer.testNode(el, nt));
    }


    @Test
    public void testGetNamespaceURIDocumentNoRoot() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        DOMNodePointer p = new DOMNodePointer(doc, java.util.Locale.ENGLISH);
        assertNull(p.getNamespaceURI("foo"));
    }


    @Test
    public void testAsPathWithNamespacePrefix() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        org.w3c.dom.Element child = doc.createElementNS("urn:test", "p:child");
        root.appendChild(child);
        DOMNodePointer parentPtr = new DOMNodePointer(root, java.util.Locale.ENGLISH);
        DOMNodePointer childPtr = new DOMNodePointer(parentPtr, child);
        String path = childPtr.asPath();
        assertTrue(path.endsWith("p:child[1]"));
    }


    @Test
    public void testAsPathNoNamespace() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Element child = doc.createElement("child");
        root.appendChild(child);
        DOMNodePointer parentPtr = new DOMNodePointer(root, java.util.Locale.ENGLISH);
        DOMNodePointer childPtr = new DOMNodePointer(parentPtr, child);
        String path = childPtr.asPath();
        assertTrue(path.endsWith("child[1]"));
    }


    @Test
    public void testCompareChildNodePointersAttributes() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        el.setAttribute("b", "2");
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, el.getAttributeNode("b"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        assertEquals(1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersChildren() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        org.w3c.dom.Element c2 = doc.createElement("c2");
        el.appendChild(c1);
        el.appendChild(c2);
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, c2);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, c1);
        assertEquals(1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueEmptyStringOnEmptyElement() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue("");
        assertEquals(0, el.getChildNodes().getLength());
    }


    @Test
    public void testCreateAttributeUnknownPrefix() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:x", "e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("bad", "x"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected
        }
    }


    @Test
    public void testCreateAttributeNonElement() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
        } catch (Exception ex) {
            // expected - super throws
        }
    }


    @Test
    public void testStaticGetNamespaceURIFound() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("p:foo");
        el.setAttribute("xmlns:p", "urn:p");
        doc.appendChild(el);
        assertEquals("urn:p", DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testStaticTestNodeVariants() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        doc.appendChild(root);
        org.w3c.dom.Element child = doc.createElementNS("urn:test", "p:child");
        root.appendChild(child);
        org.w3c.dom.Text text = doc.createTextNode("hello");
        child.appendChild(text);
        org.w3c.dom.Comment comment = doc.createComment("c");
        child.appendChild(comment);
        org.w3c.dom.ProcessingInstruction pi = doc.createProcessingInstruction("target", "data");
        child.appendChild(pi);
    
        assertTrue(DOMNodePointer.testNode(root, null));
    
        org.apache.commons.jxpath.ri.QName qn = new org.apache.commons.jxpath.ri.QName("p", "root");
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nameTest =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(qn, "urn:test");
        assertTrue(DOMNodePointer.testNode(root, nameTest));
        assertFalse(DOMNodePointer.testNode(child, nameTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeNameTest wildcardTest =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("*"));
        assertTrue(DOMNodePointer.testNode(root, wildcardTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeNameTest wildcardPrefixTest =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("p", "*"));
        assertFalse(DOMNodePointer.testNode(root, wildcardPrefixTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeNameTest noNsTest =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("root"), null);
        assertFalse(DOMNodePointer.testNode(root, noNsTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest nodeTypeTest =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_NODE);
        assertTrue(DOMNodePointer.testNode(text, nodeTypeTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest textTest =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_TEXT);
        assertTrue(DOMNodePointer.testNode(text, textTest));
        assertFalse(DOMNodePointer.testNode(comment, textTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest commentTest =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_COMMENT);
        assertTrue(DOMNodePointer.testNode(comment, commentTest));
        assertFalse(DOMNodePointer.testNode(text, commentTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest piTest =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_PI);
        assertTrue(DOMNodePointer.testNode(pi, piTest));
        assertFalse(DOMNodePointer.testNode(text, piTest));
    
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest defaultTest =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(999);
        assertFalse(DOMNodePointer.testNode(text, defaultTest));
    
        org.apache.commons.jxpath.ri.compiler.ProcessingInstructionTest piTargetTest =
            new org.apache.commons.jxpath.ri.compiler.ProcessingInstructionTest("target");
        assertTrue(DOMNodePointer.testNode(pi, piTargetTest));
        org.apache.commons.jxpath.ri.compiler.ProcessingInstructionTest piOtherTest =
            new org.apache.commons.jxpath.ri.compiler.ProcessingInstructionTest("other");
        assertFalse(DOMNodePointer.testNode(pi, piOtherTest));
        assertFalse(DOMNodePointer.testNode(text, piTargetTest));
    }


    @Test
    public void testStaticGetNamespaceURINotFound() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("plain");
        doc.appendChild(el);
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testTestNodeNameMatchNullNamespace() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("root"), null);
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testTestNodeNameTestOnNonElement() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("t"), null);
        assertFalse(DOMNodePointer.testNode(text, nt));
    }


    @Test
    public void testGetNamespaceURITextNodeUnknown() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        assertNull(p.getNamespaceURI("foo"));
    }


    @Test
    public void testGetNamespaceURIElementNoAttr() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertNull(p.getNamespaceURI("foo"));
    }


    @Test
    public void testAsPathElementNoPrefix() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        doc.appendChild(root);
        org.w3c.dom.Element child = doc.createElementNS("urn:test", "p:child");
        root.appendChild(child);
        DOMNodePointer docPtr = new DOMNodePointer(doc, java.util.Locale.ENGLISH);
        DOMNodePointer childPtr = new DOMNodePointer(docPtr, child);
        String path = childPtr.asPath();
        assertTrue(path.contains("node()[1]"));
    }


    @Test
    public void testAsPathProcessingInstruction() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.ProcessingInstruction pi = doc.createProcessingInstruction("target", "data");
        DOMNodePointer p = new DOMNodePointer(pi, java.util.Locale.ENGLISH);
        String path = p.asPath();
        assertTrue(path.contains("processing-instruction('target')"));
        assertTrue(path.endsWith("[1]"));
    }


    @Test
    public void testCompareChildNodePointersNeitherChild() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        el.appendChild(c1);
        doc.appendChild(el);
        org.w3c.dom.Element other1 = doc.createElement("o1");
        org.w3c.dom.Element other2 = doc.createElement("o2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, other1);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, other2);
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersNoChildren() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.w3c.dom.Element other1 = doc.createElement("o1");
        org.w3c.dom.Element other2 = doc.createElement("o2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, other1);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, other2);
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueTextNodeNonEmpty() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        p.setValue("new");
        assertEquals("new", text.getNodeValue());
    }


    @Test
    public void testCreateAttributeResolvablePrefix() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:def", "root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:p");
        doc.appendChild(root);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(root, java.util.Locale.ENGLISH);
        org.apache.commons.jxpath.Pointer attrPtr = p.createAttribute(ctx,
            new org.apache.commons.jxpath.ri.QName("p", "attr"));
        assertNotNull(attrPtr);
        assertEquals("urn:p", root.getAttributeNodeNS("urn:p", "attr").getNamespaceURI());
    }


    @Test
    public void testCreateAttributeUnknownPrefixThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:x", "e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("bad", "x"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected
        }
    }


    @Test
    public void testStaticGetNamespaceURIDocument() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:doc", "root");
        doc.appendChild(root);
        assertEquals("urn:doc", DOMNodePointer.getNamespaceURI(doc));
    }


    @Test
    public void testStaticGetNamespaceURIElement() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:el", "el");
        doc.appendChild(el);
        assertEquals("urn:el", DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testFindEnclosingAttributeNoAttr() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
    
        // No attribute anywhere in the ancestor chain -> null
        assertNull(DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    
        // Attribute present on the element itself -> its value
        el.setAttribute("xml:lang", "en");
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    
        // Attribute present on an enclosing element -> inherited value
        org.w3c.dom.Element child = doc.createElement("child");
        el.appendChild(child);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(child, "xml:lang"));
    
        // Empty attribute value is treated as absent -> null
        el.setAttribute("xml:lang", "");
        assertNull(DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    
        // Null node -> null
        assertNull(DOMNodePointer.findEnclosingAttribute(null, "xml:lang"));
    }


    @Test
    public void testNodeNameTestNamespaceEqual() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("p", "root"), "urn:test");
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testNodeUnknownTestReturnsFalse() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.ri.compiler.NodeTest unknown =
            new org.apache.commons.jxpath.ri.compiler.NodeTest() {
                public boolean testNode(org.apache.commons.jxpath.ri.model.NodePointer pointer) {
                    return false;
                }
            };
        assertFalse(DOMNodePointer.testNode(el, unknown));
    }


    @Test
    public void testGetNamespaceURIDetachedUnknown() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertNull(p.getNamespaceURI("foo"));
    }


    @Test
    public void testAsPathElementParentDomEmptyPath() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        DOMNodePointer docPtr = new DOMNodePointer(doc, java.util.Locale.ENGLISH);
        DOMNodePointer rootPtr = new DOMNodePointer(docPtr, root);
        String path = rootPtr.asPath();
        assertTrue(path.endsWith("root[1]"));
    }


    @Test
    public void testCompareChildNodePointersAttributesNotInMap() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        doc.appendChild(el);
        org.w3c.dom.Element other = doc.createElement("other");
        other.setAttribute("x", "1");
        other.setAttribute("y", "2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, other.getAttributeNode("x"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, other.getAttributeNode("y"));
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersFirstChild() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        org.w3c.dom.Element c2 = doc.createElement("c2");
        el.appendChild(c1);
        el.appendChild(c2);
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, c1);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, c2);
        assertEquals(-1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueTextNonEmpty() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        p.setValue("new");
        assertEquals("new", text.getNodeValue());
    }


    @Test
    public void testSetValueTextEmptyRemoves() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        p.setValue("");
        assertNull(text.getParentNode());
    }


    


    @Test
    public void testAsPathElementParentNotDom() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.ri.model.beans.NullPointer nullParent =
            new org.apache.commons.jxpath.ri.model.beans.NullPointer(
                new org.apache.commons.jxpath.ri.QName("null"), java.util.Locale.ENGLISH);
        DOMNodePointer p = new DOMNodePointer(nullParent, el);
        String path = p.asPath();
        assertEquals(nullParent.asPath(), path);
    }


    @Test
    public void testTestNodeNameTestNamespaceEqualPath() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("p", "root"), "urn:test");
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testTestNodeNodeTypeTextPath() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("hello");
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_TEXT);
        assertTrue(DOMNodePointer.testNode(text, nt));
    }


    @Test
    public void testGetNamespaceURIEmptyAttrReturnsNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:x", "e");
        el.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:foo", "");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertNull(p.getNamespaceURI("foo"));
    }


    @Test
    public void testAsPathElementUnresolvablePrefix() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        org.w3c.dom.Element child = doc.createElementNS("urn:other", "p:child");
        root.appendChild(child);
        DOMNodePointer docPtr = new DOMNodePointer(doc, java.util.Locale.ENGLISH);
        DOMNodePointer childPtr = new DOMNodePointer(docPtr, child);
        String path = childPtr.asPath();
        assertTrue(path.endsWith("node()[1]"));
    }


    @Test
    public void testAsPathTextNode() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        assertEquals("/text()[1]", p.asPath());
    }


    @Test
    public void testCompareChildNodePointersAttributeFirst() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        el.setAttribute("b", "2");
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, el.getAttributeNode("b"));
        assertEquals(-1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersAttributesNotInMapReturnsZero() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        doc.appendChild(el);
        org.w3c.dom.Element other = doc.createElement("other");
        other.setAttribute("x", "1");
        other.setAttribute("y", "2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, other.getAttributeNode("x"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, other.getAttributeNode("y"));
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueNonElementNode() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        org.w3c.dom.Comment comment = doc.createComment("c");
        p.setValue(comment);
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals(org.w3c.dom.Node.COMMENT_NODE, el.getFirstChild().getNodeType());
    }


    @Test
    public void testCreateAttributeUnresolvablePrefixThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:x", "e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("bad", "x"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected
        }
    }


    @Test
    public void testIsLanguage() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        root.setAttribute("xml:lang", "en-US");
        doc.appendChild(root);
        org.w3c.dom.Element child = doc.createElement("child");
        root.appendChild(child);
        DOMNodePointer p = new DOMNodePointer(child, java.util.Locale.ENGLISH);
        assertTrue(p.isLanguage("en"));
        assertFalse(p.isLanguage("fr"));
    
        org.w3c.dom.Element noLang = doc.createElement("noLang");
        root.appendChild(noLang);
        DOMNodePointer p2 = new DOMNodePointer(noLang, java.util.Locale.ENGLISH);
        assertTrue(p2.isLanguage("en"));
        assertFalse(p2.isLanguage("fr"));
    
        org.w3c.dom.Element detached = doc.createElement("detached");
        DOMNodePointer p3 = new DOMNodePointer(detached, java.util.Locale.ENGLISH);
        assertTrue(p3.isLanguage("en"));
        assertFalse(p3.isLanguage("fr"));
    }


    @Test
    public void testCreateAttributeNonElementDelegates() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected exception from super.createAttribute for non-Element node");
        } catch (Exception ex) {
            // expected - super throws for non-Element nodes
        }
    }


    @Test
    public void testNodeNameTestNamespaceEqualReturnsTrue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("p", "root"), "urn:test");
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testNodeTypeTextOnTextNode() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("hello");
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_TEXT);
        assertTrue(DOMNodePointer.testNode(text, nt));
    }


    @Test
    public void testAsPathElementParentPathEndsWithSlash() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        DOMNodePointer slashParent = new DOMNodePointer(root, java.util.Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        DOMNodePointer childPtr = new DOMNodePointer(slashParent, root);
        assertEquals("/root[1]", childPtr.asPath());
    }


    @Test
    public void testAsPathCommentDefaultBranch() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Comment comment = doc.createComment("c");
        DOMNodePointer p = new DOMNodePointer(comment, java.util.Locale.ENGLISH);
        assertEquals("", p.asPath());
    }


    @Test
    public void testCompareChildNodePointersAttributesNotInMapZero() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        doc.appendChild(el);
        org.w3c.dom.Element other = doc.createElement("other");
        other.setAttribute("x", "1");
        other.setAttribute("y", "2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, other.getAttributeNode("x"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, other.getAttributeNode("y"));
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersAttributeVsChild() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        el.appendChild(c1);
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, c1);
        assertEquals(-1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueTextEmptyRemovesNode() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        p.setValue("");
        assertNull(text.getParentNode());
    }


    @Test
    public void testSetValueTextNonEmptyUpdates() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        p.setValue("new");
        assertEquals("new", text.getNodeValue());
    }


    @Test
    public void testCreateAttributeNullResolverThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:x", "e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH) {
            public org.apache.commons.jxpath.ri.NamespaceResolver getNamespaceResolver() {
                return null;
            }
        };
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("p", "x"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected
        }
    }


    @Test
    public void testStaticGetNamespaceURIDocumentWithNs() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:doc", "root");
        doc.appendChild(root);
        assertEquals("urn:doc", DOMNodePointer.getNamespaceURI(doc));
    }


    @Test
    public void testStaticGetNamespaceURIDetachedElementNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("detached");
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testTestNodeNameTestNamespaceEqualMatch() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("p", "root"), "urn:test");
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testTestNodeNodeTypeTextOnText() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("hello");
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_TEXT);
        assertTrue(DOMNodePointer.testNode(text, nt));
    }


    @Test
    public void testAsPathElementEmptyParentPathNoNamespace() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        DOMNodePointer docPtr = new DOMNodePointer(doc, java.util.Locale.ENGLISH);
        DOMNodePointer rootPtr = new DOMNodePointer(docPtr, root);
        assertEquals("/root[1]", rootPtr.asPath());
    }


    @Test
    public void testCompareChildNodePointersBothAttrsNode2First() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        el.setAttribute("b", "2");
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, el.getAttributeNode("b"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        assertEquals(1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersChildVsAttribute() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        el.appendChild(c1);
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, c1);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        assertEquals(1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueEmptyElementWithElementValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        org.w3c.dom.Element src = doc.createElement("src");
        src.appendChild(doc.createElement("a"));
        src.appendChild(doc.createElement("b"));
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue(src);
        assertEquals(2, el.getChildNodes().getLength());
    }


    @Test
    public void testSetValueElementWithChildrenNonEmptyString() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        el.appendChild(doc.createElement("old"));
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue("hello");
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals("hello", el.getTextContent());
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuper() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected exception from super.createAttribute");
        } catch (Exception ex) {
            // expected
        }
    }


    @Test
    public void testStaticGetNamespaceURIPrefixedAttrFound() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("p:foo");
        el.setAttribute("xmlns:p", "urn:p");
        doc.appendChild(el);
        assertEquals("urn:p", DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testStaticGetNamespaceURIDetachedPrefixedNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("p:foo");
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testFindEnclosingAttributeEmptyAttrNoParent() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "");
        assertNull(DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testFindEnclosingAttributeNonEmpty() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "en");
        doc.appendChild(el);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    
        org.w3c.dom.Element child = doc.createElement("child");
        el.appendChild(child);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(child, "xml:lang"));
    
        el.setAttribute("xml:lang", "");
        assertNull(DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testNodeNameTestNullNamespaceBranch() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("root"), null);
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testNodeTypeTextOnCdata() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.CDATASection cdata = doc.createCDATASection("data");
        org.apache.commons.jxpath.ri.compiler.NodeTypeTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_TEXT);
        assertTrue(DOMNodePointer.testNode(cdata, nt));
    }


    @Test
    public void testAsPathParentEndsWithSlashNoNs() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        DOMNodePointer slashParent = new DOMNodePointer(root, java.util.Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        DOMNodePointer childPtr = new DOMNodePointer(slashParent, root);
        assertEquals("/root[1]", childPtr.asPath());
    }


    @Test
    public void testAsPathWithId() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH, "myid");
        assertEquals("id('myid')", p.asPath());
    }


    @Test
    public void testCompareChildNodePointersNode2Child() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        org.w3c.dom.Element c2 = doc.createElement("c2");
        el.appendChild(c1);
        el.appendChild(c2);
        doc.appendChild(el);
        org.w3c.dom.Element detached = doc.createElement("detached");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, detached);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, c1);
        assertEquals(1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueCommentOnEmptyElement() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        org.w3c.dom.Comment comment = doc.createComment("c");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue(comment);
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals(org.w3c.dom.Node.COMMENT_NODE, el.getFirstChild().getNodeType());
    }


    @Test
    public void testSetValueElementOnEmptyElement() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        org.w3c.dom.Element src = doc.createElement("src");
        src.appendChild(doc.createElement("a"));
        src.appendChild(doc.createElement("b"));
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue(src);
        assertEquals(2, el.getChildNodes().getLength());
    }


    @Test
    public void testCreateAttributeNonElementSuperThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected exception from super.createAttribute");
        } catch (Exception ex) {
            // expected
        }
    }


    @Test
    public void testStaticGetNamespaceURIDetachedNoNs() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testStaticGetNamespaceURIParentAttr() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element parent = doc.createElement("parent");
        parent.setAttribute("xmlns:p", "urn:p");
        doc.appendChild(parent);
        org.w3c.dom.Element child = doc.createElement("p:foo");
        parent.appendChild(child);
        assertEquals("urn:p", DOMNodePointer.getNamespaceURI(child));
    }


    @Test
    public void testFindEnclosingAttributeNonEmptyValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "en");
        doc.appendChild(el);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testCreateChildIteratorPositionFails() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createChild(ctx, new org.apache.commons.jxpath.ri.QName("child"), 5);
            fail("Expected JXPathException because no AbstractFactory is set on the context");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected - getAbstractFactory throws when no factory is configured
        }
    }


    @Test
    public void testCreateChildFactoryFails() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        ctx.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(org.apache.commons.jxpath.JXPathContext context,
                    org.apache.commons.jxpath.ri.model.NodePointer pointer,
                    Object parent, String name, int index) {
                return false;
            }
        });
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createChild(ctx, new org.apache.commons.jxpath.ri.QName("child"), 0);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException ex) {
            // expected
        }
    }


    @Test
    public void testNodeNameTestNullNsNullPrefixMatch() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("root"), null);
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testCompareChildNodePointersNeitherIsChildReturnsZero() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.appendChild(doc.createElement("c1"));
        doc.appendChild(el);
        org.w3c.dom.Element o1 = doc.createElement("o1");
        org.w3c.dom.Element o2 = doc.createElement("o2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, o1);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, o2);
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersBothAttrsNode1First() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        el.setAttribute("b", "2");
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, el.getAttributeNode("b"));
        assertEquals(-1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueEmptyElementWithElementValueClonesChildren() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        org.w3c.dom.Element src = doc.createElement("src");
        src.appendChild(doc.createElement("a"));
        src.appendChild(doc.createElement("b"));
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue(src);
        assertEquals(2, el.getChildNodes().getLength());
    }


    @Test
    public void testSetValueEmptyElementWithStringCreatesText() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue("hello");
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals("hello", el.getTextContent());
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected exception from super.createAttribute");
        } catch (Exception ex) {
            // expected
        }
    }


    @Test
    public void testStaticGetNamespaceURIDetachedNoAttrReturnsNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testFindEnclosingAttributeEmptyAttrNoParentReturnsNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "");
        assertNull(DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testRemoveRootThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.remove();
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected
        }
    }


    @Test
    public void testGetLocalNameFallbackNoColon() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("foo");
        assertEquals("foo", DOMNodePointer.getLocalName(el));
    }


    @Test
    public void testGetValueCommentTrimmed() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Comment comment = doc.createComment("  hi  ");
        DOMNodePointer p = new DOMNodePointer(comment, java.util.Locale.ENGLISH);
        assertEquals("hi", p.getValue());
    }


    @Test
    public void testGetValueElementStringValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.appendChild(doc.createTextNode("hello"));
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertEquals("hello", p.getValue());
    }


    @Test
    public void testInstanceTestNodeNullReturnsTrue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertTrue(p.testNode(null));
    }


    @Test
    public void testAsPathDetachedElementNoParentNoNs() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("root");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertEquals("", p.asPath());
    }


    @Test
    public void testChildIteratorNotNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        org.apache.commons.jxpath.ri.model.NodeIterator it =
            p.childIterator(null, false, null);
        assertNotNull(it);
        assertFalse(it.setPosition(1));
        assertNull(it.getNodePointer());
    }


    @Test
    public void testTestNodeNameTestNamespaceMatchReturnsTrue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        org.apache.commons.jxpath.ri.compiler.NodeNameTest nt =
            new org.apache.commons.jxpath.ri.compiler.NodeNameTest(
                new org.apache.commons.jxpath.ri.QName("p", "root"), "urn:test");
        assertTrue(DOMNodePointer.testNode(root, nt));
    }


    @Test
    public void testAsPathParentEndsWithSlashResolvablePrefix() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        DOMNodePointer slashParent = new DOMNodePointer(root, java.util.Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        DOMNodePointer childPtr = new DOMNodePointer(slashParent, root);
        assertEquals("/p:root[1]", childPtr.asPath());
    }


    @Test
    public void testCompareChildNodePointersBothAttrsNode1FoundFirst() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        el.setAttribute("b", "2");
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, el.getAttributeNode("b"));
        assertEquals(-1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersBothAttrsNotInMapReturnsZero() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        doc.appendChild(el);
        org.w3c.dom.Element other = doc.createElement("other");
        other.setAttribute("x", "1");
        other.setAttribute("y", "2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, other.getAttributeNode("x"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, other.getAttributeNode("y"));
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueTextNodeNonEmptyUpdatesValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        p.setValue("new");
        assertEquals("new", text.getNodeValue());
    }


    @Test
    public void testSetValueTextNodeEmptyRemovesNode() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Text text = doc.createTextNode("old");
        root.appendChild(text);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        p.setValue("");
        assertNull(text.getParentNode());
    }


    @Test
    public void testStaticGetNamespaceURIElementWithNs() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElementNS("urn:el", "el");
        doc.appendChild(el);
        assertEquals("urn:el", DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testFindEnclosingAttributeFound() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "en");
        doc.appendChild(el);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testCreateChildFactoryFailsThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        ctx.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(org.apache.commons.jxpath.JXPathContext context,
                    org.apache.commons.jxpath.ri.model.NodePointer pointer,
                    Object parent, String name, int index) {
                return false;
            }
        });
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createChild(ctx, new org.apache.commons.jxpath.ri.QName("child"), 0);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException ex) {
            // expected
        }
    }


    @Test
    public void testRemoveChildNode() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        org.w3c.dom.Element child = doc.createElement("child");
        root.appendChild(child);
        DOMNodePointer p = new DOMNodePointer(child, java.util.Locale.ENGLISH);
        p.remove();
        assertNull(child.getParentNode());
        assertEquals(0, root.getChildNodes().getLength());
    }


    


    @Test
    public void testStaticGetNamespaceURIDetachedPrefixedNoAttrReturnsNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("p:foo");
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testAsPathParentSlashResolvablePrefix() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        DOMNodePointer slashParent = new DOMNodePointer(root, java.util.Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        DOMNodePointer childPtr = new DOMNodePointer(slashParent, root);
        assertEquals("/p:root[1]", childPtr.asPath());
    }


    @Test
    public void testCompareChildNodePointersNode2IsChild() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        org.w3c.dom.Element c2 = doc.createElement("c2");
        el.appendChild(c1);
        el.appendChild(c2);
        doc.appendChild(el);
        org.w3c.dom.Element detached = doc.createElement("detached");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, detached);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, c1);
        assertEquals(1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersAttrVsNonAttr() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        el.appendChild(c1);
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, c1);
        assertEquals(-1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueEmptyElementWithCommentValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        org.w3c.dom.Comment comment = doc.createComment("c");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue(comment);
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals(org.w3c.dom.Node.COMMENT_NODE, el.getFirstChild().getNodeType());
    }


    @Test
    public void testStaticGetNamespaceURIWalksThroughNonElement() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("plain");
        doc.appendChild(el);
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testFindEnclosingAttributeFoundValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "en");
        doc.appendChild(el);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testCreateChildWholeCollectionFactoryFails() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        ctx.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(org.apache.commons.jxpath.JXPathContext context,
                    org.apache.commons.jxpath.ri.model.NodePointer pointer,
                    Object parent, String name, int index) {
                return false;
            }
        });
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createChild(ctx, new org.apache.commons.jxpath.ri.QName("child"),
                org.apache.commons.jxpath.ri.model.NodePointer.WHOLE_COLLECTION);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException ex) {
            // expected
        }
    }


    @Test
    public void testNamespacePointerReturnsPointer() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        org.apache.commons.jxpath.ri.model.NodePointer np = p.namespacePointer("p");
        assertNotNull(np);
        assertTrue(np instanceof org.apache.commons.jxpath.ri.model.dom.NamespacePointer);
    }


    @Test
    public void testAsPathParentEndsWithSlashNoNamespace() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("root");
        doc.appendChild(root);
        DOMNodePointer slashParent = new DOMNodePointer(root, java.util.Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        DOMNodePointer childPtr = new DOMNodePointer(slashParent, root);
        assertEquals("/root[1]", childPtr.asPath());
    }


    @Test
    public void testCompareChildNodePointersChildVsAttributeReturnsOne() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("a", "1");
        org.w3c.dom.Element c1 = doc.createElement("c1");
        el.appendChild(c1);
        doc.appendChild(el);
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, c1);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, el.getAttributeNode("a"));
        assertEquals(1, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueEmptyElementWithCommentNodeValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        org.w3c.dom.Comment comment = doc.createComment("c");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue(comment);
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals(org.w3c.dom.Node.COMMENT_NODE, el.getFirstChild().getNodeType());
    }


    @Test
    public void testSetValueElementWithChildrenAndNonEmptyString() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        el.appendChild(doc.createElement("old"));
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue("hello");
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals("hello", el.getTextContent());
    }


    @Test
    public void testStaticGetNamespaceURIDocumentWithNamespace() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:doc", "root");
        doc.appendChild(root);
        assertEquals("urn:doc", DOMNodePointer.getNamespaceURI(doc));
    }


    @Test
    public void testFindEnclosingAttributeFoundNonEmpty() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "en");
        doc.appendChild(el);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testFindEnclosingAttributeEmptyValueDetachedReturnsNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "");
        assertNull(DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperThrowsFixed() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected exception from super.createAttribute");
        } catch (Exception ex) {
            // expected
        }
    }


    @Test
    public void testAsPathDetachedElementNoParentNoNamespace() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("root");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        assertEquals("", p.asPath());
    }


    @Test
    public void testCreateChildWholeCollectionFactoryFailsThrows() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        ctx.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(org.apache.commons.jxpath.JXPathContext context,
                    org.apache.commons.jxpath.ri.model.NodePointer pointer,
                    Object parent, String name, int index) {
                return false;
            }
        });
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        try {
            p.createChild(ctx, new org.apache.commons.jxpath.ri.QName("child"),
                org.apache.commons.jxpath.ri.model.NodePointer.WHOLE_COLLECTION);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException ex) {
            // expected
        }
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperThrowsFixed2() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected exception from super.createAttribute");
        } catch (Exception ex) {
            // expected
        }
    }


    @Test
    public void testCompareChildNodePointersNoChildrenReturnsZero() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        doc.appendChild(el);
        org.w3c.dom.Element o1 = doc.createElement("o1");
        org.w3c.dom.Element o2 = doc.createElement("o2");
        DOMNodePointer parentPtr = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        DOMNodePointer p1 = new DOMNodePointer(parentPtr, o1);
        DOMNodePointer p2 = new DOMNodePointer(parentPtr, o2);
        assertEquals(0, parentPtr.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueEmptyElementWithNonEmptyString() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue("hello");
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals(org.w3c.dom.Node.TEXT_NODE, el.getFirstChild().getNodeType());
        assertEquals("hello", el.getTextContent());
    }


    @Test
    public void testStaticGetNamespaceURIPrefixAttrOnSelf() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("p:foo");
        el.setAttribute("xmlns:p", "urn:p");
        doc.appendChild(el);
        assertEquals("urn:p", DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testStaticGetNamespaceURIWalksNonElementAncestorReturnsNull() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("plain");
        doc.appendChild(el);
        assertNull(DOMNodePointer.getNamespaceURI(el));
    }


    @Test
    public void testFindEnclosingAttributeReturnsValue() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("e");
        el.setAttribute("xml:lang", "en");
        doc.appendChild(el);
        assertEquals("en", DOMNodePointer.findEnclosingAttribute(el, "xml:lang"));
    }


    


    @Test
    public void testAsPathEmptyParentPathResolvablePrefixNoId() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElementNS("urn:test", "p:root");
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:test");
        doc.appendChild(root);
        DOMNodePointer emptyParent = new DOMNodePointer(root, java.util.Locale.ENGLISH) {
            public String asPath() {
                return "";
            }
        };
        DOMNodePointer childPtr = new DOMNodePointer(emptyParent, root);
        assertEquals("/p:root[1]", childPtr.asPath());
    }


    @Test
    public void testSetValueEmptyElementWithCommentNodeValueFixed() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Element el = doc.createElement("el");
        doc.appendChild(el);
        org.w3c.dom.Comment comment = doc.createComment("c");
        DOMNodePointer p = new DOMNodePointer(el, java.util.Locale.ENGLISH);
        p.setValue(comment);
        assertEquals(1, el.getChildNodes().getLength());
        assertEquals(org.w3c.dom.Node.COMMENT_NODE, el.getFirstChild().getNodeType());
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperThrowsRenamed() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        org.w3c.dom.Document doc = dbf.newDocumentBuilder().newDocument();
        org.w3c.dom.Text text = doc.createTextNode("t");
        org.apache.commons.jxpath.JXPathContext ctx = org.apache.commons.jxpath.JXPathContext.newContext(doc);
        DOMNodePointer p = new DOMNodePointer(text, java.util.Locale.ENGLISH);
        try {
            p.createAttribute(ctx, new org.apache.commons.jxpath.ri.QName("x"));
            fail("Expected JXPathException from super.createAttribute");
        } catch (org.apache.commons.jxpath.JXPathException ex) {
            // expected
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

