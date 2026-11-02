package org.apache.commons.jxpath.ri.compiler;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.apache.commons.jxpath.ri.Compiler;
import org.apache.commons.jxpath.ri.Compiler;
import org.apache.commons.jxpath.ri.QName;

public class StepTest {


    @Test
    public void testGettersReturnConstructorValues() {
        NodeTest nodeTest = new NodeTypeTest(Compiler.NODE_TYPE_NODE);
        Expression[] predicates = new Expression[] { new Constant("x") };
        Step step = new Step(Compiler.AXIS_CHILD, nodeTest, predicates);
        assertEquals(Compiler.AXIS_CHILD, step.getAxis());
        assertSame(nodeTest, step.getNodeTest());
        assertSame(predicates, step.getPredicates());
    }


    @Test
    public void testIsContextDependentWithNullPredicates() {
        Step step = new Step(Compiler.AXIS_CHILD, new NodeTypeTest(Compiler.NODE_TYPE_NODE), null);
        assertFalse(step.isContextDependent());
    }


    @Test
    public void testIsContextDependentWithEmptyPredicates() {
        Step step = new Step(Compiler.AXIS_CHILD, new NodeTypeTest(Compiler.NODE_TYPE_NODE), new Expression[0]);
        assertFalse(step.isContextDependent());
    }


    @Test
    public void testIsContextDependentWithNonContextDependentPredicates() {
        Expression[] predicates = new Expression[] { new Constant("a"), new Constant("b") };
        Step step = new Step(Compiler.AXIS_CHILD, new NodeTypeTest(Compiler.NODE_TYPE_NODE), predicates);
        assertFalse(step.isContextDependent());
    }


    @Test
    public void testToStringChildAxis() {
        NodeTest nodeTest = new NodeNameTest(new QName(null, "foo"));
        Step step = new Step(Compiler.AXIS_CHILD, nodeTest, null);
        assertEquals("foo", step.toString());
    }


    @Test
    public void testToStringAttributeAxis() {
        NodeTest nodeTest = new NodeNameTest(new QName(null, "foo"));
        Step step = new Step(Compiler.AXIS_ATTRIBUTE, nodeTest, null);
        assertEquals("@foo", step.toString());
    }


    @Test
    public void testToStringSelfAxisNodeType() {
        Step step = new Step(Compiler.AXIS_SELF, new NodeTypeTest(Compiler.NODE_TYPE_NODE), null);
        assertEquals(".", step.toString());
    }


    @Test
    public void testToStringParentAxisNodeType() {
        Step step = new Step(Compiler.AXIS_PARENT, new NodeTypeTest(Compiler.NODE_TYPE_NODE), null);
        assertEquals("..", step.toString());
    }


    @Test
    public void testToStringDescendantOrSelfAxisNodeTypeNoPredicates() {
        Step step = new Step(Compiler.AXIS_DESCENDANT_OR_SELF, new NodeTypeTest(Compiler.NODE_TYPE_NODE), null);
        assertEquals("", step.toString());
    }


    @Test
    public void testToStringDescendantOrSelfAxisNodeTypeEmptyPredicates() {
        Step step = new Step(Compiler.AXIS_DESCENDANT_OR_SELF, new NodeTypeTest(Compiler.NODE_TYPE_NODE), new Expression[0]);
        assertEquals("", step.toString());
    }


    @Test
    public void testToStringSelfAxisNonNodeType() {
        NodeTest nodeTest = new NodeNameTest(new QName(null, "foo"));
        Step step = new Step(Compiler.AXIS_SELF, nodeTest, null);
        assertEquals("self::foo", step.toString());
    }


    @Test
    public void testToStringParentAxisNonNodeType() {
        NodeTest nodeTest = new NodeNameTest(new QName(null, "foo"));
        Step step = new Step(Compiler.AXIS_PARENT, nodeTest, null);
        assertEquals("parent::foo", step.toString());
    }


    @Test
    public void testToStringSelfAxisOtherNodeType() {
        Step step = new Step(Compiler.AXIS_SELF, new NodeTypeTest(Compiler.NODE_TYPE_TEXT), null);
        assertEquals("self::text()", step.toString());
    }


