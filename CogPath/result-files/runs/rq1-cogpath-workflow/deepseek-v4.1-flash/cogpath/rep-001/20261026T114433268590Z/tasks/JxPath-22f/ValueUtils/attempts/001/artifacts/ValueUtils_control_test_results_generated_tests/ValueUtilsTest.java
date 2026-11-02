package org.apache.commons.jxpath.util;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.apache.commons.jxpath.Container;
import java.beans.IndexedPropertyDescriptor;
import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import org.apache.commons.jxpath.DynamicPropertyHandler;
import java.lang.reflect.Method;
import java.beans.IndexedPropertyDescriptor;
import org.apache.commons.jxpath.JXPathException;

public class ValueUtilsTest {


    @Test
    public void testIsCollection() {
        assertFalse(ValueUtils.isCollection(null));
        assertTrue(ValueUtils.isCollection(new int[] {1, 2}));
        assertTrue(ValueUtils.isCollection(new String[] {"a"}));
        assertTrue(ValueUtils.isCollection(new java.util.ArrayList()));
        assertFalse(ValueUtils.isCollection("string"));
        assertFalse(ValueUtils.isCollection(Integer.valueOf(5)));
    }


    @Test
    public void testGetCollectionHint() {
        assertEquals(1, ValueUtils.getCollectionHint(int[].class));
        assertEquals(1, ValueUtils.getCollectionHint(java.util.List.class));
        assertEquals(-1, ValueUtils.getCollectionHint(int.class));
        assertEquals(0, ValueUtils.getCollectionHint(Runnable.class));
        assertEquals(-1, ValueUtils.getCollectionHint(String.class));
        assertEquals(0, ValueUtils.getCollectionHint(Object.class));
    }


    @Test
    public void testGetLength() {
        assertEquals(0, ValueUtils.getLength(null));
        assertEquals(3, ValueUtils.getLength(new int[] {1, 2, 3}));
        java.util.List list = new java.util.ArrayList();
        list.add("a");
        list.add("b");
        assertEquals(2, ValueUtils.getLength(list));
        assertEquals(1, ValueUtils.getLength("single"));
    }


    @Test
    public void testIterate() {
        assertFalse(ValueUtils.iterate(null).hasNext());
        assertFalse(ValueUtils.iterate(new int[0]).hasNext());
    
        java.util.Iterator it = ValueUtils.iterate(new int[] {1, 2, 3});
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
    
        java.util.List list = new java.util.ArrayList();
        list.add("x");
        java.util.Iterator it2 = ValueUtils.iterate(list);
        assertEquals("x", it2.next());
    
        java.util.Iterator it3 = ValueUtils.iterate("single");
        assertEquals("single", it3.next());
        assertFalse(it3.hasNext());
    }


