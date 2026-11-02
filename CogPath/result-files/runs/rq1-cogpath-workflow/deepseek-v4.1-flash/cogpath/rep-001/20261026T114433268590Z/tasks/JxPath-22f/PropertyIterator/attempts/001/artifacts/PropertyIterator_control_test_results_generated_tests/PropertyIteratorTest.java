package org.apache.commons.jxpath.ri.model.beans;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.apache.commons.jxpath.JXPathContext;
import org.apache.commons.jxpath.JXPathException;
import org.apache.commons.jxpath.ri.JXPathContextReferenceImpl;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.model.beans.BeanPointer;
import java.util.Locale;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.JXPathIntrospector;
import org.apache.commons.jxpath.ri.QName;
import java.util.Locale;
import org.apache.commons.jxpath.ri.model.beans.PropertyPointer;
import org.apache.commons.jxpath.JXPathIntrospector;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.model.beans.BeanPointer;
import org.apache.commons.jxpath.ri.model.beans.PropertyPointer;
import java.util.Locale;
import org.apache.commons.jxpath.JXPathIntrospector;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.ri.model.beans.BeanPointer;
import java.util.Locale;
import java.lang.reflect.Field;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.apache.commons.jxpath.JXPathIntrospector;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.JXPathIntrospector;
import java.util.Locale;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import java.lang.reflect.Field;
import org.apache.commons.jxpath.ri.model.NodePointer;
import org.apache.commons.jxpath.ri.QName;
import org.apache.commons.jxpath.JXPathIntrospector;
import java.util.Locale;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import java.util.List;

public class PropertyIteratorTest {


