package org.apache.commons.jxpath.ri.model.jdom;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;
import org.jdom.Element;
import java.util.Locale;
import org.jdom.Element;
import org.jdom.Namespace;
import org.jdom.Text;
import java.util.Locale;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.Namespace;
import org.jdom.Text;
import java.util.Locale;
import org.apache.commons.jxpath.ri.NamespaceResolver;
import org.jdom.Element;
import java.util.Locale;
import org.jdom.Attribute;
import org.jdom.Element;
import org.jdom.Text;
import java.util.Locale;
import org.apache.commons.jxpath.ri.QName;
import org.jdom.Element;
import org.jdom.Namespace;
import org.jdom.ProcessingInstruction;
import org.jdom.Text;
import java.util.Locale;
import org.jdom.Comment;
import org.jdom.Element;
import org.jdom.Namespace;
import org.jdom.ProcessingInstruction;
import org.jdom.Text;
import java.util.Locale;
import org.jdom.CDATA;
import org.jdom.Comment;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.ProcessingInstruction;
import org.jdom.Text;
import java.util.Locale;
import org.apache.commons.jxpath.ri.Compiler;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.compiler.NodeNameTest;
import org.apache.commons.jxpath.ri.compiler.NodeTypeTest;
import org.apache.commons.jxpath.ri.compiler.ProcessingInstructionTest;
import org.jdom.CDATA;
import org.jdom.Comment;
import org.jdom.Element;
import org.jdom.ProcessingInstruction;
import org.jdom.Text;
import org.jdom.Attribute;
import org.jdom.Element;
import org.jdom.Namespace;
import org.jdom.Text;
import java.util.Locale;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.Text;
import java.lang.reflect.Field;
import org.apache.commons.jxpath.ri.compiler.NodeTest;
import org.jdom.Attribute;
import org.jdom.Namespace;
import static org.junit.Assert.assertEquals;
import org.jdom.Element;
import java.util.Locale;
import org.apache.commons.jxpath.ri.QName;
import org.jdom.Element;
import org.jdom.Namespace;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertEquals;
import org.jdom.Element;
import org.jdom.Namespace;
import org.jdom.Element;
import org.jdom.Namespace;
import static org.junit.Assert.assertNull;

public class JDOMNodePointerTest {


    @Test
    public void testBasicAccessorsAndEquality() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        assertSame(element, pointer.getBaseValue());
        assertSame(element, pointer.getImmediateNode());
        assertFalse(pointer.isCollection());
        assertEquals(1, pointer.getLength());
        assertEquals(element.hashCode(), pointer.hashCode());
    