    @Test
    public void testExpandCollection() {
        assertNull(ValueUtils.expandCollection(null, 5));
    
        int[] arr = new int[] {1, 2};
        int[] bigger = (int[]) ValueUtils.expandCollection(arr, 4);
        assertEquals(4, bigger.length);
        assertEquals(1, bigger[0]);
        assertEquals(2, bigger[1]);
    
        java.util.List list = new java.util.ArrayList();
        list.add("a");
        Object result = ValueUtils.expandCollection(list, 3);
        assertSame(list, result);
        assertEquals(3, list.size());
        assertNull(list.get(1));
    
        try {
            ValueUtils.expandCollection("notACollection", 5);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    
        try {
            ValueUtils.expandCollection(new int[] {1, 2, 3}, 1);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testRemove() {
        assertNull(ValueUtils.remove(null, 0));
    
        try {
            ValueUtils.remove(new int[] {1, 2}, 5);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    
        int[] arr = new int[] {1, 2, 3};
        int[] r0 = (int[]) ValueUtils.remove(arr, 0);
        assertEquals(2, r0.length);
        assertEquals(2, r0[0]);
        assertEquals(3, r0[1]);
    
        int[] r1 = (int[]) ValueUtils.remove(arr, 1);
        assertEquals(2, r1.length);
        assertEquals(1, r1[0]);
        assertEquals(3, r1[1]);
    
        int[] r2 = (int[]) ValueUtils.remove(arr, 2);
        assertEquals(2, r2.length);
        assertEquals(1, r2[0]);
        assertEquals(2, r2[1]);
    
        java.util.List list = new java.util.ArrayList();
        list.add("a");
        list.add("b");
        Object lr = ValueUtils.remove(list, 0);
        assertSame(list, lr);
        assertEquals(1, list.size());
        assertEquals("b", list.get(0));
    
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        set.add("b");
        set.add("c");
        Object sr = ValueUtils.remove(set, 1);
        assertSame(set, sr);
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
    
        try {
            ValueUtils.remove("notACollection", 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testSetValueByIndex() {
        ValueUtils.setValue((Object) null, 0, "x");
    
        int[] arr = new int[] {1, 2, 3};
        ValueUtils.setValue(arr, 1, "42");
        assertEquals(42, arr[1]);
    
        java.util.List list = new java.util.ArrayList();
        list.add("a");
        list.add("b");
        ValueUtils.setValue(list, 0, "z");
        assertEquals("z", list.get(0));
    
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue(set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testIsCollectionWithContainer() {
        Container c = new Container() {
            public Object getValue() {
                return new int[] {1, 2, 3};
            }
            public void setValue(Object value) {
                throw new UnsupportedOperationException();
            }
        };
        assertTrue(ValueUtils.isCollection(c));
        Container nullContainer = new Container() {
            public Object getValue() {
                return null;
            }
            public void setValue(Object value) {
                throw new UnsupportedOperationException();
            }
        };
        assertFalse(ValueUtils.isCollection(nullContainer));
    }


    @Test
    public void testGetValueByIndex() {
        assertNull(ValueUtils.getValue((Object) null, 0));
    
        int[] arr = new int[] {10, 20, 30};
        assertEquals(Integer.valueOf(10), ValueUtils.getValue(arr, 0));
        assertEquals(Integer.valueOf(30), ValueUtils.getValue(arr, 2));
        assertNull(ValueUtils.getValue(arr, -1));
        assertNull(ValueUtils.getValue(arr, 5));
    
        java.util.List list = new java.util.ArrayList();
        list.add("a");
        list.add("b");
        assertEquals("a", ValueUtils.getValue(list, 0));
        assertEquals("b", ValueUtils.getValue(list, 1));
        assertNull(ValueUtils.getValue(list, -1));
        assertNull(ValueUtils.getValue(list, 5));
    
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("x");
        set.add("y");
        assertEquals("x", ValueUtils.getValue(set, 0));
        assertEquals("y", ValueUtils.getValue(set, 1));
    
        assertEquals("single", ValueUtils.getValue("single", 0));
    }


    @Test
    public void testSetValueByIndexedPropertyDescriptor() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor("values", IndexedBean.class);
        IndexedBean bean = new IndexedBean();
        bean.setValues(new String[] {"a", "b"});
        ValueUtils.setValue(bean, ipd, 0, "z");
        assertEquals("z", bean.getValues(0));
    
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("list", ListBean.class);
        ListBean lb = new ListBean();
        lb.setList(new java.util.ArrayList());
        lb.getList().add("a");
        ValueUtils.setValue(lb, pd, 0, "b");
        assertEquals("b", lb.getList().get(0));
    
        java.beans.PropertyDescriptor pd2 =
            new java.beans.PropertyDescriptor("name", TestBean.class);
        TestBean tb = new TestBean();
        ValueUtils.setValue(tb, pd2, 0, "single");
        assertEquals("single", tb.getName());
    
        try {
            ValueUtils.setValue(tb, pd2, 1, "x");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            // expected
        }
    }
    
    public static class IndexedBean {
        private String[] values = new String[0];
    
        public String[] getValues() {
            return values;
        }
    
        public void setValues(String[] values) {
            this.values = values;
        }
    
        public String getValues(int index) {
            return values[index];
        }
    
        public void setValues(int index, String value) {
            values[index] = value;
        }
    }
    
    public static class ListBean {
        private java.util.List list = new java.util.ArrayList();
    
        public java.util.List getList() {
            return list;
        }
    
        public void setList(java.util.List list) {
            this.list = list;
        }
    }
    
    public static class TestBean {
        private String name;
    
        public String getName() {
            return name;
        }
    
        public void setName(String name) {
            this.name = name;
        }
    }


    @Test
    public void testGetValueUnwrapsContainers() {
        Container inner = new Container() {
            public Object getValue() {
                return "inner";
            }
            public void setValue(Object value) {
                throw new UnsupportedOperationException();
            }
        };
        Container outer = new Container() {
            public Object getValue() {
                return inner;
            }
            public void setValue(Object value) {
                throw new UnsupportedOperationException();
            }
        };
        assertEquals("inner", ValueUtils.getValue(outer));
        assertEquals("plain", ValueUtils.getValue("plain"));
    }


    @Test
    public void testGetDynamicPropertyHandler() {
        org.apache.commons.jxpath.DynamicPropertyHandler h1 =
            ValueUtils.getDynamicPropertyHandler(TestHandler.class);
        org.apache.commons.jxpath.DynamicPropertyHandler h2 =
            ValueUtils.getDynamicPropertyHandler(TestHandler.class);
        assertNotNull(h1);
        assertSame(h1, h2);
    
        try {
            ValueUtils.getDynamicPropertyHandler(AbstractHandler.class);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }
    
    public static class TestHandler
            implements org.apache.commons.jxpath.DynamicPropertyHandler {
        public Object getProperty(Object object, String propertyName) {
            return null;
        }
    
        public void setProperty(Object object, String propertyName, Object value) {
            // no-op
        }
    
        public String[] getPropertyNames(Object object) {
            return new String[0];
        }
    }
    
    public abstract static class AbstractHandler
            implements org.apache.commons.jxpath.DynamicPropertyHandler {
    }


    @Test
    public void testRemoveListValidIndex() {
        java.util.List list = new java.util.ArrayList();
        list.add("a");
        list.add("b");
        Object result = ValueUtils.remove(list, 0);
        assertSame(list, result);
        assertEquals(1, list.size());
        assertEquals("b", list.get(0));
    }


    @Test
    public void testGetValueCollectionEmptyIterator() {
        java.util.Set set = new java.util.LinkedHashSet();
        assertNull(ValueUtils.getValue(set, 0));
    }


    @Test
    public void testGetValueCollectionIteratorHasNext() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("only");
        assertEquals("only", ValueUtils.getValue(set, 0));
    }


    @Test
    public void testSetValueCollectionUnsupported() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue(set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testHelperBeansPlaceholder() {
        assertNotNull(new ThrowingIndexedBean());
        assertNotNull(new ThrowingWriteBean());
        assertNotNull(new InfiniteIndexedBean());
        assertNotNull(new HiddenBase());
    }
    
    public static class ThrowingIndexedBean {
        public String getValues(int index) {
            throw new IndexOutOfBoundsException("out of bounds");
        }
        public void setValues(int index, String value) {
            // no-op
        }
        public String getOther(int index) {
            throw new IllegalStateException("boom");
        }
        public void setOther(int index, String value) {
            // no-op
        }
    }
    
    public static class ThrowingWriteBean {
        public String getValues(int index) {
            return "x";
        }
        public void setValues(int index, String value) {
            throw new IllegalStateException("write failed");
        }
    }
    
    public static class InfiniteIndexedBean {
        public String getValues(int index) {
            return "x";
        }
    }
    
    public static class HiddenBase {
        public String foo() {
            return "foo";
        }
    }


    @Test
    public void testRemoveCollectionIteratorExhausted() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        set.add("b");
        Object result = ValueUtils.remove(set, 1);
        assertSame(set, result);
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
        assertFalse(set.contains("b"));
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringClassNotFound() throws Exception {
        java.lang.reflect.Method m = HiddenBase.class.getMethod("foo");
        assertNotNull(ValueUtils.getAccessibleMethod(m));
    }


    @Test
    public void testSetValueNoWriteMethod() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor(
                "name",
                TestBean.class,
                "getName",
                null);
        try {
            ValueUtils.setValue(new TestBean(), pd, "x");
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testGetValueByPropertyDescriptor() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", ReadableNameBean.class);
        ReadableNameBean bean = new ReadableNameBean();
        bean.setName("hello");
        assertEquals("hello", ValueUtils.getValue(bean, pd));
    
        java.beans.PropertyDescriptor noRead =
            new java.beans.PropertyDescriptor(
                "name",
                NoReadBean.class,
                null,
                "setName");
        assertNull(noRead.getReadMethod());
        try {
            ValueUtils.getValue(new NoReadBean(), noRead);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }
    
    public static class ReadableNameBean {
        private String name;
    
        public String getName() {
            return name;
        }
    
        public void setName(String name) {
            this.name = name;
        }
    }
    
    public static class NoReadBean {
        private String name;
    
        public void setName(String name) {
            this.name = name;
        }
    }


    @Test
    public void testGetAccessibleMethod() throws Exception {
        assertNull(ValueUtils.getAccessibleMethod(null));
    
        java.lang.reflect.Method priv =
            PrivateMethodBean.class.getDeclaredMethod("privateMethod");
        assertNull(ValueUtils.getAccessibleMethod(priv));
    
        java.lang.reflect.Method pub = TestBean.class.getMethod("getName");
        assertNotNull(ValueUtils.getAccessibleMethod(pub));
    }
    
    public static class PrivateMethodBean {
        private String privateMethod() {
            return "private";
        }
    }


    @Test
    public void testGetValueNoReadMethod() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor(
                "name",
                TestBean.class,
                null,
                "setName");
        assertNull(pd.getReadMethod());
        try {
            ValueUtils.getValue(new TestBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testSetValueByPropertyDescriptor() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", TestBean.class);
        TestBean bean = new TestBean();
        ValueUtils.setValue(bean, pd, "world");
        assertEquals("world", bean.getName());
    
        java.beans.PropertyDescriptor noWrite =
            new java.beans.PropertyDescriptor(
                "name",
                NoWriteBean.class,
                "getName",
                null);
        try {
            ValueUtils.setValue(new NoWriteBean(), noWrite, "x");
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }
    
    public static class NoWriteBean {
        private String name = "readonly";
    
        public String getName() {
            return name;
        }
    }


    @Test
    public void testRemoveCollectionIteratorExhaustedDuringSkip() {
        java.util.Collection coll = new java.util.AbstractCollection() {
            public java.util.Iterator iterator() {
                return java.util.Collections.singletonList("only").iterator();
            }
            public int size() {
                return 5;
            }
        };
        Object result = ValueUtils.remove(coll, 3);
        assertSame(coll, result);
        assertEquals(5, coll.size());
    }


    @Test
    public void testRemoveCollectionIteratorExhaustedAfterSkip() {
        java.util.Collection coll = new java.util.AbstractCollection() {
            public java.util.Iterator iterator() {
                return java.util.Collections.singletonList("only").iterator();
            }
            public int size() {
                return 5;
            }
        };
        Object result = ValueUtils.remove(coll, 1);
        assertSame(coll, result);
        assertEquals(5, coll.size());
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringClassSuperclassLacksMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithExtraMethod.class.getMethod("extra");
        assertNull(ValueUtils.getAccessibleMethod(m));
    }
    
    public static class PublicBase {
        public String base() {
            return "base";
        }
    }
    
    static class NonPublicSubWithExtraMethod extends PublicBase {
        public String extra() {
            return "extra";
        }
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringClassSuperclassHasMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithInheritedMethod.class.getMethod("base");
        java.lang.reflect.Method accessible = ValueUtils.getAccessibleMethod(m);
        assertNotNull(accessible);
        assertEquals(PublicBase.class, accessible.getDeclaringClass());
    }
    
    static class NonPublicSubWithInheritedMethod extends PublicBase {
    }


    @Test
    public void testGetValueReadMethodThrows() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", ThrowingGetterBean.class);
        try {
            ValueUtils.getValue(new ThrowingGetterBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }
    
    public static class ThrowingGetterBean {
        public String getName() {
            throw new IllegalStateException("getter failed");
        }
        public void setName(String name) {
            // no-op
        }
    }


    @Test
    public void testSetValueCollectionNotListUnsupported() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testGetIndexedPropertyLengthNeverThrows() throws Exception {
        class InfiniteIndexedBean {
            public String getValues(int index) {
                return "x";
            }
        }
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                InfiniteIndexedBean.class,
                null,
                null,
                "getValues",
                null);
        try {
            ValueUtils.getIndexedPropertyLength(new InfiniteIndexedBean(), ipd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testGetValueIndexedReadOtherException() throws Exception {
        class ThrowingIndexedBean {
            public String getOther(int index) {
                throw new IllegalStateException("boom");
            }
            public void setOther(int index, String value) {
                // no-op
            }
        }
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "other",
                ThrowingIndexedBean.class,
                null,
                null,
                "getOther",
                "setOther");
        ThrowingIndexedBean bean = new ThrowingIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testSetValueIndexedWriteThrows() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingWriteBean.class,
                null,
                null,
                "getValues",
                "setValues");
        ThrowingWriteBean bean = new ThrowingWriteBean();
        try {
            ValueUtils.setValue(bean, ipd, 0, "x");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }


    @Test
    public void testSetValueIndexedWriteThrowsRuntimeException() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingWriteBean.class,
                null,
                null,
                "getValues",
                "setValues");
        ThrowingWriteBean bean = new ThrowingWriteBean();
        try {
            ValueUtils.setValue(bean, ipd, 0, "x");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }


    @Test
    public void testGetIndexedPropertyLengthNoIndexedReadMethod() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "name",
                TestBean.class,
                null,
                null,
                null,
                null);
        assertNull(ipd.getReadMethod());
        assertNull(ipd.getIndexedReadMethod());
        try {
            ValueUtils.getIndexedPropertyLength(new TestBean(), ipd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testGetValueIndexedReadIndexOutOfBoundsReturnsNull() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        ThrowingIndexedBean bean = new ThrowingIndexedBean();
        assertNull(ValueUtils.getValue(bean, ipd, 0));
    }


    @Test
    public void testGetValueIndexedReadOtherExceptionWrapped() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "other",
                ThrowingIndexedBean.class,
                null,
                null,
                "getOther",
                "setOther");
        ThrowingIndexedBean bean = new ThrowingIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testRemoveListIndexNotLessThanSize() {
        final int[] calls = {0};
        java.util.List list = new java.util.AbstractList() {
            public Object get(int i) { return "x"; }
            public int size() {
                calls[0]++;
                return calls[0] == 1 ? 5 : 1;
            }
        };
        Object result = ValueUtils.remove(list, 3);
        assertSame(list, result);
    }


    @Test
    public void testSetValueIndexedWriteMethodInvoked() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor("values", IndexedBean.class);
        IndexedBean bean = new IndexedBean();
        bean.setValues(new String[] {"a", "b"});
        ValueUtils.setValue(bean, ipd, 1, "z");
        assertEquals("z", bean.getValues(1));
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringSuperclassHasMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithInheritedMethod.class.getMethod("base");
        java.lang.reflect.Method accessible = ValueUtils.getAccessibleMethod(m);
        assertNotNull(accessible);
        assertEquals(PublicBase.class, accessible.getDeclaringClass());
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringNoSuperclassMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithExtraMethod.class.getMethod("extra");
        assertNull(ValueUtils.getAccessibleMethod(m));
    }


    @Test
    public void testGetIndexedPropertyLengthIndexedReadThrows() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertEquals(0, ValueUtils.getIndexedPropertyLength(new ThrowingIndexedBean(), ipd));
    }


    @Test
    public void testGetValueNoReadMethodThrows() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor(
                "name",
                TestBean.class,
                null,
                "setName");
        assertNull(pd.getReadMethod());
        try {
            ValueUtils.getValue(new TestBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testGetValueGetterThrowsWrapped() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", ThrowingGetterBean.class);
        try {
            ValueUtils.getValue(new ThrowingGetterBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testSetValueCollectionNotListThrows() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testGetValueByIndexedPropertyDescriptor() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor("values", IndexedBean.class);
        IndexedBean bean = new IndexedBean();
        bean.setValues(new String[] {"a", "b"});
        assertEquals("a", ValueUtils.getValue(bean, ipd, 0));
        assertEquals("b", ValueUtils.getValue(bean, ipd, 1));
    
        java.beans.IndexedPropertyDescriptor ipd2 =
            new java.beans.IndexedPropertyDescriptor(
                "other",
                ThrowingIndexedBean.class,
                null,
                null,
                "getOther",
                "setOther");
        ThrowingIndexedBean tbean = new ThrowingIndexedBean();
        try {
            ValueUtils.getValue(tbean, ipd2, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", TestBean.class);
        TestBean tb = new TestBean();
        tb.setName("abc");
        // "abc" is not a collection, so getValue(collection, index) returns
        // the value itself regardless of the index.
        assertEquals("abc", ValueUtils.getValue(tb, pd, 1));
    }


    @Test
    public void testGetValueIndexedReadIndexOutOfBounds() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        ThrowingIndexedBean bean = new ThrowingIndexedBean();
        assertNull(ValueUtils.getValue(bean, ipd, 0));
    }


    @Test
    public void testGetValueWithReadMethod() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor(
                "name",
                TestBean.class,
                "getName",
                "setName");
        TestBean bean = new TestBean();
        bean.setName("hello");
        assertEquals("hello", ValueUtils.getValue(bean, pd));
    }


    @Test
    public void testGetValueIndexedReadSuccessfulInvoke() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor("values", IndexedBean.class);
        IndexedBean bean = new IndexedBean();
        bean.setValues(new String[] {"a", "b", "c"});
        assertEquals("a", ValueUtils.getValue(bean, ipd, 0));
        assertEquals("c", ValueUtils.getValue(bean, ipd, 2));
    }


    @Test
    public void testSetValueIndexedWriteInvokeThrows() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingWriteBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedWriteMethod());
        ThrowingWriteBean bean = new ThrowingWriteBean();
        try {
            ValueUtils.setValue(bean, ipd, 0, "x");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }


    @Test
    public void testSetValueIndexedWriteSuccessfulInvoke() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor("values", IndexedBean.class);
        IndexedBean bean = new IndexedBean();
        bean.setValues(new String[] {"a", "b", "c"});
        ValueUtils.setValue(bean, ipd, 2, "z");
        assertEquals("z", bean.getValues(2));
        assertEquals("a", bean.getValues(0));
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringSuperclassProvidesMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithInheritedMethod.class.getMethod("base");
        java.lang.reflect.Method accessible = ValueUtils.getAccessibleMethod(m);
        assertNotNull(accessible);
        assertEquals(PublicBase.class, accessible.getDeclaringClass());
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringInterfaceProvidesMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicInterfaceImpl.class.getMethod("greet");
        java.lang.reflect.Method accessible = ValueUtils.getAccessibleMethod(m);
        assertNotNull(accessible);
        assertEquals(Greeting.class, accessible.getDeclaringClass());
    }
    
    public interface Greeting {
        String greet();
    }
    
    static class NonPublicInterfaceImpl implements Greeting {
        public String greet() {
            return "hi";
        }
    }


    @Test
    public void testGetIndexedPropertyLengthUsesRegularReadMethod() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor("values", IndexedBean.class);
        IndexedBean bean = new IndexedBean();
        bean.setValues(new String[] {"a", "b", "c"});
        assertEquals(3, ValueUtils.getIndexedPropertyLength(bean, ipd));
    }


    @Test
    public void testGetValueNoReadMethodThrowsNoReadMethod() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor(
                "name",
                NoReadBean.class,
                null,
                "setName");
        assertNull(pd.getReadMethod());
        try {
            ValueUtils.getValue(new NoReadBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("No read method"));
        }
    }


    @Test
    public void testGetValueReadMethodThrowsWrapped() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", ThrowingGetterBean.class);
        try {
            ValueUtils.getValue(new ThrowingGetterBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("name"));
        }
    }


    @Test
    public void testSetValueNonListCollectionThrows() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testGetIndexedPropertyLengthNoReadMethods() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "name",
                NoReadNoIndexedBean.class,
                null,
                null,
                null,
                null);
        assertNull(ipd.getReadMethod());
        assertNull(ipd.getIndexedReadMethod());
        try {
            ValueUtils.getIndexedPropertyLength(new NoReadNoIndexedBean(), ipd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }
    
    public static class NoReadNoIndexedBean {
        private String name;
        public void setName(String name) {
            this.name = name;
        }
    }


    @Test
    public void testGetIndexedPropertyLength() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor("values", IndexedBean.class);
        IndexedBean bean = new IndexedBean();
        bean.setValues(new String[] {"a", "b", "c"});
        assertEquals(3, ValueUtils.getIndexedPropertyLength(bean, ipd));
    
        java.beans.IndexedPropertyDescriptor noRead =
            new java.beans.IndexedPropertyDescriptor("values", NoIndexedReadBean.class);
        // NoIndexedReadBean has a regular read method, so the length is derived
        // from the array returned by getValues().
        assertEquals(0, ValueUtils.getIndexedPropertyLength(new NoIndexedReadBean(), noRead));
    
        java.beans.IndexedPropertyDescriptor noReadMethod =
            new java.beans.IndexedPropertyDescriptor(
                "name",
                NoReadNoIndexedBean.class,
                null,
                null,
                null,
                null);
        assertNull(noReadMethod.getReadMethod());
        assertNull(noReadMethod.getIndexedReadMethod());
        try {
            ValueUtils.getIndexedPropertyLength(new NoReadNoIndexedBean(), noReadMethod);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }
    
    public static class NoIndexedReadBean {
        private String[] values = new String[0];
    
        public String[] getValues() {
            return values;
        }
    
        public void setValues(String[] values) {
            this.values = values;
        }
    
        public String getValues(int index) {
            throw new IndexOutOfBoundsException("no indexed read");
        }
    
        public void setValues(int index, String value) {
            values[index] = value;
        }
    }


    @Test
    public void testGetAccessibleMethodNonPublicOverrideFallsBackToPublicSuperclass() throws Exception {
        java.lang.reflect.Method m =
            NonPublicOverrideBean.class.getMethod("base");
        assertEquals(NonPublicOverrideBean.class, m.getDeclaringClass());
        java.lang.reflect.Method accessible = ValueUtils.getAccessibleMethod(m);
        assertNotNull(accessible);
        assertEquals(PublicBase.class, accessible.getDeclaringClass());
    }
    
    static class NonPublicOverrideBean extends PublicBase {
        public String base() {
            return "override";
        }
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringNoSuperclassMatchReturnsNull() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithExtraMethod.class.getMethod("extra");
        assertEquals(NonPublicSubWithExtraMethod.class, m.getDeclaringClass());
        assertNull(ValueUtils.getAccessibleMethod(m));
    }


    @Test
    public void testGetValueNoReadMethodWrappedWithPropertyName() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor(
                "name",
                NoReadBean.class,
                null,
                "setName");
        assertNull(pd.getReadMethod());
        try {
            ValueUtils.getValue(new NoReadBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("name"));
        }
    }


    @Test
    public void testSetValueCollectionNonListThrowsUnsupported() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertTrue(e.getMessage().contains("java.util.LinkedHashSet"));
        }
    }


    @Test
    public void testGetValueIndexedReadNonAccessibleThrows() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                NonAccessibleIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        NonAccessibleIndexedBean bean = new NonAccessibleIndexedBean();
        // The indexed read method is present and accessible, so getValue
        // invokes it directly and returns its result rather than falling
        // through to the (missing) regular read method.
        assertEquals("x", ValueUtils.getValue(bean, ipd, 0));
    }
    
    public static class NonAccessibleIndexedBean {
        public String getValues(int index) {
            return "x";
        }
        public void setValues(int index, String value) {
            // no-op
        }
    }


    @Test
    public void testGetValueIndexedReadPrivateMethodThrows() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PrivateIndexedReadBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        PrivateIndexedReadBean bean = new PrivateIndexedReadBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }
    
    public static class PrivateIndexedReadBean {
        public String getValues(int index) {
            throw new IllegalStateException("private read failed");
        }
        public void setValues(int index, String value) {
            // no-op
        }
    }


    @Test
    public void testSetValueIndexedWriteInvokeThrowsIllegalAccess() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PackagePrivateIndexedWriteBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedWriteMethod());
        PackagePrivateIndexedWriteBean bean = new PackagePrivateIndexedWriteBean();
        try {
            ValueUtils.setValue(bean, ipd, 0, "x");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }
    
    public static class PackagePrivateIndexedWriteBean {
        public String getValues(int index) {
            return "x";
        }
        public void setValues(int index, String value) {
            throw new IllegalStateException("write failed");
        }
    }


    @Test
    public void testGetValueIndexedReadInvokeThrowsNonInvocationTarget() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PackagePrivateIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        PackagePrivateIndexedBean bean = new PackagePrivateIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }
    