    @Test
    public void testConstructorStartWithNotChildThrows() {
        JXPathContext context = JXPathContext.newContext(new Object());
        JXPathContextReferenceImpl refContext = (JXPathContextReferenceImpl) context;
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new Object(), null, Locale.getDefault());
        BeanPointer other = new BeanPointer(
            new QName("other"), new Object(), null, Locale.getDefault());
        try {
            new PropertyIterator(parent, "name", false, other);
            fail("Expected JXPathException");
        } catch (JXPathException e) {
            assertTrue(e.getMessage().contains("not a child"));
        }
    }


    @Test
    public void testSetPositionIndividualPropertyInvalid() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new Object(), null, Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "name", false, null);
        assertFalse(it.setPosition(0));
        assertFalse(it.setPosition(-1));
    }


    @Test
    public void testSetPositionAllPropertiesInvalid() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new Object(), null, Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        assertFalse(it.setPosition(0));
        assertFalse(it.setPosition(-1));
    }


    @Test
    public void testGetPropertyPointer() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new Object(), null, Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "name", false, null);
        assertNotNull(it.getPropertyPointer());
    }


    @Test
    public void testConstructorStartWithWholeCollection() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new Object(), null, Locale.getDefault());
        PropertyPointer child = parent.getPropertyPointer();
        child.setPropertyName("child");
        child.setIndex(NodePointer.WHOLE_COLLECTION);
        PropertyIterator it = new PropertyIterator(parent, "name", false, child);
        assertEquals(0, it.getPosition());
        assertFalse(it.setPosition(0));
    }


    public static class TwoPropBean {
        public String getAlpha() {
            return "a";
        }
        public String getBeta() {
            return "b";
        }
    }
    
    public static class EmptyBean {
        // intentionally no properties
    }


    @Test
    public void testSetPositionIndividualPropertyBeyondLength() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new NameBean(),
            JXPathIntrospector.getBeanInfo(NameBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "name", false, null);
        assertFalse(it.setPosition(5));
    }
    
    public static class NameBean {
        public String getName() {
            return "value";
        }
    }


    @Test
    public void testSetPositionIndividualPropertyReverseInvalid() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new NamedBean(),
            JXPathIntrospector.getBeanInfo(NamedBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "name", true, null);
        assertFalse(it.setPosition(5));
    }
    
    public static class NamedBean {
        public String getName() {
            return "value";
        }
    }


    @Test
    public void testPrepareForwardNameAtDifferentIndex() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", false, startWith);
        assertTrue(it.setPosition(1));
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testGetNodePointerMissingPropertyReturnsNull() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "doesNotExist", false, null);
        assertNull(it.getNodePointer());
    }


    @Test
    public void testGetNodePointerNoPropertiesReturnsNull() {
        EmptyBean bean = new EmptyBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(EmptyBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        assertNull(it.getNodePointer());
    }


    @Test
    public void testResetAfterValidSetPosition() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, null);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        it.reset();
        assertEquals(0, it.getPosition());
    }


    @Test
    public void testConstructorReverseStartWithIndexMinusOne() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new TwoPropBean(),
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer child = parent.getPropertyPointer();
        child.setPropertyName("alpha");
        child.setIndex(-1);
        PropertyIterator it = new PropertyIterator(parent, "alpha", true, child);
        assertEquals(0, it.getPosition());
        assertTrue(it.setPosition(1));
    }


    @Test
    public void testReset() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new NamedBean(),
            JXPathIntrospector.getBeanInfo(NamedBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "name", false, null);
        assertTrue(it.setPosition(1));
        it.reset();
        assertEquals(0, it.getPosition());
    }


    @Test
    public void testGetNodePointerNameNullEmpty() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new TwoPropBean(),
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        // Ensure the parent pointer has a resolved value pointer so the
        // property pointer can compute the property count without NPE.
        assertNotNull(parent.getValuePointer());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        assertNotNull(it.getNodePointer());
        assertFalse(it.setPosition(3));
    }


    @Test
    public void testGetNodePointerNameMissing() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new TwoPropBean(),
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "missing", false, null);
        assertNull(it.getNodePointer());
    }


    @Test
    public void testPrepareReverseNameAtStartIndex() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(-1);
        PropertyIterator it = new PropertyIterator(parent, "beta", true, startWith);
        assertTrue(it.setPosition(1));
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testPrepareReverseNameAtDifferentIndex() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", true, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testGetNodePointerThrowingValuePointer() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new ThrowingBean(),
            JXPathIntrospector.getBeanInfo(ThrowingBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "name", false, null);
        it.setPosition(1);
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
    }
    
    public static class ThrowingBean {
        public String getName() {
            throw new RuntimeException("boom");
        }
    }


    @Test
    public void testGetNodePointerPositionZeroEmptyPrepared() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "missing", false, null);
        assertFalse(it.setPosition(1));
        java.lang.reflect.Field f = PropertyIterator.class.getDeclaredField("position");
        f.setAccessible(true);
        f.setInt(it, 0);
        assertNull(it.getNodePointer());
    }


    @Test
    public void testPrepareForIndividualPropertyReverse() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new TestBean(),
            JXPathIntrospector.getBeanInfo(TestBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "name", true, null);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        assertNotNull(it.getNodePointer());
    }
    
    public static class TestBean {
        public String getName() {
            return "value";
        }
    }


    @Test
    public void testPrepareForwardStartIndexWholeCollection() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(NodePointer.WHOLE_COLLECTION);
        PropertyIterator it = new PropertyIterator(parent, "beta", false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testGetNodePointerPositionZeroPreparedEmpty() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "missing", false, null);
        assertFalse(it.setPosition(1));
        java.lang.reflect.Field f = PropertyIterator.class.getDeclaredField("position");
        f.setAccessible(true);
        f.setInt(it, 0);
        assertNull(it.getNodePointer());
    }


    @Test
    public void testGetNodePointerPositionZeroPreparedNonEmpty() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, null);
        assertTrue(it.setPosition(1));
        java.lang.reflect.Field f = PropertyIterator.class.getDeclaredField("position");
        f.setAccessible(true);
        f.setInt(it, 0);
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesReverse() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new EmptyBean(),
            JXPathIntrospector.getBeanInfo(EmptyBean.class),
            Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, true, null);
        assertFalse(it.setPosition(1));
    }


    @Test
    public void testPrepareReverseStartIndexWholeCollection() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", true, startWith);
        java.lang.reflect.Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        java.lang.reflect.Field inc = PropertyIterator.class.getDeclaredField("includeStart");
        inc.setAccessible(true);
        inc.setBoolean(it, true);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testPrepareReverseNameFoundAtDifferentIndexResetsStart() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", true, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testPrepareReverseStartIndexWholeCollectionFixed() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(NodePointer.WHOLE_COLLECTION);
        PropertyIterator it = new PropertyIterator(parent, "beta", true, startWith);
        java.lang.reflect.Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        java.lang.reflect.Field inc = PropertyIterator.class.getDeclaredField("includeStart");
        inc.setAccessible(true);
        inc.setBoolean(it, true);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testPrepareForwardUnspecifiedStartIndexNotWholeCollection() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, null);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testPrepareForwardNameNotFoundLeavesEmpty() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "doesNotExist", false, startWith);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
        it.reset();
        assertEquals(0, it.getPosition());
        assertNull(it.getNodePointer());
    }


    @Test
    public void testPrepareReverseUnspecifiedStartIndexFindsNameAtDifferentIndex() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "alpha", true, null);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testPrepareForwardNameFoundAtStartPropertyIndex() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, startWith);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
    }


    @Test
    public void testPrepareReverseStartIndexWholeCollectionResetsToMinusOne() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", true, startWith);
        java.lang.reflect.Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        java.lang.reflect.Field inc = PropertyIterator.class.getDeclaredField("includeStart");
        inc.setAccessible(true);
        inc.setBoolean(it, true);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testPrepareReverseNameFoundAtDifferentIndexResetsStartIndex() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", true, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testPrepareForwardSpecifiedStartIndexFindsNameLater() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testPrepareReverseNameFoundAtDifferentIndexSetsIncludeStart() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", true, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testPrepareReverseNameNotFoundLeavesEmpty() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "doesNotExist", true, startWith);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
        it.reset();
        assertEquals(0, it.getPosition());
        assertNull(it.getNodePointer());
    }


    @Test
    public void testPrepareForwardSpecifiedStartIndexFirstIterationNoMatch() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testPrepareForwardStartIndexWholeCollectionResetsToZero() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, startWith);
        Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
    }


    @Test
    public void testPrepareForwardSpecifiedStartIndexNotWholeCollection() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, startWith);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
    }


    @Test
    public void testForwardWholeCollectionStartIndexResetsAndPositionOutOfRange() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, startWith);
        Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
        assertFalse(it.setPosition(0));
    }


    @Test
    public void testForwardNameFoundAtDifferentIndexResetsStartIndexAndIncludeStart() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testReverseWholeCollectionStartIndexResetsToMinusOne() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", true, startWith);
        Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
    }


    @Test
    public void testPrepareForwardSpecifiedStartIndexWholeCollectionResetsToZero() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(NodePointer.WHOLE_COLLECTION);
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, startWith);
        Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
    }


    @Test
    public void testGetNodePointerCatchBlockAllProperties() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new ThrowingBean(),
            JXPathIntrospector.getBeanInfo(ThrowingBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
    }


    @Test
    public void testSetPositionAllPropertiesForwardSecondProperty() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        assertTrue(it.setPosition(1));
        assertTrue(it.setPosition(2));
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesReverseMultiple() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, true, null);
        assertTrue(it.setPosition(1));
        assertTrue(it.setPosition(2));
        assertFalse(it.setPosition(3));
    }


    @Test
    public void testSetPositionAllPropertiesReverseWithStartWith() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, true, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
    }


    @Test
    public void testSetPositionIndividualForwardIncludeStartFalse() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("beta", np.getName().getName());
    }


    @Test
    public void testPrepareForwardStartIndexWholeCollectionResetToZero() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "alpha", false, null);
        Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testPrepareReverseStartIndexWholeCollectionResetToMinusOne() throws Exception {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, "alpha", true, null);
        Field f = PropertyIterator.class.getDeclaredField("startIndex");
        f.setAccessible(true);
        f.setInt(it, NodePointer.WHOLE_COLLECTION);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("alpha", np.getName().getName());
    }


    @Test
    public void testSetPositionIndividualReverseIncludeStartFalse() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, "beta", true, startWith);
        assertFalse(it.setPosition(1));
        assertEquals(1, it.getPosition());
    }


    @Test
    public void testGetLengthCatchBlockThrowingCollection() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new ThrowingListBean(),
            JXPathIntrospector.getBeanInfo(ThrowingListBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        assertFalse(it.setPosition(1));
    }
    
    public static class ThrowingListBean {
        public java.util.List getItems() {
            return new java.util.AbstractList() {
                public Object get(int index) {
                    throw new RuntimeException("boom");
                }
                public int size() {
                    throw new RuntimeException("boom-size");
                }
            };
        }
    }


    @Test
    public void testGetLengthTryPathSingleProperty() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new ThrowingBean(),
            JXPathIntrospector.getBeanInfo(ThrowingBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        assertNotNull(it.getNodePointer());
    }


    @Test
    public void testGetLengthCatchBlock() {
        BeanPointer parent = new BeanPointer(
            new QName("parent"), new ThrowingBean(),
            JXPathIntrospector.getBeanInfo(ThrowingBean.class), Locale.getDefault());
        PropertyIterator it = new PropertyIterator(parent, null, false, null);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        assertNotNull(it.getNodePointer());
    }


    @Test
    public void testSetPositionAllPropertiesForwardStartWithFirstPosition() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("*", np.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesForwardStartWithSecondPosition() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        assertTrue(it.setPosition(2));
        assertEquals(2, it.getPosition());
        NodePointer np2 = it.getNodePointer();
        assertNotNull(np2);
        assertEquals("*", np2.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesForwardIncludeStartFalseFixed() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("*", np.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesForwardIncludeStartFalseFreshIterator() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, false, startWith);
        // Fresh iterator: no prior getNodePointer() mutation of pointer state.
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("*", np.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesForwardIncludeStartFalseLastProperty() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("beta");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("*", np.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesForwardFirstPositionWildcard() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("*", np.getName().getName());
    }


    @Test
    public void testSetPositionAllPropertiesForwardIncludeStartFalse() {
        TwoPropBean bean = new TwoPropBean();
        BeanPointer parent = new BeanPointer(
            new QName("parent"), bean,
            JXPathIntrospector.getBeanInfo(TwoPropBean.class), Locale.getDefault());
        PropertyPointer startWith = parent.getPropertyPointer();
        startWith.setPropertyName("alpha");
        startWith.setIndex(0);
        PropertyIterator it = new PropertyIterator(parent, null, false, startWith);
        assertTrue(it.setPosition(1));
        assertEquals(1, it.getPosition());
        NodePointer np = it.getNodePointer();
        assertNotNull(np);
        assertEquals("*", np.getName().getName());
        assertTrue(it.setPosition(2));
        assertEquals(2, it.getPosition());
        NodePointer np2 = it.getNodePointer();
        assertNotNull(np2);
        assertEquals("*", np2.getName().getName());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

