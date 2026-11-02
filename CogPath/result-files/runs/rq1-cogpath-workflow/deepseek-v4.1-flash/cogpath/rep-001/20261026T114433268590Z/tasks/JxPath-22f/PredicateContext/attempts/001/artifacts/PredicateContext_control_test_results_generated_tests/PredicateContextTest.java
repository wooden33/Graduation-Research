package org.apache.commons.jxpath.ri.axes;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.compiler.Constant;
import org.apache.commons.jxpath.ri.compiler.Expression;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.compiler.Constant;
import org.apache.commons.jxpath.ri.compiler.Expression;
import org.apache.commons.jxpath.ri.compiler.NameAttributeTest;
import org.apache.commons.jxpath.ri.model.NodePointer;
import java.util.Iterator;
import java.util.Collections;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.model.beans.PropertyOwnerPointer;
import org.apache.commons.jxpath.ri.model.beans.PropertyPointer;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.compiler.Expression;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.compiler.Expression;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.EvalContext;
import org.apache.commons.jxpath.ri.compiler.Constant;
import org.apache.commons.jxpath.ri.compiler.Expression;
import org.apache.commons.jxpath.ri.compiler.NameAttributeTest;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.model.beans.PropertyOwnerPointer;
import org.apache.commons.jxpath.ri.model.beans.PropertyPointer;

public class PredicateContextTest {


