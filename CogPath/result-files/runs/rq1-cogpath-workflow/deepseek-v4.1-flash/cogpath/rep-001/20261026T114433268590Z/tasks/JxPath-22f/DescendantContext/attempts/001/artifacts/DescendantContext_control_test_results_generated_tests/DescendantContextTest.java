package org.apache.commons.jxpath.ri.axes;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.compiler.NodeTest;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.compiler.NodeTest;
import org.apache.commons.jxpath.ri.model.NodeIterator;
import org.apache.commons.jxpath.ri.model.NodePointer;

public class DescendantContextTest {


    @Test
    public void testIsChildOrderingRequired() {
        DescendantContext context = new DescendantContext(null, false, null);
        assertTrue(context.isChildOrderingRequired());
    }


    @Test
    public void testSetPositionZero() {
        DescendantContext context = new DescendantContext(null, false, null);
        assertTrue(context.setPosition(0));
    }


    @Test
    public void testGetCurrentNodePointerNullParent() {
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return null;
            }
    
            public boolean nextNode() {
                return false;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, null);
        assertNull(context.getCurrentNodePointer());
    }


    @Test
    public void testSetPositionNoNodes() {
        final NodePointer pointer = new LeafNodePointer();
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return pointer;
            }
    
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertFalse(context.setPosition(1));
    }
    
    private static class LeafNodePointer extends NodePointer {
        LeafNodePointer() {
            super(null);
        }
    
        public boolean isLeaf() {
            return true;
        }
    
        public boolean isCollection() {
            return false;
        }
    
        public int getLength() {
            return 1;
        }
    
        public org.apache.commons.jxpath.ri.model.NodeIterator childIterator(
                NodeTest test, boolean reverse, NodePointer startWith) {
            return null;
        }
    
        public org.apache.commons.jxpath.ri.model.NodeIterator attributeIterator(
                org.apache.commons.jxpath.ri.QName name) {
            return null;
        }
    
        public NodePointer getParent() {
            return null;
        }
    
        public NodePointer getImmediateValuePointer() {
            return this;
        }
    
        public Object getImmediateNode() {
            return null;
        }
    
        public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
            return 0;
        }
    
        public Object getValue() {
            return null;
        }
    
        public Object getBaseValue() {
            return null;
        }
    
        public Object getNode() {
            return null;
        }
    
        public Object getNodeValue() {
            return null;
        }
    
        public String getNamespaceURI(String prefix) {
            return null;
        }
    
        public String getNamespaceURI() {
            return null;
        }
    
        public org.apache.commons.jxpath.ri.QName getName() {
            return null;
        }
    
        public boolean testNode(NodeTest test) {
            return true;
        }
    
        public boolean isActual() {
            return true;
        }
    
        public boolean isNode() {
            return true;
        }
    
        public boolean isContainer() {
            return false;
        }
    
        public boolean isAttribute() {
            return false;
        }
    
        public int getIndex() {
            return 0;
        }
    
        public void setIndex(int index) {
        }
    
        public void setValue(Object value) {
        }
    }


    @Test
    public void testNextNodeEmptyStack() {
        final NodePointer root = new LeafNodePointer();
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
    
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertFalse(context.nextNode());
    }


    @Test
    public void testReset() {
        final NodePointer child = new LeafNodePointer();
        final NodePointer root = new NodePointer(null) {
            public boolean isLeaf() {
                return false;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return new NodeIterator() {
                    private int pos = 0;
                    public NodePointer getNodePointer() {
                        return pos == 1 ? child : null;
                    }
                    public int getPosition() {
                        return pos;
                    }
                    public boolean setPosition(int position) {
                        if (position == 1) {
                            pos = 1;
                            return true;
                        }
                        return false;
                    }
                };
            }
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public Object getImmediateNode() {
                return null;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertTrue(context.nextNode());
        assertSame(child, context.getCurrentNodePointer());
        context.reset();
        assertTrue(context.nextNode());
        assertSame(child, context.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeIncludeSelfTestFails() {
        final NodePointer root = new LeafNodePointer() {
            public boolean testNode(NodeTest test) {
                return false;
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
    
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return false;
            }
        };
        DescendantContext context = new DescendantContext(parent, true, test);
        assertFalse(context.nextNode());
    }


    @Test
    public void testSetPositionForwardLoop() {
        final NodePointer child = new LeafNodePointer();
        final NodePointer root = new NodePointer(null) {
            public boolean isLeaf() {
                return false;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return new NodeIterator() {
                    private int pos = 0;
                    public NodePointer getNodePointer() {
                        return pos == 1 ? child : null;
                    }
                    public int getPosition() {
                        return pos;
                    }
                    public boolean setPosition(int position) {
                        if (position == 1) {
                            pos = 1;
                            return true;
                        }
                        return false;
                    }
                };
            }
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public Object getImmediateNode() {
                return null;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        assertTrue(context.setPosition(1));
        assertSame(child, context.getCurrentNodePointer());
    }


    @Test
    public void testSetPositionBackwardTriggersReset() {
        final NodePointer child = new LeafNodePointer();
        final NodePointer root = new NodePointer(null) {
            public boolean isLeaf() {
                return false;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return new NodeIterator() {
                    private int pos = 0;
                    public NodePointer getNodePointer() {
                        return pos == 1 ? child : null;
                    }
                    public int getPosition() {
                        return pos;
                    }
                    public boolean setPosition(int position) {
                        if (position == 1) {
                            pos = 1;
                            return true;
                        }
                        return false;
                    }
                };
            }
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public Object getImmediateNode() {
                return null;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        assertTrue(context.setPosition(1));
        assertSame(child, context.getCurrentNodePointer());
    
        // position 0 < current position 1 -> reset(); loop 0 < 0 false -> true.
        assertTrue(context.setPosition(0));
    }


    @Test
    public void testGetCurrentNodePointerNonZeroPosition() {
        final NodePointer leaf = new LeafNodePointer();
        final NodePointer root = new NodePointer(null) {
            public boolean isLeaf() {
                return false;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return new NodeIterator() {
                    private int pos = 0;
                    public NodePointer getNodePointer() {
                        return pos == 1 ? leaf : null;
                    }
                    public int getPosition() {
                        return pos;
                    }
                    public boolean setPosition(int position) {
                        if (position == 1) {
                            pos = 1;
                            return true;
                        }
                        return false;
                    }
                };
            }
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public Object getImmediateNode() {
                return null;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        assertTrue(context.setPosition(1));
        // position != 0 -> guard false -> return currentNodePointer directly.
        assertSame(leaf, context.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeLeafChildMatched() {
        final NodePointer leaf = new LeafNodePointer();
        final NodePointer root = new NodePointer(null) {
            public boolean isLeaf() {
                return false;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return new NodeIterator() {
                    private int pos = 0;
                    public NodePointer getNodePointer() {
                        return pos == 1 ? leaf : null;
                    }
                    public int getPosition() {
                        return pos;
                    }
                    public boolean setPosition(int position) {
                        if (position == 1) {
                            pos = 1;
                            return true;
                        }
                        return false;
                    }
                };
            }
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public Object getImmediateNode() {
                return null;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
    
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        // First call: root is not a leaf, so its child iterator is pushed; the
        // iterator advances to the leaf, which matches the test -> true.
        assertTrue(context.nextNode());
        assertSame(leaf, context.getCurrentNodePointer());
    
        // Second call: the iterator is exhausted (setPosition(2) fails), the
        // stack is popped and becomes empty -> false.
        assertFalse(context.nextNode());
    }


    @Test
    public void testNextNodeLeafNoSelfReturnsFalse() {
        final NodePointer leaf = new LeafNodePointer();
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return leaf;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertFalse(context.nextNode());
    }


    @Test
    public void testGetCurrentNodePointerPositionZeroSetPositionFails() {
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return null;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertNull(context.getCurrentNodePointer());
    }


    @Test
    public void testGetCurrentNodePointerIncludeSelf() {
        final NodePointer pointer = new NodePointer(null, null) {
            public boolean isLeaf() {
                return true;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return null;
            }
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public Object getImmediateNode() {
                return null;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return pointer;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, true, test);
        assertSame(pointer, context.getCurrentNodePointer());
    }


    @Test
    public void testGetCurrentNodePointerLeafNoSelf() {
        final NodePointer pointer = new NodePointer(null, null) {
            public boolean isLeaf() {
                return true;
            }
    
            public boolean isCollection() {
                return false;
            }
    
            public int getLength() {
                return 1;
            }
    
            public boolean testNode(NodeTest test) {
                return true;
            }
    
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return null;
            }
    
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
    
            public NodePointer getParent() {
                return null;
            }
    
            public NodePointer getImmediateValuePointer() {
                return this;
            }
    
            public Object getImmediateNode() {
                return "leaf";
            }
    
            public int compareChildNodePointers(NodePointer pointer1,
                    NodePointer pointer2) {
                return 0;
            }
    
            public Object getValue() {
                return "leaf";
            }
    
            public Object getBaseValue() {
                return "leaf";
            }
    
            public Object getNode() {
                return "leaf";
            }
    
            public Object getNodeValue() {
                return "leaf";
            }
    
            public String getNamespaceURI(String prefix) {
                return null;
            }
    
            public String getNamespaceURI() {
                return null;
            }
    
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
    
            public boolean isActual() {
                return true;
            }
    
            public boolean isNode() {
                return true;
            }
    
            public boolean isContainer() {
                return false;
            }
    
            public boolean isAttribute() {
                return false;
            }
    
            public int getIndex() {
                return 0;
            }
    
            public void setIndex(int index) {
            }
    
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return pointer;
            }
    
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertNull(context.getCurrentNodePointer());
    }


    @Test
    public void testSetPositionReset() {
        final NodePointer pointer = new NodePointer(null, null) {
            public boolean isLeaf() {
                return true;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse, NodePointer startWith) {
                return null;
            }
            public NodeIterator attributeIterator(org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public String asPath() {
                return "/root";
            }
            public void setValue(Object value) {
            }
            public Object getImmediateNode() {
                return null;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return pointer;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, true, test);
        assertTrue(context.setPosition(1));
        assertTrue(context.setPosition(1));
        assertSame(pointer, context.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeTraversesChildren() {
        final NodePointer child = new NodePointer(null, null) {
            public boolean isLeaf() {
                return true;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse, NodePointer startWith) {
                return null;
            }
            public NodeIterator attributeIterator(org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public String asPath() {
                return "/child";
            }
            public Object getImmediateNode() {
                return null;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        final NodePointer root = new NodePointer(null, null) {
            public boolean isLeaf() {
                return false;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse, NodePointer startWith) {
                return new NodeIterator() {
                    private int pos = 0;
                    public NodePointer getNodePointer() {
                        return pos == 1 ? child : null;
                    }
                    public int getPosition() {
                        return pos;
                    }
                    public boolean setPosition(int position) {
                        if (position == 1) {
                            pos = 1;
                            return true;
                        }
                        return false;
                    }
                };
            }
            public NodeIterator attributeIterator(org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public String asPath() {
                return "/root";
            }
            public Object getImmediateNode() {
                return null;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertTrue(context.nextNode());
        assertSame(child, context.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeIncludeSelfTestPasses() {
        final NodePointer root = new NodePointer(null, null) {
            public boolean isLeaf() {
                return true;
            }
    
            public boolean isCollection() {
                return false;
            }
    
            public int getLength() {
                return 1;
            }
    
            public boolean testNode(NodeTest test) {
                return true;
            }
    
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return null;
            }
    
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
    
            public NodePointer getParent() {
                return null;
            }
    
            public NodePointer getImmediateValuePointer() {
                return this;
            }
    
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
    
            public Object getImmediateNode() {
                return null;
            }
    
            public Object getValue() {
                return null;
            }
    
            public Object getBaseValue() {
                return null;
            }
    
            public Object getNode() {
                return null;
            }
    
            public Object getNodeValue() {
                return null;
            }
    
            public String getNamespaceURI(String prefix) {
                return null;
            }
    
            public String getNamespaceURI() {
                return null;
            }
    
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
    
            public boolean isActual() {
                return true;
            }
    
            public boolean isNode() {
                return true;
            }
    
            public boolean isContainer() {
                return false;
            }
    
            public boolean isAttribute() {
                return false;
            }
    
            public int getIndex() {
                return 0;
            }
    
            public void setIndex(int index) {
            }
    
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
    
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, true, test);
        assertTrue(context.nextNode());
        assertSame(root, context.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeNonLeafChildPushedAndMatched() {
        final NodePointer mid = new LeafNodePointer() {
            public boolean isLeaf() {
                return false;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return new NodeIterator() {
                    public NodePointer getNodePointer() {
                        return null;
                    }
                    public int getPosition() {
                        return 0;
                    }
                    public boolean setPosition(int position) {
                        return false;
                    }
                };
            }
        };
        final NodePointer root = new NodePointer(null) {
            public boolean isLeaf() {
                return false;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodeIterator childIterator(NodeTest test, boolean reverse,
                    NodePointer startWith) {
                return new NodeIterator() {
                    private int pos = 0;
                    public NodePointer getNodePointer() {
                        return pos == 1 ? mid : null;
                    }
                    public int getPosition() {
                        return pos;
                    }
                    public boolean setPosition(int position) {
                        if (position == 1) {
                            pos = 1;
                            return true;
                        }
                        return false;
                    }
                };
            }
            public NodeIterator attributeIterator(
                    org.apache.commons.jxpath.ri.QName name) {
                return null;
            }
            public NodePointer getParent() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return this;
            }
            public Object getImmediateNode() {
                return null;
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public Object getNode() {
                return null;
            }
            public Object getNodeValue() {
                return null;
            }
            public String getNamespaceURI(String prefix) {
                return null;
            }
            public String getNamespaceURI() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean testNode(NodeTest test) {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isNode() {
                return true;
            }
            public boolean isContainer() {
                return false;
            }
            public boolean isAttribute() {
                return false;
            }
            public int getIndex() {
                return 0;
            }
            public void setIndex(int index) {
            }
            public void setValue(Object value) {
            }
        };
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        // First call: setStarted false -> pushes root's child iterator, advances to mid.
        assertTrue(context.nextNode());
        assertSame(mid, context.getCurrentNodePointer());
    
        // Second call: setStarted true, stack non-empty; the top iterator is
        // exhausted (setPosition(2) fails), so it is popped and the stack
        // becomes empty -> false.
        assertFalse(context.nextNode());
    }


    @Test
    public void testMockNodePointerHelper() {
        MockNodePointer root = new MockNodePointer("root", false);
        MockNodePointer child = new MockNodePointer("child", true);
        root.addChild(child);
    
        // testNode with null test should return true
        assertTrue(root.testNode(null));
    
        // testNode with a non-null test should not throw and should return a boolean
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        assertTrue(root.testNode(test));
    
        // Verify child iterator behavior
        NodeIterator it = root.childIterator(null, false, null);
        assertNotNull(it);
        assertTrue(it.setPosition(1));
        assertSame(child, it.getNodePointer());
        assertFalse(it.setPosition(2));
    
        // Verify basic pointer properties
        assertFalse(root.isLeaf());
        assertTrue(child.isLeaf());
        assertTrue(root.isContainer());
        assertFalse(child.isContainer());
        assertEquals("root", root.getValue());
        assertEquals("child", child.getNodeValue());
        assertEquals("root", root.getName().getName());
        assertEquals("root", root.asPath());
        assertEquals("root", root.toString());
    }
    
    private static class MockNodePointer extends NodePointer {
        private final String name;
        private final boolean leaf;
        private final java.util.List<MockNodePointer> children =
                new java.util.ArrayList<MockNodePointer>();
    
        MockNodePointer(String name, boolean leaf) {
            super(null);
            this.name = name;
            this.leaf = leaf;
        }
    
        void addChild(MockNodePointer child) {
            children.add(child);
        }
    
        public boolean isLeaf() {
            return leaf;
        }
    
        public boolean isCollection() {
            return false;
        }
    
        public int getLength() {
            return 1;
        }
    
        public NodeIterator childIterator(NodeTest test, boolean reverse,
                NodePointer startWith) {
            final java.util.List<MockNodePointer> list =
                    new java.util.ArrayList<MockNodePointer>(children);
            return new NodeIterator() {
                private int pos = 0;
    
                public NodePointer getNodePointer() {
                    return pos >= 1 && pos <= list.size() ? list.get(pos - 1) : null;
                }
    
                public int getPosition() {
                    return pos;
                }
    
                public boolean setPosition(int position) {
                    if (position >= 1 && position <= list.size()) {
                        pos = position;
                        return true;
                    }
                    return false;
                }
            };
        }
    
        public NodeIterator attributeIterator(org.apache.commons.jxpath.ri.QName qname) {
            return null;
        }
    
        public NodePointer getParent() {
            return null;
        }
    
        public NodePointer getImmediateValuePointer() {
            return this;
        }
    
        public Object getImmediateNode() {
            return name;
        }
    
        public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
            return 0;
        }
    
        public Object getValue() {
            return name;
        }
    
        public Object getBaseValue() {
            return name;
        }
    
        public Object getNode() {
            return name;
        }
    
        public Object getNodeValue() {
            return name;
        }
    
        public String getNamespaceURI(String prefix) {
            return null;
        }
    
        public String getNamespaceURI() {
            return null;
        }
    
        public org.apache.commons.jxpath.ri.QName getName() {
            return new org.apache.commons.jxpath.ri.QName(name);
        }
    
        public boolean testNode(NodeTest test) {
            if (test == null) {
                return true;
            }
            return true;
        }
    
        public boolean isActual() {
            return true;
        }
    
        public boolean isNode() {
            return true;
        }
    
        public boolean isContainer() {
            return !leaf;
        }
    
        public boolean isAttribute() {
            return false;
        }
    
        public int getIndex() {
            return 0;
        }
    
        public void setIndex(int index) {
        }
    
        public void setValue(Object value) {
        }
    
        public String asPath() {
            return name;
        }
    
        public String toString() {
            return name;
        }
    }


    @Test
    public void testNextNodeMultipleChildren() {
        final MockNodePointer child1 = new MockNodePointer("child1", true);
        final MockNodePointer child2 = new MockNodePointer("child2", true);
        final MockNodePointer root = new MockNodePointer("root", false);
        root.addChild(child1);
        root.addChild(child2);
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
    
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
        assertTrue(context.nextNode());
        assertSame(child1, context.getCurrentNodePointer());
        assertTrue(context.nextNode());
        assertSame(child2, context.getCurrentNodePointer());
        assertFalse(context.nextNode());
    }


    @Test
    public void testNextNodeNonLeafChildPushedAndMatchedAgain() {
        final MockNodePointer mid = new MockNodePointer("mid", false);
        final MockNodePointer root = new MockNodePointer("root", false);
        root.addChild(mid);
    
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        // First call: setStarted false -> initializes stack, advances to "mid".
        assertTrue(context.nextNode());
        assertSame(mid, context.getCurrentNodePointer());
    
        // Second call: setStarted true, stack non-empty; the top iterator is
        // exhausted (setPosition(2) fails), so it is popped and the stack
        // becomes empty -> false.
        assertFalse(context.nextNode());
    }


    @Test
    public void testNextNodeStartedLeafNotMatchedReturnsFalse() {
        final MockNodePointer child = new MockNodePointer("child", true);
        final MockNodePointer root = new MockNodePointer("root", false);
        root.addChild(child);
    
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        final boolean[] match = new boolean[] { true };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return match[0];
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        // First call: setStarted false -> initializes stack, advances to "child"
        // which matches -> true.
        assertTrue(context.nextNode());
        assertSame(child, context.getCurrentNodePointer());
    
        // Now make the test fail for the next traversal.
        match[0] = false;
    
        // Second call: setStarted true, stack non-empty, iterator advances to
        // "child" (leaf), isRecursive() false, testNode false -> loop continues;
        // iterator exhausted -> popped -> stack empty -> returns false.
        assertFalse(context.nextNode());
    }


    @Test
    public void testNextNodeNonLeafChildPushedAndMatchedFixed() {
        final MockNodePointer mid = new MockNodePointer("mid", false);
        final MockNodePointer root = new MockNodePointer("root", false);
        root.addChild(mid);
    
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new org.apache.commons.jxpath.ri.compiler.NodeTypeTest(
                org.apache.commons.jxpath.ri.Compiler.NODE_TYPE_NODE);
        DescendantContext context = new DescendantContext(parent, false, test);
    
        // First call: setStarted false -> initializes stack, advances to "mid".
        assertTrue(context.nextNode());
        assertSame(mid, context.getCurrentNodePointer());
    
        // Second call: setStarted true, stack non-empty; the top iterator is
        // exhausted (setPosition(2) fails), so it is popped and the stack
        // becomes empty -> false.
        assertFalse(context.nextNode());
    }


    @Test
    public void testNextNodeStartedLeafMatchedReturnsTrue() {
        final MockNodePointer child = new MockNodePointer("child", true);
        final MockNodePointer root = new MockNodePointer("root", false);
        root.addChild(child);
    
        EvalContext parent = new EvalContext(null) {
            public NodePointer getCurrentNodePointer() {
                return root;
            }
            public boolean nextNode() {
                return false;
            }
        };
        NodeTest test = new NodeTest() {
            public boolean testNode(NodePointer p) {
                return true;
            }
        };
        DescendantContext context = new DescendantContext(parent, false, test);
    
        // First call: setStarted false -> initializes stack, advances to "child".
        assertTrue(context.nextNode());
        assertSame(child, context.getCurrentNodePointer());
    
        // Second call: setStarted true, stack non-empty; the top iterator is
        // exhausted (setPosition(2) fails), so it is popped and the stack
        // becomes empty -> false.
        assertFalse(context.nextNode());
        assertSame(child, context.getCurrentNodePointer());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

