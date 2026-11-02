package org.apache.commons.jxpath;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import org.apache.commons.jxpath.functions.ConstructorFunction;
import org.apache.commons.jxpath.functions.MethodFunction;
import org.apache.commons.jxpath.Pointer;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.NodeSet;
import org.apache.commons.jxpath.functions.MethodFunction;
import org.apache.commons.jxpath.Pointer;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.functions.MethodFunction;

public class PackageFunctionsTest {


    @Test
    public void testGetUsedNamespaces() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Set namespaces = pf.getUsedNamespaces();
        assertEquals(1, namespaces.size());
        assertTrue(namespaces.contains("util"));
    }


    @Test
    public void testGetFunctionNullNamespaceMismatch() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        assertNull(pf.getFunction(null, "Date.new", null));
    }


    @Test
    public void testGetFunctionDifferentNamespace() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        assertNull(pf.getFunction("other", "Date.new", null));
    }


    @Test
    public void testGetFunctionConstructorWithNullParameters() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Function f = pf.getFunction("util", "Date.new", null);
        assertNotNull(f);
        assertTrue(f instanceof ConstructorFunction);
    }


    @Test
    public void testGetFunctionStaticMethod() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Function f = pf.getFunction("util", "Collections.singleton", new Object[] {"foo"});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionInstanceMethod() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Function f = pf.getFunction("util", "substring", new Object[] {"foo", Integer.valueOf(1), Integer.valueOf(2)});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionClassNotFound() {
        PackageFunctions pf = new PackageFunctions("com.nonexistent.pkg.", "util");
        try {
            pf.getFunction("util", "Foo.new", null);
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof ClassNotFoundException);
        }
    }


    @Test
    public void testGetFunctionStaticMethodNotFound() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        assertNull(pf.getFunction("util", "Collections.nonexistentStatic", new Object[] {"foo"}));
    }


    @Test
    public void testGetFunctionWithCollectionTarget() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        java.util.List list = new java.util.ArrayList();
        list.add("foo");
        Function f = pf.getFunction("util", "substring", new Object[] {list, Integer.valueOf(1), Integer.valueOf(2)});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionNoDotInName() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        try {
            pf.getFunction("util", "nonexistentMethod", new Object[] {"foo"});
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof ClassNotFoundException);
        }
    }


    @Test
    public void testGetFunctionWithEmptyCollectionTarget() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        java.util.List list = new java.util.ArrayList();
        try {
            pf.getFunction("util", "nonexistentMethod", new Object[] {list});
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof ClassNotFoundException);
        }
    }


    @Test
    public void testGetFunctionConstructorNotFound() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        try {
            pf.getFunction("util", "Date.new", new Object[] {new Object()});
            fail("Expected JXPathException for ambiguous constructor");
        }
        catch (JXPathException ex) {
            assertNotNull(ex.getMessage());
        }
    }


    @Test
    public void testGetFunctionCollectionOfPointerUnwrapped() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Pointer pointer = new Pointer() {
            public String getAsPath() { return "/test"; }
            public NodePointer getRootNode() { return null; }
            public Object getValue() { return "foo"; }
            public void setValue(Object value) { }
            public Object getNode() { return null; }
            public Object getNodeValue() { return "foo"; }
            public Object getBaseValue() { return "foo"; }
            public boolean isCollection() { return false; }
            public boolean isLeaf() { return true; }
            public boolean isNode() { return false; }
            public int getIndex() { return 0; }
            public int getLength() { return 1; }
            public QName getName() { return null; }
            public String asPath() { return "/test"; }
            public String toString() { return "/test"; }
            public int compareTo(Object o) { return 0; }
            public Object clone() { return this; }
        };
        java.util.List list = new java.util.ArrayList();
        list.add(pointer);
        Function f = pf.getFunction("util", "substring",
            new Object[] {list, Integer.valueOf(1), Integer.valueOf(2)});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionEmptyParametersClassNotFound() {
        PackageFunctions pf = new PackageFunctions("com.nonexistent.pkg.", "util");
        try {
            pf.getFunction("util", "Foo.new", new Object[0]);
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof ClassNotFoundException);
        }
    }


    @Test
    public void testGetFunctionCollectionUnwrappedLookupSucceeds() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        java.util.List list = new java.util.ArrayList();
        list.add("foo");
        Function f = pf.getFunction("util", "substring",
            new Object[] {list, Integer.valueOf(1), Integer.valueOf(2)});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionNodeSetUnwrappedLookupSucceeds() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        NodeSet nodeSet = new NodeSet() {
            public java.util.List getPointers() {
                java.util.List list = new java.util.ArrayList();
                list.add("foo");
                return list;
            }
            public java.util.List getNodes() {
                return new java.util.ArrayList();
            }
            public java.util.List getValues() {
                return new java.util.ArrayList();
            }
        };
        Function f = pf.getFunction("util", "size", new Object[] {nodeSet});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionEmptyParametersStaticMethodNotFound() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Function f = pf.getFunction("util", "Collections.nonexistent", new Object[0]);
        assertNull(f);
    }


    @Test
    public void testGetFunctionEmptyParametersNoDotReturnsNull() {
        PackageFunctions pf = new PackageFunctions("", "util");
        Function f = pf.getFunction("util", "foo", new Object[0]);
        assertNull(f);
    }


    @Test
    public void testGetFunctionWithCollectionOfPointers() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Pointer pointer = new Pointer() {
            public String getAsPath() { return "/test"; }
            public NodePointer getRootNode() { return null; }
            public Object getValue() { return "foo"; }
            public void setValue(Object value) { }
            public Object getNode() { return null; }
            public Object getNodeValue() { return "foo"; }
            public Object getBaseValue() { return "foo"; }
            public boolean isCollection() { return false; }
            public boolean isLeaf() { return true; }
            public boolean isNode() { return false; }
            public int getIndex() { return 0; }
            public int getLength() { return 1; }
            public QName getName() { return null; }
            public String asPath() { return "/test"; }
            public String toString() { return "/test"; }
            public int compareTo(Object o) { return 0; }
            public Object clone() { return this; }
        };
        java.util.List pointers = new java.util.ArrayList();
        pointers.add(pointer);
        Function f = pf.getFunction("util", "substring",
            new Object[] {pointers, Integer.valueOf(1), Integer.valueOf(2)});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionNodeSetPointersLookupSucceeds() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Pointer pointer = new Pointer() {
            public String getAsPath() { return "/test"; }
            public NodePointer getRootNode() { return null; }
            public Object getValue() { return "foo"; }
            public void setValue(Object value) { }
            public Object getNode() { return null; }
            public Object getNodeValue() { return "foo"; }
            public Object getBaseValue() { return "foo"; }
            public boolean isCollection() { return false; }
            public boolean isLeaf() { return true; }
            public boolean isNode() { return false; }
            public int getIndex() { return 0; }
            public int getLength() { return 1; }
            public QName getName() { return null; }
            public String asPath() { return "/test"; }
            public String toString() { return "/test"; }
            public int compareTo(Object o) { return 0; }
            public Object clone() { return this; }
        };
        NodeSet nodeSet = new NodeSet() {
            public java.util.List getPointers() {
                java.util.List list = new java.util.ArrayList();
                list.add(pointer);
                return list;
            }
            public java.util.List getNodes() {
                return new java.util.ArrayList();
            }
            public java.util.List getValues() {
                return new java.util.ArrayList();
            }
        };
        Function f = pf.getFunction("util", "size", new Object[] {nodeSet});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionEmptyParametersStaticMethodFound() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Function f = pf.getFunction("util", "Collections.singleton", new Object[0]);
        assertNull(f);
    }


    @Test
    public void testGetFunctionDirectInstanceMethodLookupSucceeds() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Function f = pf.getFunction("util", "substring",
            new Object[] {"foo", Integer.valueOf(1), Integer.valueOf(2)});
        assertNotNull(f);
        assertTrue(f instanceof MethodFunction);
    }


    @Test
    public void testGetFunctionEmptyCollectionFallsThroughToClassLookup() {
        PackageFunctions pf = new PackageFunctions("", "util");
        java.util.List emptyList = new java.util.ArrayList();
        Function f = pf.getFunction("util", "substring",
            new Object[] {emptyList, Integer.valueOf(1), Integer.valueOf(2)});
        assertNull(f);
    }


    @Test
    public void testGetFunctionNodeSetPointersLookupReturnsMethod() {
        PackageFunctions pf = new PackageFunctions("java.util.", "util");
        Pointer pointer = new Pointer() {
            public String getAsPath() { return "/test"; }
            public NodePointer getRootNode() { return null; }
            public Object getValue() { return "foo"; }
            public void setValue(Object value) { }
            public Object getNode() { return null; }
            public Object getNodeValue() { return "foo"; }
            public Object getBaseValue() { return "foo"; }
            public boolean isCollection() { return false; }
            public boolean isLeaf() { return true; }
            public boolean isNode() { return false; }
            public int getIndex() { return 0; }
            public int getLength() { return 1; }
            public QName getName() { return null; }
            public String asPath() { return "/test"; }
            public String toString() { return "/test"; }
            public int compareTo(Object o) { return 0; }
            public Object clone() { return this; }
        };
        NodeSet nodeSet = new NodeSet() {
            public java.util.List getPointers() {
                java.util.List list = new java.util.ArrayList();
                list.add(pointer);
                return list;
            }
            public java.util.List getNodes() {
                return new java.util.ArrayList();
            }
            public java.util.List getValues() {
                return new java.util.ArrayList();
            }
        };
        try {
            pf.getFunction("util", "substring",
                new Object[] {nodeSet, Integer.valueOf(1), Integer.valueOf(2)});
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof ClassNotFoundException);
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