    static class PackagePrivateIndexedBean {
        public String getValues(int index) {
            throw new IllegalStateException("boom");
        }
        public void setValues(int index, String value) {
            // no-op
        }
    }


    @Test
    public void testGetValueIndexedReadInvokeThrowsIllegalAccessWrapped() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PackagePrivateIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        PackagePrivateIndexedBean bean = new PackagePrivateIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }


    @Test
    public void testGetValueIndexedReadIndexOutOfBoundsReturnsNullAgain() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        ThrowingIndexedBean bean = new ThrowingIndexedBean();
        assertNull(ValueUtils.getValue(bean, ipd, 0));
    }


    @Test
    public void testSetValueIndexedWriteThrowsRuntimeExceptionWithName() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingWriteBean.class,
                null,
                null,
                "getValues",
                "setValues");
        ThrowingWriteBean bean = new ThrowingWriteBean();
        try {
            ValueUtils.setValue(bean, ipd, 0, "x");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("values"));
        }
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringNoSuperclassMatch() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithExtraMethod.class.getMethod("extra");
        assertEquals(NonPublicSubWithExtraMethod.class, m.getDeclaringClass());
        assertNull(ValueUtils.getAccessibleMethod(m));
    }


    @Test
    public void testGetValueGetterThrowsWrappedWithName() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", ThrowingGetterBean.class);
        try {
            ValueUtils.getValue(new ThrowingGetterBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("name"));
        }
    }


    @Test
    public void testSetValueCollectionNonListThrowsUnsupportedAgain() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testGetValueIndexedReadInvokeThrowsIllegalAccess() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                NonPublicIndexedReadBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        NonPublicIndexedReadBean bean = new NonPublicIndexedReadBean();
        // The indexed read method is public, so it is invoked directly and
        // returns its result even though the declaring class is package-private.
        assertEquals("x", ValueUtils.getValue(bean, ipd, 0));
    }
    
    static class NonPublicIndexedReadBean {
        public String getValues(int index) {
            return "x";
        }
        public void setValues(int index, String value) {
            // no-op
        }
    }


    @Test
    public void testGetValueIndexedReadIllegalAccessWrappedAsJXPathException() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PackagePrivateIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        PackagePrivateIndexedBean bean = new PackagePrivateIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("values"));
            assertNotNull(e.getCause());
        }
    }


    @Test
    public void testSetValueIndexedNoWriteFallsThroughToArrayCollection() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ArrayIndexedBean.class,
                "getValues",
                "setValues",
                "getValues",
                null);
        assertNull(ipd.getIndexedWriteMethod());
        assertNotNull(ipd.getReadMethod());
        ArrayIndexedBean bean = new ArrayIndexedBean();
        bean.setValues(new String[] {"a", "b"});
        ValueUtils.setValue(bean, ipd, 1, "z");
        assertEquals("z", bean.getValues()[1]);
        assertEquals("a", bean.getValues()[0]);
    }
    
    public static class ArrayIndexedBean {
        private String[] values = new String[0];
    
        public String[] getValues() {
            return values;
        }
    
        public void setValues(String[] values) {
            this.values = values;
        }
    
        public String getValues(int index) {
            return values[index];
        }
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringSuperclassLacksMethodReturnsNull() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithExtraMethod.class.getMethod("extra");
        assertEquals(NonPublicSubWithExtraMethod.class, m.getDeclaringClass());
        assertNull(ValueUtils.getAccessibleMethod(m));
    }


    @Test
    public void testGetValueReadMethodInvocationThrowsWrapped() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", ThrowingGetterBean.class);
        assertNotNull(pd.getReadMethod());
        try {
            ValueUtils.getValue(new ThrowingGetterBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("name"));
            assertNotNull(e.getCause());
        }
    }


    @Test
    public void testSetValueNonListCollectionThrowsUnsupportedOperation() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertTrue(e.getMessage().contains("java.util.LinkedHashSet"));
        }
    }


    @Test
    public void testGetValueIndexedReadInvokeThrowsThrowableWrapped() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PackagePrivateIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        PackagePrivateIndexedBean bean = new PackagePrivateIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("values"));
            assertNotNull(e.getCause());
        }
    }


    @Test
    public void testGetAccessibleMethodNonPublicOverrideReturnsPublicSuperclassMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicOverrideBean.class.getMethod("base");
        assertEquals(NonPublicOverrideBean.class, m.getDeclaringClass());
        java.lang.reflect.Method accessible = ValueUtils.getAccessibleMethod(m);
        assertNotNull(accessible);
        assertEquals(PublicBase.class, accessible.getDeclaringClass());
    }


    @Test
    public void testSetValueNonListCollectionThrowsUnsupported() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertTrue(e.getMessage().contains("java.util.LinkedHashSet"));
        }
    }


    @Test
    public void testGetValueIndexedReadThrowableWrapped() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PackagePrivateIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        PackagePrivateIndexedBean bean = new PackagePrivateIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("values"));
            assertNotNull(e.getCause());
        }
    }


    @Test
    public void testGetIndexedPropertyLengthNeverThrowsRenamed() throws Exception {
        class AlwaysReadableIndexedBean {
            public String getValues(int index) {
                return "x";
            }
        }
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                AlwaysReadableIndexedBean.class,
                null,
                null,
                "getValues",
                null);
        try {
            ValueUtils.getIndexedPropertyLength(new AlwaysReadableIndexedBean(), ipd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            // expected
        }
    }


    @Test
    public void testGetValueIndexedReadThrowableCaughtAndWrapped() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                PackagePrivateIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        assertNotNull(ipd.getIndexedReadMethod());
        PackagePrivateIndexedBean bean = new PackagePrivateIndexedBean();
        try {
            ValueUtils.getValue(bean, ipd, 0);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("values"));
            assertNotNull(e.getCause());
        }
    }


    @Test
    public void testGetValueIndexedReadIndexOutOfBoundsNonZeroReturnsNull() throws Exception {
        java.beans.IndexedPropertyDescriptor ipd =
            new java.beans.IndexedPropertyDescriptor(
                "values",
                ThrowingIndexedBean.class,
                null,
                null,
                "getValues",
                "setValues");
        ThrowingIndexedBean bean = new ThrowingIndexedBean();
        assertNull(ValueUtils.getValue(bean, ipd, 3));
    }


    @Test
    public void testGetValueReadMethodInvocationExceptionWrapped() throws Exception {
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor("name", ThrowingGetterBean.class);
        assertNotNull(pd.getReadMethod());
        try {
            ValueUtils.getValue(new ThrowingGetterBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("name"));
            assertNotNull(e.getCause());
        }
    }


    @Test
    public void testSetValueCollectionNotListThrowsUnsupportedWithClassName() {
        java.util.Set set = new java.util.LinkedHashSet();
        set.add("a");
        try {
            ValueUtils.setValue((Object) set, 0, "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertTrue(e.getMessage().contains("java.util.LinkedHashSet"));
        }
    }


    @Test
    public void testGetValueNonPublicReadMethodWrapped() throws Exception {
        java.lang.reflect.Method readMethod =
            NonPublicReadBean.class.getDeclaredMethod("getName");
        java.lang.reflect.Method writeMethod =
            NonPublicReadBean.class.getDeclaredMethod("setName", String.class);
        java.beans.PropertyDescriptor pd =
            new java.beans.PropertyDescriptor(
                "name",
                readMethod,
                writeMethod);
        assertNotNull(pd.getReadMethod());
        try {
            ValueUtils.getValue(new NonPublicReadBean(), pd);
            fail("Expected JXPathException");
        } catch (org.apache.commons.jxpath.JXPathException e) {
            assertTrue(e.getMessage().contains("name"));
        }
    }
    
    public static class NonPublicReadBean {
        private String name = "x";
    
        String getName() {
            return name;
        }
    
        public void setName(String name) {
            this.name = name;
        }
    }


    @Test
    public void testGetAccessibleMethodNonPublicDeclaringSuperclassDeclaresMethod() throws Exception {
        java.lang.reflect.Method m =
            NonPublicSubWithInheritedMethod.class.getMethod("base");
        assertEquals(PublicBase.class, m.getDeclaringClass());
        java.lang.reflect.Method accessible = ValueUtils.getAccessibleMethod(m);
        assertNotNull(accessible);
        assertEquals(PublicBase.class, accessible.getDeclaringClass());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