    @Test
    public void testNextNodeWithNumberExpressionSetsDone() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Constant(1);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertFalse(ctx.nextNode());
    }


    @Test
    public void testSetPositionStandardBeyondAvailable() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Constant("false");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertFalse(ctx.setPosition(5));
    }


    @Test
    public void testSetPositionStandardResetsWhenMovingBackwards() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
    
            @Override
            public void reset() {
                super.reset();
                consumed = false;
            }
        };
        Expression expr = new Constant("true");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.setPosition(1));
        assertTrue(ctx.setPosition(1));
    }


    @Test
    public void testResetClearsDoneFlag() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
    
            @Override
            public void reset() {
                super.reset();
                consumed = false;
            }
        };
        Expression expr = new Constant(1);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertFalse(ctx.nextNode());
        ctx.reset();
        assertTrue(ctx.nextNode());
    }


    @Test
    public void testSetPositionWithNameAttributeTestAndNullParentPointer() {
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression nameTest = new Constant("name");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertFalse(ctx.setPosition(1));
    }


    @Test
    public void testNextNodeWithBooleanTrueExpression() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Constant("true");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
    }


    @Test
    public void testNextNodeWithEmptyIteratorExpression() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return java.util.Collections.emptyList().iterator();
            }
    
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
    
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertFalse(ctx.nextNode());
    }


    @Test
    public void testNextNodeWithNonEmptyIteratorExpression() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return java.util.Collections.singletonList(Boolean.TRUE).iterator();
            }
    
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
    
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
    }


    @Test
    public void testGetCurrentNodePointerReturnsNullWhenPositionFails() {
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Constant("false");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertNull(ctx.getCurrentNodePointer());
    }


    @Test
    public void testNextSetDelegatesToParent() {
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
    
            @Override
            public boolean nextSet() {
                return false;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Constant("true");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertFalse(ctx.nextSet());
    }


    @Test
    public void testNextNodeTruthyNonSpecialValueIncrementsPosition() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return Boolean.TRUE;
            }
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
    }


    @Test
    public void testGetCurrentNodePointerDelegatesToParent() {
        final NodePointer sentinel = new NodePointer(null, null) {
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(
                    org.apache.commons.jxpath.ri.QName name,
                    int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(
                    org.apache.commons.jxpath.ri.QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public String asPath() {
                return "/sentinel";
            }
            public int compareChildNodePointers(NodePointer pointer1, NodePointer pointer2) {
                return 0;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return sentinel;
            }
        };
        Expression expr = new Constant("true");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
        assertSame(sentinel, ctx.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeWithTruthyNodePointerPredicate() {
        final NodePointer nodePointer = new NodePointer(null, null) {
            public Object getValue() {
                return Boolean.TRUE;
            }
            public Object getBaseValue() {
                return Boolean.TRUE;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return Boolean.TRUE;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public String asPath() {
                return "/node";
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public QName getName() {
                return null;
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return nodePointer;
            }
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
    }


    @Test
    public void testNextNodeDynamicPropertyNameNotFound() {
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a", "b"};
            }
            public String getPropertyName() {
                return null;
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 2;
            }
            public int getLength() {
                return 2;
            }
            public void setIndex(int index) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(
                    org.apache.commons.jxpath.ri.QName name,
                    int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(
                    org.apache.commons.jxpath.ri.QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("zzz");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertFalse(ctx.nextNode());
    }


    @Test
    public void testSetPositionDynamicPropertyPointerValidPosition() {
        final int[] lastIndex = new int[] {-1};
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 3;
            }
            public void setIndex(int index) {
                lastIndex[0] = index;
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public org.apache.commons.jxpath.ri.QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(
                    org.apache.commons.jxpath.ri.QName name,
                    int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(
                    org.apache.commons.jxpath.ri.QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // Populate dynamicPropertyPointer via nextNode()
        assertTrue(ctx.nextNode());
        // Now setPosition(2) hits the dynamic branch with a valid position
        assertTrue(ctx.setPosition(2));
        assertEquals(1, lastIndex[0]);
    }


    @Test
    public void testGetCurrentNodePointerReturnsDynamicPropertyValuePointer() {
        final NodePointer valuePointer = new NodePointer(null, null) {
            public Object getValue() {
                return "v";
            }
            public Object getBaseValue() {
                return "v";
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return "v";
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public String asPath() {
                return "/v";
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public QName getName() {
                return null;
            }
        };
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 1;
            }
            public void setIndex(int index) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return valuePointer;
            }
            public NodePointer getValuePointer() {
                return valuePointer;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // Populate dynamicPropertyPointer via nextNode()
        assertTrue(ctx.nextNode());
        // getCurrentNodePointer should return the dynamic property's value pointer
        assertSame(valuePointer, ctx.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeWithTruthyNodePointerNode() {
        final NodePointer nodePointer = new NodePointer(null, null) {
            public Object getValue() {
                return Boolean.TRUE;
            }
            public Object getBaseValue() {
                return Boolean.TRUE;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return Boolean.TRUE;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public String asPath() {
                return "/node";
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public QName getName() {
                return null;
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return nodePointer;
            }
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
    }


    @Test
    public void testNextNodeWithNonEmptyIteratorTruthyBoolean() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return java.util.Collections.singletonList(Boolean.TRUE).iterator();
            }
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
    }


    @Test
    public void testSetPositionDynamicPropertyPointerOutOfRange() {
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 1;
            }
            public void setIndex(int index) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertFalse(ctx.setPosition(2));
    }


    @Test
    public void testGetCurrentNodePointerReturnsNullWhenPositionZeroAndSetPositionFails() {
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression nameTest = new Constant("name");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertEquals(0, ctx.getPosition());
        assertNull(ctx.getCurrentNodePointer());
    }


    @Test
    public void testNextNodeTruthyNonSpecialValuePath() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return Boolean.TRUE;
            }
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
    }


    @Test
    public void testNextNodeFalsyValueThenParentExhausted() {
        EvalContext parent = new EvalContext(null) {
            private int calls = 0;
            @Override
            public boolean nextNode() {
                calls++;
                return calls == 1;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Expression() {
            @Override
            public Object computeValue(EvalContext context) {
                return Boolean.FALSE;
            }
            @Override
            public Object compute(EvalContext context) {
                return computeValue(context);
            }
            @Override
            public boolean computeContextDependent() {
                return false;
            }
        };
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertFalse(ctx.nextNode());
        assertEquals(0, ctx.getPosition());
    }


    @Test
    public void testSetPositionDynamicPointerInRangePath() {
        final int[] lastIndex = new int[] {-1};
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 3;
            }
            public void setIndex(int index) {
                lastIndex[0] = index;
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertTrue(ctx.setPosition(2));
        assertEquals(1, lastIndex[0]);
    }


    @Test
    public void testSetPositionDynamicPointerOutOfRangePath() {
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 1;
            }
            public void setIndex(int index) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertFalse(ctx.setPosition(2));
    }


    @Test
    public void testGetCurrentNodePointerDelegatesWhenPositionNonZeroAndNoDynamicPointer() {
        final NodePointer sentinel = new NodePointer(null, null) {
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public String asPath() {
                return "/sentinel";
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public QName getName() {
                return null;
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return sentinel;
            }
        };
        Expression expr = new Constant("true");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
        assertSame(sentinel, ctx.getCurrentNodePointer());
    }


    @Test
    public void testSetPositionDynamicPointerPositionGreaterThanLength() {
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 1;
            }
            public void setIndex(int index) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // Populate dynamicPropertyPointer via nextNode()
        assertTrue(ctx.nextNode());
        // position 2 > getLength() (1) -> returns false
        assertFalse(ctx.setPosition(2));
    }


    @Test
    public void testGetCurrentNodePointerNullWhenPositionZeroAndSetPositionFails() {
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression nameTest = new Constant("name");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertEquals(0, ctx.getPosition());
        assertNull(ctx.getCurrentNodePointer());
    }


    @Test
    public void testGetCurrentNodePointerReturnsDynamicValuePointerWhenPositionZero() {
        final NodePointer valuePointer = new NodePointer(null, null) {
            public Object getValue() {
                return "v";
            }
            public Object getBaseValue() {
                return "v";
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return "v";
            }
            public boolean isCollection() {
                return false;
            }
            public int getLength() {
                return 1;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public String asPath() {
                return "/v";
            }
            public int compareChildNodePointers(NodePointer p1, NodePointer p2) {
                return 0;
            }
            public QName getName() {
                return null;
            }
        };
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 1;
            }
            public void setIndex(int index) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return valuePointer;
            }
            public NodePointer getValuePointer() {
                return valuePointer;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // position is 0, so getCurrentNodePointer triggers setPosition(1) which
        // succeeds via the dynamic property pointer branch. That branch sets the
        // dynamic property pointer's index but does not advance the context
        // position, so the position remains 0 while the dynamic value pointer is
        // returned.
        assertEquals(0, ctx.getPosition());
        assertSame(valuePointer, ctx.getCurrentNodePointer());
        assertEquals(0, ctx.getPosition());
    }


    @Test
    public void testSetPositionNameTestSetupSucceedsPositionOutOfRange() {
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 1;
            }
            public void setIndex(int index) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            @Override
            public boolean nextNode() {
                return false;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // dynamicPropertyPointer is null, setupDynamicPropertyPointer() succeeds,
        // and position 2 > getLength() (1) -> returns false.
        assertFalse(ctx.setPosition(2));
    }


    @Test
    public void testNextNodeWithBooleanFalseExpression() {
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
    
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
    
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
    
            @Override
            public NodePointer getCurrentNodePointer() {
                return null;
            }
        };
        Expression expr = new Constant("false");
        PredicateContext ctx = new PredicateContext(parent, expr);
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
    }


    @Test
    public void testSetPositionDynamicPropertyPointerValidPositionFixed() {
        final int[] lastIndex = new int[] {-1};
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 3;
            }
            public void setIndex(int index) {
                lastIndex[0] = index;
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // Populate dynamicPropertyPointer via nextNode()
        assertTrue(ctx.nextNode());
        // Now setPosition(2) hits the dynamic branch with a valid position
        assertTrue(ctx.setPosition(2));
        assertEquals(1, lastIndex[0]);
    }


    @Test
    public void testSetPositionDynamicBranchAfterNextNodePopulatesPointer() {
        final int[] lastIndex = new int[] {-1};
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 3;
            }
            public void setIndex(int index) {
                lastIndex[0] = index;
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // Populate dynamicPropertyPointer via nextNode() (dynamic branch of nextNode)
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
        // setPosition(2): nameTestExpression != null, dynamicPropertyPointer != null,
        // 1 <= 2 <= getLength() (3) -> setIndex(1) and return true
        assertTrue(ctx.setPosition(2));
        assertEquals(1, lastIndex[0]);
    }


    @Test
    public void testSetPositionDynamicBranchInRangeSetsIndex() {
        final int[] lastIndex = new int[] {-1};
        final PropertyPointer propPtr = new PropertyPointer(null) {
            public String[] getPropertyNames() {
                return new String[] {"a"};
            }
            public String getPropertyName() {
                return "a";
            }
            public void setPropertyName(String name) {
                // no-op
            }
            public int getPropertyCount() {
                return 1;
            }
            public int getLength() {
                return 3;
            }
            public void setIndex(int index) {
                lastIndex[0] = index;
            }
            public Object getImmediateNode() {
                return null;
            }
            public NodePointer getImmediateValuePointer() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return true;
            }
            public boolean isActual() {
                return true;
            }
            public boolean isActualProperty() {
                return true;
            }
            public NodePointer clone() {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public String asPath() {
                return "/";
            }
        };
        final PropertyOwnerPointer owner = new PropertyOwnerPointer(null) {
            public PropertyPointer getPropertyPointer() {
                return propPtr;
            }
            public NodePointer getValuePointer() {
                return this;
            }
            public String getPropertyName() {
                return null;
            }
            public QName getName() {
                return null;
            }
            public boolean isCollection() {
                return false;
            }
            public boolean isLeaf() {
                return false;
            }
            public boolean isActual() {
                return true;
            }
            public NodePointer createChild(QName name, int index, int currentIndex) {
                return null;
            }
            public NodePointer createChild(QName name, int index) {
                return null;
            }
            public NodePointer createPath(EvalContext context) {
                return this;
            }
            public NodePointer createPath(EvalContext context, int index) {
                return this;
            }
            public Object getValue() {
                return null;
            }
            public Object getBaseValue() {
                return null;
            }
            public void setValue(Object value) {
                // no-op
            }
            public Object getImmediateNode() {
                return null;
            }
            public int getLength() {
                return 1;
            }
            public String asPath() {
                return "/";
            }
        };
        EvalContext parent = new EvalContext(null) {
            private boolean consumed = false;
            @Override
            public boolean nextNode() {
                if (consumed) {
                    return false;
                }
                consumed = true;
                return true;
            }
            @Override
            public boolean setPosition(int position) {
                this.position = position;
                return true;
            }
            @Override
            public NodePointer getCurrentNodePointer() {
                return owner;
            }
        };
        Expression nameTest = new Constant("a");
        Expression expr = new NameAttributeTest(new Constant("x"), nameTest);
        PredicateContext ctx = new PredicateContext(parent, expr);
        // Populate dynamicPropertyPointer via nextNode() (dynamic branch, name found)
        assertTrue(ctx.nextNode());
        assertEquals(1, ctx.getPosition());
        // setPosition(2): nameTestExpression != null, dynamicPropertyPointer != null,
        // 1 <= 2 <= getLength() (3) -> setIndex(1) and return true
        assertTrue(ctx.setPosition(2));
        assertEquals(1, lastIndex[0]);
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