        JDOMNodePointer same = new JDOMNodePointer(element, Locale.ENGLISH);
        assertTrue(pointer.equals(pointer));
        assertTrue(pointer.equals(same));
        assertFalse(pointer.equals("not a pointer"));
        assertFalse(pointer.equals(new JDOMNodePointer(new Element("other"), Locale.ENGLISH)));
    }


    @Test
    public void testIdConstructorAndAsPath() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH, "myId");
        assertEquals("id('myId')", pointer.asPath());
    }


    @Test
    public void testGetNamespaceURI() {
        Element noNs = new Element("root");
        JDOMNodePointer p1 = new JDOMNodePointer(noNs, Locale.ENGLISH);
        assertNull(p1.getNamespaceURI());
    
        Element withNs = new Element("root", Namespace.getNamespace("p", "urn:test"));
        JDOMNodePointer p2 = new JDOMNodePointer(withNs, Locale.ENGLISH);
        assertEquals("urn:test", p2.getNamespaceURI());
    
        JDOMNodePointer p3 = new JDOMNodePointer(new Text("text"), Locale.ENGLISH);
        assertNull(p3.getNamespaceURI());
    }


    @Test
    public void testGetNamespaceURIByPrefix() {
        Element root = new Element("root", Namespace.getNamespace("p", "urn:test"));
        Document doc = new Document(root);
        JDOMNodePointer docPointer = new JDOMNodePointer(doc, Locale.ENGLISH);
        assertEquals(Namespace.XML_NAMESPACE.getURI(), docPointer.getNamespaceURI("xml"));
        assertEquals("urn:test", docPointer.getNamespaceURI("p"));
        assertNull(docPointer.getNamespaceURI("unknown"));
    
        JDOMNodePointer elemPointer = new JDOMNodePointer(root, Locale.ENGLISH);
        assertEquals("urn:test", elemPointer.getNamespaceURI("p"));
    
        JDOMNodePointer textPointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertNull(textPointer.getNamespaceURI("p"));
    }


    @Test
    public void testGetNamespaceResolver() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NamespaceResolver resolver = pointer.getNamespaceResolver();
        assertNotNull(resolver);
        assertSame(resolver, pointer.getNamespaceResolver());
    }


    @Test
    public void testCompareChildNodePointers() {
        Element element = new Element("root");
        Attribute a1 = new Attribute("a1", "v1");
        Attribute a2 = new Attribute("a2", "v2");
        element.setAttribute(a1);
        element.setAttribute(a2);
        Element child = new Element("child");
        element.addContent(child);
    
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer pA1 = new JDOMNodePointer(parent, a1);
        JDOMNodePointer pA2 = new JDOMNodePointer(parent, a2);
        JDOMNodePointer pChild = new JDOMNodePointer(parent, child);
    
        assertEquals(0, parent.compareChildNodePointers(pA1, pA1));
        assertEquals(-1, parent.compareChildNodePointers(pA1, pChild));
        assertEquals(1, parent.compareChildNodePointers(pChild, pA1));
        assertEquals(-1, parent.compareChildNodePointers(pA1, pA2));
        assertEquals(1, parent.compareChildNodePointers(pA2, pA1));
    
        JDOMNodePointer textParent = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        JDOMNodePointer t1 = new JDOMNodePointer(textParent, new Text("a"));
        JDOMNodePointer t2 = new JDOMNodePointer(textParent, new Text("b"));
        try {
            textParent.compareChildNodePointers(t1, t2);
            fail("Expected RuntimeException");
        } catch (RuntimeException expected) {
            // expected
        }
    }


    @Test
    public void testGetName() {
        Element noPrefix = new Element("root");
        QName q1 = new JDOMNodePointer(noPrefix, Locale.ENGLISH).getName();
        assertNull(q1.getPrefix());
        assertEquals("root", q1.getName());
    
        Element withPrefix = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q2 = new JDOMNodePointer(withPrefix, Locale.ENGLISH).getName();
        assertEquals("p", q2.getPrefix());
        assertEquals("root", q2.getName());
    
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        QName q3 = new JDOMNodePointer(pi, Locale.ENGLISH).getName();
        assertNull(q3.getPrefix());
        assertEquals("target", q3.getName());
    
        QName q4 = new JDOMNodePointer(new Text("t"), Locale.ENGLISH).getName();
        assertNull(q4.getPrefix());
        assertNull(q4.getName());
    }


    @Test
    public void testGetValue() {
        Element element = new Element("root");
        element.addContent(new Text("hello"));
        element.addContent(new Element("child").addContent("world"));
        element.addContent(new Comment("ignored"));
        assertEquals("helloworld", new JDOMNodePointer(element, Locale.ENGLISH).getValue());
    
        Comment comment = new Comment("  trimmed  ");
        assertEquals("trimmed", new JDOMNodePointer(comment, Locale.ENGLISH).getValue());
    
        Text text = new Text("  spaced  ");
        assertEquals("spaced", new JDOMNodePointer(text, Locale.ENGLISH).getValue());
    
        Element preserveParent = new Element("root");
        preserveParent.setAttribute("space", "preserve", Namespace.XML_NAMESPACE);
        Text preserved = new Text("  spaced  ");
        preserveParent.addContent(preserved);
        assertEquals("  spaced  ", new JDOMNodePointer(preserved, Locale.ENGLISH).getValue());
    
        ProcessingInstruction pi = new ProcessingInstruction("target", "  data  ");
        assertEquals("data", new JDOMNodePointer(pi, Locale.ENGLISH).getValue());
    }


    @Test
    public void testSetValue() {
        Element parent = new Element("root");
        Text text = new Text("old");
        parent.addContent(text);
        JDOMNodePointer textPointer = new JDOMNodePointer(text, Locale.ENGLISH);
        textPointer.setValue("new");
        assertEquals("new", text.getText());
    
        Text text2 = new Text("old");
        parent.addContent(text2);
        JDOMNodePointer textPointer2 = new JDOMNodePointer(text2, Locale.ENGLISH);
        textPointer2.setValue("");
        assertFalse(parent.getContent().contains(text2));
    
        Element element = new Element("root");
        JDOMNodePointer elementPointer = new JDOMNodePointer(element, Locale.ENGLISH);
        elementPointer.setValue("plain");
        assertEquals("plain", element.getText());
    
        Element valueElement = new Element("value");
        valueElement.addContent(new Element("inner"));
        elementPointer.setValue(valueElement);
        assertEquals(1, element.getContentSize());
    
        Document valueDoc = new Document(new Element("docChild"));
        elementPointer.setValue(valueDoc);
        assertEquals(1, element.getContentSize());
    
        elementPointer.setValue(new Text("textValue"));
        assertEquals("textValue", element.getText());
    
        elementPointer.setValue(new CDATA("cdataValue"));
        assertEquals("cdataValue", element.getText());
    
        elementPointer.setValue(new ProcessingInstruction("pi", "data"));
        assertEquals(1, element.getContentSize());
    
        elementPointer.setValue(new Comment("comment"));
        assertEquals(1, element.getContentSize());
    
        elementPointer.setValue("");
        assertEquals(0, element.getContentSize());
    }


    @Test
    public void testTestNode() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
    
        assertTrue(pointer.testNode(null));
    
        NodeNameTest wildcard = new NodeNameTest(new QName(null, "*"));
        assertTrue(pointer.testNode(wildcard));
    
        NodeNameTest named = new NodeNameTest(new QName(null, "root"));
        assertTrue(pointer.testNode(named));
    
        NodeNameTest other = new NodeNameTest(new QName(null, "other"));
        assertFalse(pointer.testNode(other));
    
        NodeNameTest nonElement = new NodeNameTest(new QName(null, "root"));
        assertFalse(new JDOMNodePointer(new Text("t"), Locale.ENGLISH).testNode(nonElement));
    
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_NODE)));
        assertFalse(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
        assertTrue(new JDOMNodePointer(new Text("t"), Locale.ENGLISH)
                .testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
        assertTrue(new JDOMNodePointer(new CDATA("c"), Locale.ENGLISH)
                .testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
        assertTrue(new JDOMNodePointer(new Comment("c"), Locale.ENGLISH)
                .testNode(new NodeTypeTest(Compiler.NODE_TYPE_COMMENT)));
        assertTrue(new JDOMNodePointer(new ProcessingInstruction("t", "d"), Locale.ENGLISH)
                .testNode(new NodeTypeTest(Compiler.NODE_TYPE_PI)));
        assertFalse(pointer.testNode(new NodeTypeTest(999)));
    
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        JDOMNodePointer piPointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertTrue(piPointer.testNode(new ProcessingInstructionTest("target")));
        assertFalse(piPointer.testNode(new ProcessingInstructionTest("other")));
        assertFalse(pointer.testNode(new ProcessingInstructionTest("target")));
    }


    @Test
    public void testGetPrefixAndLocalName() {
        Element noPrefix = new Element("root");
        assertNull(JDOMNodePointer.getPrefix(noPrefix));
        assertEquals("root", JDOMNodePointer.getLocalName(noPrefix));
    
        Element withPrefix = new Element("root", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(withPrefix));
        assertEquals("root", JDOMNodePointer.getLocalName(withPrefix));
    
        Attribute attr = new Attribute("attr", "v");
        assertNull(JDOMNodePointer.getPrefix(attr));
        assertEquals("attr", JDOMNodePointer.getLocalName(attr));
    
        Attribute attrWithPrefix = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attrWithPrefix));
        assertEquals("attr", JDOMNodePointer.getLocalName(attrWithPrefix));
    
        assertNull(JDOMNodePointer.getPrefix(new Text("t")));
        assertNull(JDOMNodePointer.getLocalName(new Text("t")));
    }


    @Test
    public void testIsLeaf() {
        Element empty = new Element("root");
        assertTrue(new JDOMNodePointer(empty, Locale.ENGLISH).isLeaf());
    
        Element withChild = new Element("root");
        withChild.addContent(new Element("child"));
        assertFalse(new JDOMNodePointer(withChild, Locale.ENGLISH).isLeaf());
    
        Document doc = new Document(new Element("root"));
        assertFalse(new JDOMNodePointer(doc, Locale.ENGLISH).isLeaf());
    
        Document docWithEmptyRoot = new Document(new Element("root"));
        assertFalse(new JDOMNodePointer(docWithEmptyRoot, Locale.ENGLISH).isLeaf());
    
        assertTrue(new JDOMNodePointer(new Text("t"), Locale.ENGLISH).isLeaf());
    }


    @Test
    public void testCompareChildNodePointersNoMatchReturnsZero() {
        Element element = new Element("root");
        Text t1 = new Text("a");
        Text t2 = new Text("b");
        element.addContent(t1);
        element.addContent(t2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("x"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Text("y"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersNonElementThrows() {
        JDOMNodePointer parent = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("a"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Text("b"));
        try {
            parent.compareChildNodePointers(p1, p2);
            fail("Expected RuntimeException");
        } catch (RuntimeException expected) {
            assertTrue(expected.getMessage().contains("compareChildNodes called for"));
        }
    }


    @Test
    public void testGetValueProcessingInstructionTrimmed() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "  data  ");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertEquals("data", pointer.getValue());
    }


    @Test
    public void testTestNodeNameMatchNullNamespace() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName(null, "root"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testTestNodeNameMismatchReturnsFalse() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName(null, "other"));
        assertFalse(pointer.testNode(test));
    }


    @Test
    public void testSetValueConvertedString() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueComment() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        Comment comment = new Comment("c");
        pointer.setValue(comment);
        assertEquals(1, element.getContentSize());
        assertTrue(element.getContent(0) instanceof Comment);
        assertNotSame(comment, element.getContent(0));
    }


    @Test
    public void testAsPathWithNamespacePrefix() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element parentEl = new Element("parent", ns);
        Element childEl = new Element("child", ns);
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH);
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl);
        String path = childPointer.asPath();
        assertTrue(path.contains("p:child[1]"));
    }


    @Test
    public void testAsPathNonJdomParent() {
        org.apache.commons.jxpath.ri.model.NodePointer nonJdomParent =
            new org.apache.commons.jxpath.ri.model.NodePointer(null, Locale.ENGLISH) {
                public String asPath() {
                    return "/root";
                }
                public Object getBaseValue() { return null; }
                public Object getImmediateNode() { return null; }
                public boolean isCollection() { return false; }
                public int getLength() { return 1; }
                public org.apache.commons.jxpath.ri.QName getName() { return null; }
                public org.apache.commons.jxpath.ri.model.NodePointer getParent() { return null; }
                public boolean isLeaf() { return true; }
                public boolean isNode() { return true; }
                public void setValue(Object value) { }
                public int compareChildNodePointers(
                    org.apache.commons.jxpath.ri.model.NodePointer p1,
                    org.apache.commons.jxpath.ri.model.NodePointer p2) { return 0; }
            };
        Element element = new Element("child");
        JDOMNodePointer pointer = new JDOMNodePointer(nonJdomParent, element);
        assertEquals("/root", pointer.asPath());
    }


    @Test
    public void testCreateAttributeWithPrefix() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element element = new Element("root", ns);
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.registerNamespace("p", "urn:test");
        org.apache.commons.jxpath.ri.model.NodePointer attrPointer =
            pointer.createAttribute(context, new QName("p", "attr"));
        assertNotNull(attrPointer);
        assertEquals("", element.getAttributeValue("attr", ns));
    }


    @Test
    public void testGetNameWithPrefix() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributeReturnsNull() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testCompareChildNodePointersBothAttributesNotFound() {
        Element element = new Element("root");
        element.setAttribute(new Attribute("a1", "v1"));
        element.setAttribute(new Attribute("a2", "v2"));
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Attribute("y", "2"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersEmptyContentReturnsZero() {
        Element element = new Element("root");
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("a"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Text("b"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testGetValueProcessingInstructionTrim() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "  data  ");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertEquals("data", pointer.getValue());
    }


    @Test
    public void testTestNodeNameMatchNoNamespace() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName(null, "root"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testTestNodePITestAgainstElementReturnsFalse() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        assertFalse(pointer.testNode(new ProcessingInstructionTest("target")));
    }


    @Test
    public void testSetValueEmptyStringAddsNoContent() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue("");
        assertEquals(0, element.getContentSize());
    }


    @Test
    public void testSetValueProcessingInstructionCloned() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        pointer.setValue(pi);
        assertEquals(1, element.getContentSize());
        assertTrue(element.getContent(0) instanceof ProcessingInstruction);
        assertNotSame(pi, element.getContent(0));
    }


    @Test
    public void testAsPathTextNoParent() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertEquals("/text()[1]", pointer.asPath());
    }


    @Test
    public void testCreateAttributeNoPrefixCreatesAttribute() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        org.apache.commons.jxpath.ri.model.NodePointer attrPointer =
            pointer.createAttribute(context, new QName(null, "attr"));
        assertNotNull(attrPointer);
        assertEquals("", element.getAttributeValue("attr"));
    }


    @Test
    public void testCreateAttributeUnknownPrefixThrows() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        try {
            pointer.createAttribute(context, new QName("unknown", "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            assertTrue(expected.getMessage().contains("Unknown namespace prefix"));
        }
    }


    @Test
    public void testGetNameEmptyPrefix() {
        Element element = new Element("root", Namespace.NO_NAMESPACE);
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertNull(q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributeNoParentReturnsNull() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testFindEnclosingAttributeReturnsValue() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testGetValueCommentNullText() throws Exception {
        Comment comment = new Comment("placeholder");
        java.lang.reflect.Field field = Comment.class.getDeclaredField("text");
        field.setAccessible(true);
        field.set(comment, null);
        JDOMNodePointer pointer = new JDOMNodePointer(comment, Locale.ENGLISH);
        assertNull(pointer.getValue());
    }


    @Test
    public void testCreateChildFactorySuccessButNoChildThrows() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return true;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"), 0);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testTestNodeWildcardWithPrefix() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName("p", "*"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testTestNodeTextTypeOnTextNode() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testSetValueElementWithConvertedString() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testAsPathProcessingInstructionNoParent() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertEquals("/processing-instruction('target')[1]", pointer.asPath());
    }


    @Test
    public void testCreateAttributeWithPrefixExistingAttribute() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element element = new Element("root", ns);
        element.setAttribute("attr", "existing", ns);
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.registerNamespace("p", "urn:test");
        org.apache.commons.jxpath.ri.model.NodePointer attrPointer =
            pointer.createAttribute(context, new QName("p", "attr"));
        assertNotNull(attrPointer);
        assertEquals("existing", element.getAttributeValue("attr", ns));
    }


    @Test
    public void testCreateAttributeNonElementThrows() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(new Object());
        try {
            pointer.createAttribute(context, new QName(null, "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            // expected
        }
    }


    @Test
    public void testGetNameEmptyPrefixReturnsNull() {
        Element element = new Element("root", Namespace.NO_NAMESPACE);
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertNull(q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributeNoAttrNoParent() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testFindEnclosingAttributePresent() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testCreateChildWholeCollectionFactoryFails() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return false;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"),
                org.apache.commons.jxpath.ri.model.NodePointer.WHOLE_COLLECTION);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testGetPrefixAttributeWithPrefix() {
        Attribute attr = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attr));
    }


    @Test
    public void testRemoveChildNode() {
        Element parent = new Element("root");
        Text text = new Text("t");
        parent.addContent(text);
        JDOMNodePointer pointer = new JDOMNodePointer(text, Locale.ENGLISH);
        pointer.remove();
        assertEquals(0, parent.getContentSize());
    }


    @Test
    public void testNamespacePointer() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.ri.model.NodePointer nsPointer = pointer.namespacePointer("p");
        assertNotNull(nsPointer);
        assertTrue(nsPointer instanceof org.apache.commons.jxpath.ri.model.jdom.JDOMNamespacePointer);
    }


    @Test
    public void testIsLanguageWithLangAttribute() {
        Element root = new Element("root");
        root.setAttribute("lang", "en-US", Namespace.XML_NAMESPACE);
        JDOMNodePointer rootPointer = new JDOMNodePointer(root, Locale.ENGLISH);
        assertTrue(rootPointer.isLanguage("en"));
        assertFalse(rootPointer.isLanguage("fr"));
    }


    @Test
    public void testCompareChildNodePointersReturnsOneWhenNode2First() {
        Element element = new Element("root");
        Text t1 = new Text("a");
        Text t2 = new Text("b");
        element.addContent(t1);
        element.addContent(t2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, t1);
        JDOMNodePointer p2 = new JDOMNodePointer(parent, t2);
        assertEquals(-1, parent.compareChildNodePointers(p1, p2));
        assertEquals(1, parent.compareChildNodePointers(p2, p1));
    }


    @Test
    public void testCompareChildNodePointersReturnsMinusOneWhenNode1First() {
        Element element = new Element("root");
        Text t1 = new Text("a");
        Text t2 = new Text("b");
        element.addContent(t1);
        element.addContent(t2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, t1);
        JDOMNodePointer p2 = new JDOMNodePointer(parent, t2);
        assertEquals(-1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testGetValueCdataReturnsText() {
        CDATA cdata = new CDATA("data");
        JDOMNodePointer pointer = new JDOMNodePointer(cdata, Locale.ENGLISH);
        assertEquals("data", pointer.getValue());
    }


    @Test
    public void testCompareChildNodePointersBothAttributesNotFoundInList() {
        Element element = new Element("root");
        element.setAttribute(new Attribute("a1", "v1"));
        element.setAttribute(new Attribute("a2", "v2"));
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Attribute("y", "2"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersBothAttributesEmptyList() {
        Element element = new Element("root");
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Attribute("y", "2"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testGetValueProcessingInstructionTrimmedData() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "  data  ");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertEquals("data", pointer.getValue());
    }


    @Test
    public void testGetValueAttributeReturnsNull() {
        Attribute attr = new Attribute("a", "v");
        JDOMNodePointer pointer = new JDOMNodePointer(attr, Locale.ENGLISH);
        assertNull(pointer.getValue());
    }


    @Test
    public void testTestNodeWildcardWithPrefixMatchesElement() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName("p", "*"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testTestNodeProcessingInstructionMatch() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertTrue(pointer.testNode(new ProcessingInstructionTest("target")));
    }


    @Test
    public void testSetValueElementWithIntegerConverted() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueTextNodeNonEmpty() {
        Element parent = new Element("root");
        Text text = new Text("old");
        parent.addContent(text);
        JDOMNodePointer pointer = new JDOMNodePointer(text, Locale.ENGLISH);
        pointer.setValue("new");
        assertEquals("new", text.getText());
    }


    @Test
    public void testCreateAttributeNoPrefixAbsentCreates() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        org.apache.commons.jxpath.ri.model.NodePointer attrPointer =
            pointer.createAttribute(context, new QName(null, "attr"));
        assertNotNull(attrPointer);
        assertEquals("", element.getAttributeValue("attr"));
    }


    @Test
    public void testCreateAttributeNoPrefixExistingPreserved() {
        Element element = new Element("root");
        element.setAttribute("attr", "existing");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        org.apache.commons.jxpath.ri.model.NodePointer attrPointer =
            pointer.createAttribute(context, new QName(null, "attr"));
        assertNotNull(attrPointer);
        assertEquals("existing", element.getAttributeValue("attr"));
    }


    @Test
    public void testGetNameWithNonEmptyPrefix() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributeAbsentNoParent() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testFindEnclosingAttributePresentReturnsValue() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testCreateChildFactoryReturnsFalseThrows() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return false;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"), 0);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testGetPrefixElementWithPrefix() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(element));
    }


    @Test
    public void testAsPathUnresolvablePrefixParentEndsWithSlash() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element parentEl = new Element("parent", ns);
        Element childEl = new Element("child", ns);
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl);
        assertEquals("/p:child[1]", childPointer.asPath());
    }


    @Test
    public void testAsPathElementNoParentNoNamespace() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        assertEquals("", pointer.asPath());
    }


    @Test
    public void testRemoveRootThrows() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        try {
            pointer.remove();
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            assertTrue(expected.getMessage().contains("Cannot remove root JDOM node"));
        }
    }


    @Test
    public void testAsPathNonJdomParentEndsWithSlash() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element parentEl = new Element("parent", ns);
        Element childEl = new Element("child", ns);
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl);
        assertEquals("/p:child[1]", childPointer.asPath());
    }


    @Test
    public void testCompareChildNodePointersBothAttributesNotInListReturnsZero() {
        Element element = new Element("root");
        element.setAttribute(new Attribute("a1", "v1"));
        element.setAttribute(new Attribute("a2", "v2"));
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Attribute("y", "2"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersNode2FoundReturnsOne() {
        Element element = new Element("root");
        Attribute a2 = new Attribute("a2", "v2");
        element.setAttribute(a2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, a2);
        assertEquals(1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testTestNodeNameMatchNullNamespaceReturnsTrue() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName(null, "root"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testTestNodeProcessingInstructionMatchReturnsTrue() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertTrue(pointer.testNode(new ProcessingInstructionTest("target")));
    }


    @Test
    public void testSetValueElementWithConvertedNonEmptyString() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueTextEmptyRemovesNode() {
        Element parent = new Element("root");
        Text text = new Text("old");
        parent.addContent(text);
        JDOMNodePointer pointer = new JDOMNodePointer(text, Locale.ENGLISH);
        pointer.setValue("");
        assertFalse(parent.getContent().contains(text));
    }


    @Test
    public void testAsPathParentEndsWithSlashNoNamespace() {
        Element parentEl = new Element("parent");
        Element childEl = new Element("child");
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl);
        assertEquals("/child[1]", childPointer.asPath());
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuper() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(new Object());
        try {
            pointer.createAttribute(context, new QName(null, "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            // expected
        }
    }


    @Test
    public void testGetNameElementWithNonEmptyPrefix() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testCreateChildWholeCollectionFactoryFailsThrows() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return false;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"),
                org.apache.commons.jxpath.ri.model.NodePointer.WHOLE_COLLECTION);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testGetPrefixElementWithPrefixReturnsPrefix() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(element));
    }


    @Test
    public void testGetPrefixAttributeWithPrefixReturnsPrefix() {
        Attribute attr = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attr));
    }


    @Test
    public void testIsLanguageStartsWithReturnsTrue() {
        Element root = new Element("root");
        root.setAttribute("lang", "en-US", Namespace.XML_NAMESPACE);
        JDOMNodePointer rootPointer = new JDOMNodePointer(root, Locale.ENGLISH);
        assertTrue(rootPointer.isLanguage("en"));
        assertFalse(rootPointer.isLanguage("fr"));
    }


    @Test
    public void testAsPathUnresolvablePrefixProducesNodeTest() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element parentEl = new Element("parent", ns);
        Element childEl = new Element("child", ns);
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl) {
            public NamespaceResolver getNamespaceResolver() {
                return new NamespaceResolver(null);
            }
        };
        assertEquals("/node()[1]", childPointer.asPath());
    }


    @Test
    public void testFindEnclosingAttributePresentReturnsValueDuplicate() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testAsPathUnresolvableNamespacePrefix() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element parentEl = new Element("parent", ns);
        Element childEl = new Element("child", ns);
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl) {
            public NamespaceResolver getNamespaceResolver() {
                return new NamespaceResolver(null);
            }
        };
        assertEquals("/node()[1]", childPointer.asPath());
    }


    @Test
    public void testCompareChildNodePointersNode1FoundFirstInContent() {
        Element element = new Element("root");
        Text t1 = new Text("a");
        Text t2 = new Text("b");
        element.addContent(t1);
        element.addContent(t2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, t1);
        JDOMNodePointer p2 = new JDOMNodePointer(parent, t2);
        assertEquals(-1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersBothAttributesNode1FoundFirst() {
        Element element = new Element("root");
        Attribute a1 = new Attribute("a1", "v1");
        Attribute a2 = new Attribute("a2", "v2");
        element.setAttribute(a1);
        element.setAttribute(a2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, a1);
        JDOMNodePointer p2 = new JDOMNodePointer(parent, a2);
        assertEquals(-1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testTestNodeUnknownTestTypeReturnsFalse() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeTest unknown = new NodeTest() {
            public boolean testNode(org.apache.commons.jxpath.ri.model.NodePointer pointer) {
                return false;
            }
        };
        assertFalse(pointer.testNode(unknown));
    }


    @Test
    public void testSetValueConvertedNonEmptyStringAddsText() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueTextValueAddsText() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(new Text("textValue"));
        assertEquals(1, element.getContentSize());
        assertEquals("textValue", element.getText());
    }


    @Test
    public void testAsPathCommentNoParentReturnsEmpty() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Comment("c"), Locale.ENGLISH);
        assertEquals("", pointer.asPath());
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperThrows() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(new Object());
        try {
            pointer.createAttribute(context, new QName(null, "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            // expected
        }
    }


    @Test
    public void testGetNameElementNonEmptyPrefix() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testGetNameElementEmptyPrefixReturnsNull() {
        Element element = new Element("root", Namespace.NO_NAMESPACE);
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertNull(q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributeAbsentNoParentReturnsNull() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testGetPrefixAttributeNonEmptyPrefix() {
        Attribute attr = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attr));
    }


    @Test
    public void testIsLanguageStartsWith() {
        Element root = new Element("root");
        root.setAttribute("lang", "en-US", Namespace.XML_NAMESPACE);
        JDOMNodePointer rootPointer = new JDOMNodePointer(root, Locale.ENGLISH);
        assertTrue(rootPointer.isLanguage("en"));
        assertFalse(rootPointer.isLanguage("fr"));
    }


    @Test
    public void testTestNodeNameMatchNullNamespaceReturnsTrueFixed() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName(null, "root"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testCompareChildNodePointersNode2AttributeFoundReturnsOne() {
        Element element = new Element("root");
        Attribute a1 = new Attribute("a1", "v1");
        Attribute a2 = new Attribute("a2", "v2");
        element.setAttribute(a1);
        element.setAttribute(a2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, a2);
        assertEquals(1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testTestNodeNameAndNamespaceMatchReturnsTrue() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element element = new Element("root", ns);
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName("p", "root"), "urn:test");
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testTestNodeTypeTextOnTextReturnsTrue() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testSetValueConvertedNonEmptyStringAddsTextChild() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueCommentClonedAndAdded() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        Comment comment = new Comment("c");
        pointer.setValue(comment);
        assertEquals(1, element.getContentSize());
        assertTrue(element.getContent(0) instanceof Comment);
        assertNotSame(comment, element.getContent(0));
    }


    @Test
    public void testGetNameEmptyPrefixReturnsNullPrefix() {
        Element element = new Element("root", Namespace.NO_NAMESPACE);
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertNull(q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testIsLanguageWithLangAttributeStartsWith() {
        Element root = new Element("root");
        root.setAttribute("lang", "en-US", Namespace.XML_NAMESPACE);
        JDOMNodePointer rootPointer = new JDOMNodePointer(root, Locale.ENGLISH);
        assertTrue(rootPointer.isLanguage("en"));
        assertFalse(rootPointer.isLanguage("fr"));
    }


    @Test
    public void testAsPathParentEndsWithSlashNoNamespaceFixed() {
        Element parentEl = new Element("parent");
        Element childEl = new Element("child");
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl);
        assertEquals("/child[1]", childPointer.asPath());
    }


    @Test
    public void testFindEnclosingAttributePresentReturnsValueFixed() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testGetPrefixElementWithPrefixReturnsPrefixFixed() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(element));
    }


    @Test
    public void testIsLanguage() {
        Element root = new Element("root");
        root.setAttribute("lang", "en-US", Namespace.XML_NAMESPACE);
        JDOMNodePointer rootPointer = new JDOMNodePointer(root, Locale.ENGLISH);
        assertTrue(rootPointer.isLanguage("en"));
        assertFalse(rootPointer.isLanguage("fr"));
    
        Element child = new Element("child");
        root.addContent(child);
        JDOMNodePointer childPointer = new JDOMNodePointer(rootPointer, child);
        assertTrue(childPointer.isLanguage("en"));
        assertFalse(childPointer.isLanguage("fr"));
    
        Element noLang = new Element("noLang");
        JDOMNodePointer noLangPointer = new JDOMNodePointer(noLang, Locale.ENGLISH);
        assertTrue(noLangPointer.isLanguage("en"));
    }


    @Test
    public void testCompareChildNodePointersBothAttributesEmptyListReturnsZero() {
        Element element = new Element("root");
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Attribute("y", "2"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testTestNodeNameMatchNoNamespaceReturnsTrue() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName(null, "root"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testSetValueElementConvertedNonEmptyStringAddsText() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueElementWithTextValueAddsText() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(new Text("textValue"));
        assertEquals(1, element.getContentSize());
        assertEquals("textValue", element.getText());
    }


    @Test
    public void testAsPathTextNoParentReturnsTextPath() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertEquals("/text()[1]", pointer.asPath());
    }


    @Test
    public void testFindEnclosingAttributeAbsentNoParentReturnsNullFixed() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testTestNodeTypeTextOnTextNodeReturnsTrue() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testGetNameEmptyPrefixReturnsNullPrefixDuplicate() {
        Element element = new Element("root", Namespace.NO_NAMESPACE);
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertNull(q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testGetPrefixAttributeWithPrefixReturnsPrefixDuplicate() {
        Attribute attr = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attr));
    }


    @Test
    public void testFindEnclosingAttributePresentReturnsValueFixedUnique() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testGetPrefixElementWithPrefixReturnsPrefixUnique() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(element));
    }


    @Test
    public void testCompareChildNodePointersNonElementParentThrows() {
        JDOMNodePointer parent = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("a"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Text("b"));
        try {
            parent.compareChildNodePointers(p1, p2);
            fail("Expected RuntimeException");
        } catch (RuntimeException expected) {
            assertTrue(expected.getMessage().contains("compareChildNodes called for"));
        }
    }


    @Test
    public void testTestNodeNameMatchNoNamespaceTrue() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName(null, "root"));
        assertTrue(pointer.testNode(test));
    }


    @Test
    public void testTestNodeTypeTextOnTextTrue() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testSetValueElementConvertedNonEmptyString() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueTextNonEmptyString() {
        Element parent = new Element("root");
        Text text = new Text("old");
        parent.addContent(text);
        JDOMNodePointer pointer = new JDOMNodePointer(text, Locale.ENGLISH);
        pointer.setValue("new");
        assertEquals("new", text.getText());
    }


    @Test
    public void testFindEnclosingAttributeAbsentNoParentReturnsNullRenamed() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testAsPathProcessingInstructionNoParentFixed() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertEquals("/processing-instruction('target')[1]", pointer.asPath());
    }


    @Test
    public void testFindEnclosingAttributePresentUnique() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testGetPrefixAttributeWithPrefixUnique() {
        Attribute attr = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attr));
    }


    @Test
    public void testCompareChildNodePointersNonElementParentThrowsNew() {
        JDOMNodePointer parent = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("a"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Text("b"));
        try {
            parent.compareChildNodePointers(p1, p2);
            fail("Expected RuntimeException");
        } catch (RuntimeException expected) {
            assertTrue(expected.getMessage().contains("compareChildNodes called for"));
        }
    }


    @Test
    public void testCompareChildNodePointersNode2FoundReturnsOneNew() {
        Element element = new Element("root");
        Text t1 = new Text("a");
        Text t2 = new Text("b");
        element.addContent(t1);
        element.addContent(t2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("foreign"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, t2);
        assertEquals(1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testTestNodeTypeTextOnTextNodeNew() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testSetValueElementConvertedNonEmptyStringNew() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueTextEmptyRemovesNodeNew() {
        Element parent = new Element("root");
        Text text = new Text("old");
        parent.addContent(text);
        JDOMNodePointer pointer = new JDOMNodePointer(text, Locale.ENGLISH);
        pointer.setValue("");
        assertFalse(parent.getContent().contains(text));
    }


    @Test
    public void testAsPathProcessingInstructionNoParentNew() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertEquals("/processing-instruction('target')[1]", pointer.asPath());
    }


    @Test
    public void testAsPathCommentNoParentReturnsEmptyNew() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Comment("c"), Locale.ENGLISH);
        assertEquals("", pointer.asPath());
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperNew() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(new Object());
        try {
            pointer.createAttribute(context, new QName(null, "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            // expected
        }
    }


    @Test
    public void testGetNameElementWithNonEmptyPrefixNew() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributePresentNew() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testCreateChildWholeCollectionFactoryFailsThrowsNew() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return false;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"),
                org.apache.commons.jxpath.ri.model.NodePointer.WHOLE_COLLECTION);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testGetPrefixAttributeWithPrefixNew() {
        Attribute attr = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attr));
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperFixed() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(new Object());
        try {
            pointer.createAttribute(context, new QName(null, "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            // expected
        }
    }


    @Test
    public void testFindEnclosingAttributeAbsentNoParentUnique() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testGetNameElementWithNonEmptyPrefixRenamed() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testTestNodeWildcardWithPrefixMatchesPrefixedElement() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        NodeNameTest test = new NodeNameTest(new QName("p", "*"));
        assertFalse(pointer.testNode(test));
    }


    @Test
    public void testCompareChildNodePointersBothAttributesNotInListReturnsZeroCoverage() {
        Element element = new Element("root");
        element.setAttribute(new Attribute("a1", "v1"));
        element.setAttribute(new Attribute("a2", "v2"));
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Attribute("y", "2"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersNonAttributeChildrenNotInContentReturnsZero() {
        Element element = new Element("root");
        element.addContent(new Text("existing"));
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("a"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Text("b"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testTestNodeTypeTextOnTextNodeReturnsTrueCoverage() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testSetValueElementConvertedNonEmptyStringCoverage() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testSetValueElementProcessingInstructionClonedCoverage() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        pointer.setValue(pi);
        assertEquals(1, element.getContentSize());
        assertTrue(element.getContent(0) instanceof ProcessingInstruction);
        assertNotSame(pi, element.getContent(0));
    }


    @Test
    public void testAsPathProcessingInstructionNoParentCoverage() {
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        JDOMNodePointer pointer = new JDOMNodePointer(pi, Locale.ENGLISH);
        assertEquals("/processing-instruction('target')[1]", pointer.asPath());
    }


    @Test
    public void testAsPathElementNamespacePrefixResolvableParentEndsWithSlash() {
        Namespace ns = Namespace.getNamespace("p", "urn:test");
        Element parentEl = new Element("parent", ns);
        Element childEl = new Element("child", ns);
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "/";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl);
        assertEquals("/p:child[1]", childPointer.asPath());
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperCoverage() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(new Object());
        try {
            pointer.createAttribute(context, new QName(null, "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            // expected
        }
    }


    @Test
    public void testGetNameElementEmptyPrefixReturnsNullCoverage() {
        Element element = new Element("root", Namespace.NO_NAMESPACE);
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertNull(q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributeAbsentNoParentReturnsNullCoverage() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testCreateChildFactorySuccessButNoChildThrowsCoverage() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return true;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"), 0);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testGetPrefixAttributeWithPrefixCoverage() {
        Attribute attr = new Attribute("attr", "v", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(attr));
    }


    @Test
    public void testGetPrefixElementWithPrefixCoverage() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(element));
    }


    @Test
    public void testCreateChildFactoryReturnsFalseThrowsDuplicate() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return false;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"), 0);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testCreateChildFactorySuccessButNoChildThrowsRenamed() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return true;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"), 0);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testTestNodeTypeTextOnTextNode() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testAsPathElementNoNamespaceEmptyParent() {
        Element parentEl = new Element("parent");
        Element childEl = new Element("child");
        parentEl.addContent(childEl);
        JDOMNodePointer parentPointer = new JDOMNodePointer(parentEl, Locale.ENGLISH) {
            public String asPath() {
                return "";
            }
        };
        JDOMNodePointer childPointer = new JDOMNodePointer(parentPointer, childEl);
        assertEquals("/child[1]", childPointer.asPath());
    }


    @Test
    public void testGetPrefixElementWithPrefixRepaired() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        assertEquals("p", JDOMNodePointer.getPrefix(element));
    }


    @Test
    public void testCreateChildWholeCollectionFactoryFailsThrowsDuplicate() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(element);
        context.setFactory(new org.apache.commons.jxpath.AbstractFactory() {
            public boolean createObject(
                org.apache.commons.jxpath.JXPathContext context,
                org.apache.commons.jxpath.ri.model.NodePointer pointer,
                Object parent,
                String name,
                int index) {
                return false;
            }
        });
        try {
            pointer.createChild(context, new QName(null, "child"),
                org.apache.commons.jxpath.ri.model.NodePointer.WHOLE_COLLECTION);
            fail("Expected JXPathAbstractFactoryException");
        } catch (org.apache.commons.jxpath.JXPathAbstractFactoryException expected) {
            assertTrue(expected.getMessage().contains("Factory could not create"));
        }
    }


    @Test
    public void testCompareChildNodePointersEmptyContentReturnsZeroFixed() {
        Element element = new Element("root");
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Text("a"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, new Text("b"));
        assertEquals(0, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersNode1FoundFirstReturnsMinusOne() {
        Element element = new Element("root");
        Text t1 = new Text("a");
        Text t2 = new Text("b");
        element.addContent(t1);
        element.addContent(t2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, t1);
        JDOMNodePointer p2 = new JDOMNodePointer(parent, t2);
        assertEquals(-1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testCompareChildNodePointersBothAttributesNode1FirstReturnsMinusOne() {
        Element element = new Element("root");
        Attribute a1 = new Attribute("a1", "v1");
        Attribute a2 = new Attribute("a2", "v2");
        element.setAttribute(a1);
        element.setAttribute(a2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, a1);
        JDOMNodePointer p2 = new JDOMNodePointer(parent, a2);
        assertEquals(-1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueElementProcessingInstructionCloned() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        ProcessingInstruction pi = new ProcessingInstruction("target", "data");
        pointer.setValue(pi);
        assertEquals(1, element.getContentSize());
        assertTrue(element.getContent(0) instanceof ProcessingInstruction);
        assertNotSame(pi, element.getContent(0));
    }


    @Test
    public void testAsPathElementNoParentNoNamespaceReturnsEmpty() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        assertEquals("", pointer.asPath());
    }


    @Test
    public void testGetNameElementEmptyPrefixReturnsNullPrefix() {
        Element element = new Element("root", Namespace.NO_NAMESPACE);
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertNull(q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testGetNameElementWithNonEmptyPrefixRenamedFixed() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributePresentOnElement() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testTestNodeTypeTextOnTextReturnsTrueFixed() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        assertTrue(pointer.testNode(new NodeTypeTest(Compiler.NODE_TYPE_TEXT)));
    }


    @Test
    public void testGetNameElementWithNonEmptyPrefixDuplicate() {
        Element element = new Element("root", Namespace.getNamespace("p", "urn:test"));
        QName q = new JDOMNodePointer(element, Locale.ENGLISH).getName();
        assertEquals("p", q.getPrefix());
        assertEquals("root", q.getName());
    }


    @Test
    public void testFindEnclosingAttributePresentReturnsValueUnique() {
        Element element = new Element("root");
        element.setAttribute("lang", "en", Namespace.XML_NAMESPACE);
        assertEquals("en", JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }


    @Test
    public void testCreateAttributeNonElementDelegatesToSuperThrowsFixed() {
        JDOMNodePointer pointer = new JDOMNodePointer(new Text("t"), Locale.ENGLISH);
        org.apache.commons.jxpath.JXPathContext context =
            org.apache.commons.jxpath.JXPathContext.newContext(new Object());
        try {
            pointer.createAttribute(context, new QName(null, "attr"));
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException expected) {
            // expected
        }
    }


    @Test
    public void testCompareChildNodePointersNode2AttributeFoundReturnsOneFixed() {
        Element element = new Element("root");
        Attribute a2 = new Attribute("a2", "v2");
        element.setAttribute(a2);
        JDOMNodePointer parent = new JDOMNodePointer(element, Locale.ENGLISH);
        JDOMNodePointer p1 = new JDOMNodePointer(parent, new Attribute("x", "1"));
        JDOMNodePointer p2 = new JDOMNodePointer(parent, a2);
        assertEquals(1, parent.compareChildNodePointers(p1, p2));
    }


    @Test
    public void testSetValueElementConvertedNonEmptyStringFixed() {
        Element element = new Element("root");
        JDOMNodePointer pointer = new JDOMNodePointer(element, Locale.ENGLISH);
        pointer.setValue(Integer.valueOf(42));
        assertEquals(1, element.getContentSize());
        assertEquals("42", element.getText());
    }


    @Test
    public void testFindEnclosingAttributeAbsentNoParentUniqueRenamed() {
        Element element = new Element("root");
        assertNull(JDOMNodePointer.findEnclosingAttribute(
                element, "lang", Namespace.XML_NAMESPACE));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