    @Test
    public void testToStringParentAxisOtherNodeType() {
        Step step = new Step(Compiler.AXIS_PARENT, new NodeTypeTest(Compiler.NODE_TYPE_TEXT), null);
        assertEquals("parent::text()", step.toString());
    }


    @Test
    public void testToStringDescendantOrSelfAxisNonNodeType() {
        NodeTest nodeTest = new NodeNameTest(new QName(null, "foo"));
        Step step = new Step(Compiler.AXIS_DESCENDANT_OR_SELF, nodeTest, null);
        assertEquals("descendant-or-self::foo", step.toString());
    }


    @Test
    public void testToStringGenericAxis() {
        NodeTest nodeTest = new NodeNameTest(new QName(null, "foo"));
        Step step = new Step(Compiler.AXIS_ANCESTOR, nodeTest, null);
        assertEquals("ancestor::foo", step.toString());
    }


    @Test
    public void testAxisToStringKnownAxes() {
        assertEquals("self", Step.axisToString(Compiler.AXIS_SELF));
        assertEquals("child", Step.axisToString(Compiler.AXIS_CHILD));
        assertEquals("parent", Step.axisToString(Compiler.AXIS_PARENT));
        assertEquals("ancestor", Step.axisToString(Compiler.AXIS_ANCESTOR));
        assertEquals("attribute", Step.axisToString(Compiler.AXIS_ATTRIBUTE));
        assertEquals("namespace", Step.axisToString(Compiler.AXIS_NAMESPACE));
        assertEquals("preceding", Step.axisToString(Compiler.AXIS_PRECEDING));
        assertEquals("following", Step.axisToString(Compiler.AXIS_FOLLOWING));
        assertEquals("descendant", Step.axisToString(Compiler.AXIS_DESCENDANT));
        assertEquals("ancestor-or-self", Step.axisToString(Compiler.AXIS_ANCESTOR_OR_SELF));
        assertEquals("following-sibling", Step.axisToString(Compiler.AXIS_FOLLOWING_SIBLING));
        assertEquals("preceding-sibling", Step.axisToString(Compiler.AXIS_PRECEDING_SIBLING));
        assertEquals("descendant-or-self", Step.axisToString(Compiler.AXIS_DESCENDANT_OR_SELF));
    }


    @Test
    public void testAxisToStringUnknownAxis() {
        assertEquals("UNKNOWN", Step.axisToString(-999));
    }


    @Test
    public void testIsContextDependentWithFirstPredicateContextDependent() {
        Expression[] predicates = new Expression[] { new ContextDependentExpression(), new Constant("b") };
        Step step = new Step(Compiler.AXIS_CHILD, new NodeTypeTest(Compiler.NODE_TYPE_NODE), predicates);
        assertTrue(step.isContextDependent());
    }
    
    private static class ContextDependentExpression extends Expression {
        public boolean isContextDependent() {
            return true;
        }
    
        public Object computeValue(org.apache.commons.jxpath.ri.EvalContext context) {
            return null;
        }
    
        public Object compute(org.apache.commons.jxpath.ri.EvalContext context) {
            return null;
        }
    
        public boolean computeContextDependent() {
            return true;
        }
    }


    @Test
    public void testIsContextDependentWithLaterPredicateContextDependent() {
        Expression[] predicates = new Expression[] { new Constant("a"), new ContextDependentExpression() };
        Step step = new Step(Compiler.AXIS_CHILD, new NodeTypeTest(Compiler.NODE_TYPE_NODE), predicates);
        assertTrue(step.isContextDependent());
    }


    @Test
    public void testToStringDescendantOrSelfAxisNodeTypeWithPredicates() {
        Expression[] predicates = new Expression[] { new Constant("1") };
        Step step = new Step(Compiler.AXIS_DESCENDANT_OR_SELF, new NodeTypeTest(Compiler.NODE_TYPE_NODE), predicates);
        assertEquals("descendant-or-self::node()['1']", step.toString());
    }


    @Test
    public void testToStringWithPredicates() {
        NodeTest nodeTest = new NodeNameTest(new QName(null, "foo"));
        Expression[] predicates = new Expression[] { new Constant("1"), new Constant("2") };
        Step step = new Step(Compiler.AXIS_CHILD, nodeTest, predicates);
        assertEquals("foo['1']['2']", step.toString());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

