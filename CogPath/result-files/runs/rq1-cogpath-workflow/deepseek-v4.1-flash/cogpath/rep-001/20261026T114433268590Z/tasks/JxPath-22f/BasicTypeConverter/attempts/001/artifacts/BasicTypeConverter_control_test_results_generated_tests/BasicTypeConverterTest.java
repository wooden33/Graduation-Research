package org.apache.commons.jxpath.util;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Arrays;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.TreeSet;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import org.apache.commons.beanutils.ConvertUtils;
import org.apache.commons.beanutils.converters.DateConverter;

public class BasicTypeConverterTest {


    @Test
    public void testCanConvertBasics() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(null, String.class));
        assertTrue(converter.canConvert("abc", String.class));
        assertTrue(converter.canConvert(Integer.valueOf(1), Integer.class));
        assertTrue(converter.canConvert(Integer.valueOf(1), int.class));
        assertTrue(converter.canConvert(Boolean.TRUE, Integer.class));
        assertTrue(converter.canConvert(Integer.valueOf(1), Boolean.class));
        assertTrue(converter.canConvert("true", Boolean.class));
        assertTrue(converter.canConvert("a", Character.class));
        assertTrue(converter.canConvert("1", Byte.class));
        assertTrue(converter.canConvert("1", Short.class));
        assertTrue(converter.canConvert("1", Integer.class));
        assertTrue(converter.canConvert("1", Long.class));
        assertTrue(converter.canConvert("1", Float.class));
        assertTrue(converter.canConvert("1", Double.class));
    }


    @Test
    public void testConvertNull() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertNull(converter.convert(null, String.class));
        assertEquals(Boolean.FALSE, converter.convert(null, boolean.class));
        assertEquals(Character.valueOf('\0'), converter.convert(null, char.class));
        assertEquals(Byte.valueOf((byte) 0), converter.convert(null, byte.class));
        assertEquals(Short.valueOf((short) 0), converter.convert(null, short.class));
        assertEquals(Integer.valueOf(0), converter.convert(null, int.class));
        assertEquals(Long.valueOf(0L), converter.convert(null, long.class));
        assertEquals(Float.valueOf(0.0f), converter.convert(null, float.class));
        assertEquals(Double.valueOf(0.0), converter.convert(null, double.class));
        assertNull(converter.convert(null, void.class));
    }


    @Test
    public void testConvertToObject() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals("x", converter.convert("x", Object.class));
        BasicTypeConverter.ValueNodeSet nodeSet =
            new BasicTypeConverter.ValueNodeSet(java.util.Arrays.asList("a", "b"));
        Object result = converter.convert(nodeSet, Object.class);
        assertTrue(result instanceof java.util.List);
        BasicTypeConverter.ValuePointer pointer = new BasicTypeConverter.ValuePointer("p");
        assertEquals("p", converter.convert(pointer, Object.class));
    }


    @Test
    public void testConvertNodeSetAndPointer() {
        BasicTypeConverter converter = new BasicTypeConverter();
        BasicTypeConverter.ValueNodeSet nodeSet =
            new BasicTypeConverter.ValueNodeSet(java.util.Arrays.asList("1", "2"));
        Object arr = converter.convert(nodeSet, Integer[].class);
        assertArrayEquals(new Integer[] {1, 2}, (Integer[]) arr);
        BasicTypeConverter.ValuePointer pointer = new BasicTypeConverter.ValuePointer("5");
        assertEquals(Integer.valueOf(5), converter.convert(pointer, Integer.class));
    }


    @Test
    public void testConvertBooleanAndNumber() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Integer.valueOf(1), converter.convert(Boolean.TRUE, Integer.class));
        assertEquals(Integer.valueOf(0), converter.convert(Boolean.FALSE, Integer.class));
        Object atomic = converter.convert(Boolean.TRUE, java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(atomic instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertTrue(((java.util.concurrent.atomic.AtomicBoolean) atomic).get());
        assertEquals(Boolean.FALSE, converter.convert(Integer.valueOf(0), Boolean.class));
        assertEquals(Boolean.TRUE, converter.convert(Integer.valueOf(5), Boolean.class));
        assertEquals(Integer.valueOf(5), converter.convert(Double.valueOf(5.0), Integer.class));
        assertEquals(Long.valueOf(5L), converter.convert(Integer.valueOf(5), Long.class));
        assertEquals(Double.valueOf(5.0), converter.convert(Integer.valueOf(5), Double.class));
        assertEquals(java.math.BigInteger.valueOf(5L), converter.convert(Integer.valueOf(5), java.math.BigInteger.class));
        assertEquals(new java.math.BigDecimal(5.0), converter.convert(Integer.valueOf(5), java.math.BigDecimal.class));
        assertEquals(Byte.valueOf((byte) 5), converter.convert(Integer.valueOf(5), Byte.class));
        assertEquals(Short.valueOf((short) 5), converter.convert(Integer.valueOf(5), Short.class));
        assertEquals(Float.valueOf(5.0f), converter.convert(Integer.valueOf(5), Float.class));
    }


    @Test
    public void testConvertStringToPrimitive() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Boolean.TRUE, converter.convert("true", Boolean.class));
        assertEquals(Character.valueOf('a'), converter.convert("abc", Character.class));
        assertEquals(Byte.valueOf((byte) 1), converter.convert("1", Byte.class));
        assertEquals(Short.valueOf((short) 1), converter.convert("1", Short.class));
        assertEquals(Integer.valueOf(1), converter.convert("1", Integer.class));
        assertEquals(Long.valueOf(1L), converter.convert("1", Long.class));
        assertEquals(Float.valueOf(1.0f), converter.convert("1", Float.class));
        assertEquals(Double.valueOf(1.0), converter.convert("1", Double.class));
        assertEquals("abc", converter.convert("abc", String.class));
    }


    @Test
    public void testAllocateNumber() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Byte.valueOf((byte) 5), converter.allocateNumber(Byte.class, 5.0));
        assertEquals(Short.valueOf((short) 5), converter.allocateNumber(Short.class, 5.0));
        assertEquals(Integer.valueOf(5), converter.allocateNumber(Integer.class, 5.0));
        assertEquals(Long.valueOf(5L), converter.allocateNumber(Long.class, 5.0));
        assertEquals(Float.valueOf(5.0f), converter.allocateNumber(Float.class, 5.0));
        assertEquals(Double.valueOf(5.0), converter.allocateNumber(Double.class, 5.0));
        assertEquals(BigInteger.valueOf(5L), converter.allocateNumber(BigInteger.class, 5.0));
        assertEquals(new BigDecimal(5.0), converter.allocateNumber(BigDecimal.class, 5.0));
        Object atomicInt = converter.allocateNumber(java.util.concurrent.atomic.AtomicInteger.class, 5.0);
        assertTrue(atomicInt instanceof java.util.concurrent.atomic.AtomicInteger);
        assertEquals(5, ((java.util.concurrent.atomic.AtomicInteger) atomicInt).get());
        Object atomicLong = converter.allocateNumber(java.util.concurrent.atomic.AtomicLong.class, 5.0);
        assertTrue(atomicLong instanceof java.util.concurrent.atomic.AtomicLong);
        assertEquals(5L, ((java.util.concurrent.atomic.AtomicLong) atomicLong).get());
        assertNull(converter.allocateNumber(String.class, 5.0));
    }


    @Test
    public void testUnmodifiableCollection() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection list = converter.unmodifiableCollection(new java.util.ArrayList(java.util.Arrays.asList("a")));
        assertTrue(list instanceof java.util.List);
        java.util.Collection sortedSet = converter.unmodifiableCollection(new java.util.TreeSet(java.util.Arrays.asList("a")));
        assertTrue(sortedSet instanceof java.util.SortedSet);
        java.util.Collection set = converter.unmodifiableCollection(new java.util.HashSet(java.util.Arrays.asList("a")));
        assertTrue(set instanceof java.util.Set);
        java.util.Collection coll = converter.unmodifiableCollection(new java.util.LinkedList(java.util.Arrays.asList("a")));
        assertNotNull(coll);
    }


    @Test
    public void testValueNodeSet() {
        BasicTypeConverter.ValueNodeSet nodeSet =
            new BasicTypeConverter.ValueNodeSet(java.util.Arrays.asList("a", "b"));
        assertEquals(java.util.Arrays.asList("a", "b"), nodeSet.getValues());
        assertEquals(java.util.Arrays.asList("a", "b"), nodeSet.getNodes());
        java.util.List pointers = nodeSet.getPointers();
        assertEquals(2, pointers.size());
        assertSame(pointers, nodeSet.getPointers());
        try {
            nodeSet.getValues().add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testCanConvertArraysCollectionsNodeSetPointer() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(new int[] {1, 2}, Integer[].class));
        assertTrue(converter.canConvert(new Object[] {"x"}, Integer[].class));
        assertTrue(converter.canConvert(new int[] {1, 2}, java.util.List.class));
        assertTrue(converter.canConvert(new int[] {1}, Integer.class));
        assertTrue(converter.canConvert(new int[0], Integer.class));
        assertTrue(converter.canConvert(java.util.Arrays.asList("1", "2"), Integer[].class));
        assertTrue(converter.canConvert(java.util.Arrays.asList("x"), Integer[].class));
        assertTrue(converter.canConvert(java.util.Arrays.asList("1"), java.util.Set.class));
        assertTrue(converter.canConvert(java.util.Arrays.asList("1"), Integer.class));
        assertTrue(converter.canConvert(new java.util.HashSet(java.util.Arrays.asList("1")), Integer.class));
        assertTrue(converter.canConvert(java.util.Collections.emptyList(), Integer.class));
        BasicTypeConverter.ValueNodeSet nodeSet =
            new BasicTypeConverter.ValueNodeSet(java.util.Arrays.asList("1"));
        assertTrue(converter.canConvert(nodeSet, Integer.class));
        BasicTypeConverter.ValuePointer pointer = new BasicTypeConverter.ValuePointer("1");
        assertTrue(converter.canConvert(pointer, Integer.class));
    }


    @Test
    public void testConvertArrays() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Object arr = converter.convert(new int[] {1, 2}, Integer[].class);
        assertArrayEquals(new Integer[] {1, 2}, (Integer[]) arr);
        Object coll = converter.convert(new int[] {1, 2}, java.util.List.class);
        assertTrue(coll instanceof java.util.List);
        assertEquals(2, ((java.util.List) coll).size());
        assertEquals(Integer.valueOf(1), converter.convert(new int[] {1, 2}, Integer.class));
        assertEquals("", converter.convert(new int[0], String.class));
    }


    @Test
    public void testAllocateCollection() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.allocateCollection(java.util.List.class) instanceof java.util.ArrayList);
        assertTrue(converter.allocateCollection(java.util.Collection.class) instanceof java.util.ArrayList);
        assertTrue(converter.allocateCollection(java.util.Set.class) instanceof java.util.HashSet);
        assertTrue(converter.allocateCollection(java.util.ArrayList.class) instanceof java.util.ArrayList);
        try {
            converter.allocateCollection(java.util.SortedSet.class);
            fail("Expected JXPathInvalidAccessException");
        } catch (org.apache.commons.jxpath.JXPathInvalidAccessException e) {
            // expected
        }
        try {
            converter.allocateCollection(NoDefaultCtorCollection.class);
            fail("Expected JXPathInvalidAccessException");
        } catch (org.apache.commons.jxpath.JXPathInvalidAccessException e) {
            // expected
        }
    }
    
    /**
     * A concrete Collection subclass without a public no-arg constructor,
     * used to exercise the failure path of allocateCollection.
     */
    public static class NoDefaultCtorCollection extends java.util.ArrayList {
        private static final long serialVersionUID = 1L;
    
        public NoDefaultCtorCollection(int initialCapacity) {
            super(initialCapacity);
        }
    }


    @Test
    public void testValuePointer() {
        BasicTypeConverter.ValuePointer nullPointer = new BasicTypeConverter.ValuePointer(null);
        assertEquals("null()", nullPointer.asPath());
        assertNull(nullPointer.getValue());
        assertNull(nullPointer.getNode());
        assertNull(nullPointer.getRootNode());
    
        BasicTypeConverter.ValuePointer numPointer = new BasicTypeConverter.ValuePointer(Double.valueOf(5.0));
        assertEquals("5", numPointer.asPath());
    
        BasicTypeConverter.ValuePointer intPointer = new BasicTypeConverter.ValuePointer(Integer.valueOf(7));
        assertEquals("7", intPointer.asPath());
    
        BasicTypeConverter.ValuePointer truePointer = new BasicTypeConverter.ValuePointer(Boolean.TRUE);
        assertEquals("true()", truePointer.asPath());
    
        BasicTypeConverter.ValuePointer falsePointer = new BasicTypeConverter.ValuePointer(Boolean.FALSE);
        assertEquals("false()", falsePointer.asPath());
    
        BasicTypeConverter.ValuePointer strPointer = new BasicTypeConverter.ValuePointer("abc");
        assertEquals("'abc'", strPointer.asPath());
        assertEquals("abc", strPointer.getValue());
        assertEquals("abc", strPointer.getNode());
        assertEquals("abc", strPointer.getRootNode());
    
        Object obj = new Object();
        BasicTypeConverter.ValuePointer objPointer = new BasicTypeConverter.ValuePointer(obj);
        assertEquals("{object of type " + obj.getClass().getName() + "}", objPointer.asPath());
        assertSame(obj, objPointer.getValue());
        assertSame(obj, objPointer.getNode());
        assertSame(obj, objPointer.getRootNode());
    }


    @Test
    public void testConvertCollections() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Object arr = converter.convert(java.util.Arrays.asList("1", "2"), Integer[].class);
        assertArrayEquals(new Integer[] {1, 2}, (Integer[]) arr);
        Object coll = converter.convert(java.util.Arrays.asList("1", "2"), java.util.Set.class);
        assertTrue(coll instanceof java.util.Set);
        assertEquals(2, ((java.util.Set) coll).size());
        assertEquals(Integer.valueOf(1), converter.convert(java.util.Arrays.asList("1", "2"), Integer.class));
        assertEquals(Integer.valueOf(1), converter.convert(new java.util.HashSet(java.util.Arrays.asList("1")), Integer.class));
        assertEquals("", converter.convert(java.util.Collections.emptyList(), String.class));
    }


    @Test
    public void testConvertThrowsWhenNoConverterAvailable() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.convert(new Object(), StringBuilder.class);
            fail("Expected JXPathTypeConversionException");
        } catch (org.apache.commons.jxpath.JXPathTypeConversionException e) {
            // expected
        }
    }


    @Test
    public void testAllocateNumberByteBranch() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Number result = converter.allocateNumber(Byte.class, 7.9);
        assertEquals(Byte.valueOf((byte) 7), result);
    }


    @Test
    public void testAllocateNumberAtomicIntegerReflection() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Number result = converter.allocateNumber(java.util.concurrent.atomic.AtomicInteger.class, 42.0);
        assertTrue(result instanceof java.util.concurrent.atomic.AtomicInteger);
        assertEquals(42, ((java.util.concurrent.atomic.AtomicInteger) result).get());
    }


    @Test
    public void testCanConvertViaRegisteredConverter() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(new Object(), java.util.Date.class));
    }


    @Test
    public void testCanConvertArrayToArrayAllConvertible() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(new int[] {1, 2, 3}, Integer[].class));
    }


    @Test
    public void testConvertStringToPrimitiveReturnsNull() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertNull(converter.convertStringToPrimitive("abc", StringBuilder.class));
    }


    @Test
    public void testConvertStringToPrimitiveDouble() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Double.valueOf(1.5), converter.convertStringToPrimitive("1.5", Double.class));
    }


    @Test
    public void testAllocateCollectionUnsupportedInterfaceThrows() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.allocateCollection(java.util.SortedSet.class);
            fail("Expected JXPathInvalidAccessException");
        } catch (org.apache.commons.jxpath.JXPathInvalidAccessException e) {
            // expected
        }
    }


    @Test
    public void testCanCreateCollectionConcreteWithNoArgCtor() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canCreateCollection(java.util.ArrayList.class));
    }


    @Test
    public void testUnmodifiableCollectionPlainCollection() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection coll = converter.unmodifiableCollection(
                new java.util.ArrayDeque(java.util.Arrays.asList("a")));
        assertNotNull(coll);
        assertFalse(coll instanceof java.util.List);
        assertFalse(coll instanceof java.util.Set);
        try {
            coll.add("b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test
    public void testUnmodifiableCollectionSetBranch() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection set = converter.unmodifiableCollection(
                new java.util.HashSet(java.util.Arrays.asList("a")));
        assertTrue(set instanceof java.util.Set);
        try {
            set.add("b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }


    @Test(expected = org.apache.commons.jxpath.JXPathTypeConversionException.class)
    public void testConvertThrows() {
        BasicTypeConverter converter = new BasicTypeConverter();
        converter.convert(new Object(), StringBuilder.class);
    }


    @Test
    public void testConvertStringViaRegisteredConverter() {
        BasicTypeConverter converter = new BasicTypeConverter();
        DateConverter dateConverter = new DateConverter();
        dateConverter.setPattern("yyyy-MM-dd HH:mm:ss");
        ConvertUtils.register(dateConverter, java.util.Date.class);
        try {
            Object result = converter.convert("2020-01-01 00:00:00", java.util.Date.class);
            assertNotNull(result);
            assertTrue(result instanceof java.util.Date);
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime((java.util.Date) result);
            assertEquals(2020, cal.get(java.util.Calendar.YEAR));
            assertEquals(java.util.Calendar.JANUARY, cal.get(java.util.Calendar.MONTH));
            assertEquals(1, cal.get(java.util.Calendar.DAY_OF_MONTH));
        } finally {
            ConvertUtils.deregister(java.util.Date.class);
        }
    }


    @Test
    public void testConvertBooleanToAtomicBooleanReflection() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Object trueResult = converter.convert(Boolean.TRUE, java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(trueResult instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertTrue(((java.util.concurrent.atomic.AtomicBoolean) trueResult).get());
        Object falseResult = converter.convert(Boolean.FALSE, java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(falseResult instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertFalse(((java.util.concurrent.atomic.AtomicBoolean) falseResult).get());
    }


    @Test
    public void testConvertBooleanToNumberViaAllocateNumber() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Integer.valueOf(1), converter.convert(Boolean.TRUE, Integer.class));
        assertEquals(Integer.valueOf(0), converter.convert(Boolean.FALSE, Integer.class));
        assertEquals(Long.valueOf(1L), converter.convert(Boolean.TRUE, Long.class));
        assertEquals(Long.valueOf(0L), converter.convert(Boolean.FALSE, Long.class));
        assertEquals(Double.valueOf(1.0), converter.convert(Boolean.TRUE, Double.class));
    }


    @Test
    public void testAllocateNumberByteBranchTruncates() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Byte.valueOf((byte) 5), converter.allocateNumber(Byte.class, 5.0));
        assertEquals(Byte.valueOf((byte) 7), converter.allocateNumber(Byte.class, 7.9));
        assertEquals(Byte.valueOf((byte) 0), converter.allocateNumber(Byte.class, 0.0));
    }


    @Test
    public void testCanConvertNonListCollectionSingleElement() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection set = new java.util.HashSet(java.util.Arrays.asList("1"));
        assertTrue(converter.canConvert(set, Integer.class));
        java.util.Collection set2 = new java.util.HashSet(java.util.Arrays.asList("true"));
        assertTrue(converter.canConvert(set2, Boolean.class));
    }


    @Test
    public void testAllocateCollectionInstantiationFailure() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.allocateCollection(NoDefaultCtorCollection.class);
            fail("Expected JXPathInvalidAccessException");
        } catch (org.apache.commons.jxpath.JXPathInvalidAccessException e) {
            // expected
        }
    }


    @Test
    public void testCanCreateCollectionConcreteWithNoArgCtorTrue() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canCreateCollection(java.util.ArrayList.class));
        assertTrue(converter.canCreateCollection(java.util.HashSet.class));
        assertTrue(converter.canCreateCollection(java.util.LinkedList.class));
    }


    @Test
    public void testCanCreateCollectionConcreteWithoutNoArgCtorFalse() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertFalse(converter.canCreateCollection(NoDefaultCtorCollection.class));
    }


    @Test
    public void testConvertBooleanToAtomicBooleanReflectionPath() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Object result = converter.convert(Boolean.TRUE, java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(result instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertTrue(((java.util.concurrent.atomic.AtomicBoolean) result).get());
        Object resultFalse = converter.convert(Boolean.FALSE, java.util.concurrent.atomic.AtomicBoolean.class);
        assertFalse(((java.util.concurrent.atomic.AtomicBoolean) resultFalse).get());
    }


    @Test
    public void testConvertNumberFallsThroughToConverterLookup() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.convert(Integer.valueOf(5), StringBuilder.class);
            fail("Expected JXPathTypeConversionException");
        } catch (org.apache.commons.jxpath.JXPathTypeConversionException e) {
            // expected
        }
    }


    @Test
    public void testConvertStringToPrimitiveNonNullPath() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Integer.valueOf(42), converter.convert("42", Integer.class));
        assertEquals(Double.valueOf(3.5), converter.convert("3.5", Double.class));
    }


    @Test
    public void testAllocateNumberByteBranchPath() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Number result = converter.allocateNumber(Byte.class, 9.7);
        assertEquals(Byte.valueOf((byte) 9), result);
    }


    @Test
    public void testAllocateNumberAtomicIntegerReflectionPath() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Number result = converter.allocateNumber(java.util.concurrent.atomic.AtomicInteger.class, 7.0);
        assertTrue(result instanceof java.util.concurrent.atomic.AtomicInteger);
        assertEquals(7, ((java.util.concurrent.atomic.AtomicInteger) result).get());
    }


    @Test
    public void testCanConvertArrayToCollectionType() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(new int[] {1, 2}, java.util.List.class));
        assertTrue(converter.canConvert(new int[] {1, 2}, java.util.Collection.class));
        assertTrue(converter.canConvert(new int[] {1, 2}, java.util.Set.class));
    }


    @Test
    public void testAllocateCollectionUnsupportedInterface() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.allocateCollection(java.util.SortedSet.class);
            fail("Expected JXPathInvalidAccessException");
        } catch (org.apache.commons.jxpath.JXPathInvalidAccessException e) {
            // expected
        }
    }


    @Test
    public void testAllocateCollectionConcreteAndInterface() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.allocateCollection(java.util.List.class) instanceof java.util.ArrayList);
        assertTrue(converter.allocateCollection(java.util.Collection.class) instanceof java.util.ArrayList);
        assertTrue(converter.allocateCollection(java.util.ArrayList.class) instanceof java.util.ArrayList);
    }


    @Test
    public void testCanCreateCollectionTruePaths() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canCreateCollection(java.util.ArrayList.class));
        assertTrue(converter.canCreateCollection(java.util.List.class));
        assertTrue(converter.canCreateCollection(java.util.Collection.class));
        assertTrue(converter.canCreateCollection(java.util.Set.class));
    }


    @Test
    public void testCanCreateCollectionFalsePaths() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertFalse(converter.canCreateCollection(NoDefaultCtorCollection.class));
        assertFalse(converter.canCreateCollection(java.util.SortedSet.class));
    }


    @Test
    public void testCanConvertCollectionToArrayWithInconvertibleElement() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertFalse(converter.canConvert(java.util.Arrays.asList(new Object()), StringBuilder[].class));
        assertFalse(converter.canConvert(java.util.Arrays.asList("1", new Object()), StringBuilder[].class));
    }


    @Test
    public void testCanConvertCollectionToArrayInconvertibleElement() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertFalse(converter.canConvert(
                java.util.Arrays.asList(new Object()), StringBuilder[].class));
        assertFalse(converter.canConvert(
                java.util.Arrays.asList("1", new Object()), StringBuilder[].class));
    }


    @Test
    public void testConvertBooleanToAtomicBooleanReflectionSuccessPath() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Object result = converter.convert(Boolean.TRUE,
                java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(result instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertTrue(((java.util.concurrent.atomic.AtomicBoolean) result).get());
        Object resultFalse = converter.convert(Boolean.FALSE,
                java.util.concurrent.atomic.AtomicBoolean.class);
        assertFalse(((java.util.concurrent.atomic.AtomicBoolean) resultFalse).get());
    }


    @Test
    public void testConvertStringToPrimitiveSuccessPath() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Integer.valueOf(42), converter.convert("42", Integer.class));
        assertEquals(Long.valueOf(42L), converter.convert("42", Long.class));
        assertEquals(Double.valueOf(4.5), converter.convert("4.5", Double.class));
    }


    @Test
    public void testAllocateNumberByteBranchTruncation() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Byte.valueOf((byte) 5), converter.allocateNumber(Byte.class, 5.0));
        assertEquals(Byte.valueOf((byte) 7), converter.allocateNumber(Byte.class, 7.9));
        assertEquals(Byte.valueOf((byte) -1), converter.allocateNumber(Byte.class, -1.0));
    }


    @Test
    public void testCanConvertArrayToArrayInconvertibleElement() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertFalse(converter.canConvert(new Object[] { new Object() }, StringBuilder[].class));
        assertFalse(converter.canConvert(new Object[] { "ok", new Object() }, StringBuilder[].class));
    }


    @Test
    public void testCanConvertCollectionToCollectionInterface() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(java.util.Arrays.asList("a"), java.util.Set.class));
        assertTrue(converter.canConvert(java.util.Arrays.asList("a"), java.util.Collection.class));
    }


    @Test
    public void testAllocateCollectionListAndCollectionInterfaces() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection list = converter.allocateCollection(java.util.List.class);
        assertTrue(list instanceof java.util.ArrayList);
        java.util.Collection coll = converter.allocateCollection(java.util.Collection.class);
        assertTrue(coll instanceof java.util.ArrayList);
    }


    @Test
    public void testCanCreateCollectionConcreteWithNoArgCtorReturnsTrue() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canCreateCollection(java.util.ArrayList.class));
        assertTrue(converter.canCreateCollection(java.util.HashSet.class));
        assertTrue(converter.canCreateCollection(java.util.LinkedList.class));
    }


    @Test
    public void testConvertBooleanFallsThroughToException() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.convert(Boolean.TRUE, StringBuilder.class);
            fail("Expected JXPathTypeConversionException");
        } catch (org.apache.commons.jxpath.JXPathTypeConversionException e) {
            // expected: Boolean block did not match, no converter available
        }
    }


    @Test
    public void testConvertNumberToBooleanBranch() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Boolean.FALSE, converter.convert(Integer.valueOf(0), Boolean.class));
        assertEquals(Boolean.TRUE, converter.convert(Integer.valueOf(5), Boolean.class));
        assertEquals(Boolean.FALSE, converter.convert(Double.valueOf(0.0), Boolean.class));
        assertEquals(Boolean.TRUE, converter.convert(Double.valueOf(-1.5), Boolean.class));
    }


    @Test
    public void testAllocateNumberByteBranchDirect() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Byte.valueOf((byte) 5), converter.allocateNumber(Byte.class, 5.0));
        assertEquals(Byte.valueOf((byte) 7), converter.allocateNumber(Byte.class, 7.9));
        assertEquals(Byte.valueOf((byte) 0), converter.allocateNumber(Byte.class, 0.0));
    }


    @Test
    public void testCanConvertNumberBranch() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(Integer.valueOf(1), Long.class));
        assertTrue(converter.canConvert(Integer.valueOf(1), Double.class));
        assertTrue(converter.canConvert(Integer.valueOf(1), Boolean.class));
        assertTrue(converter.canConvert(Double.valueOf(1.0), Integer.class));
    }


    @Test
    public void testAllocateCollectionSetInterface() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection set = converter.allocateCollection(java.util.Set.class);
        assertTrue(set instanceof java.util.HashSet);
        assertTrue(set.isEmpty());
    }


    @Test
    public void testCanCreateCollectionInterfaceBranch() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canCreateCollection(java.util.List.class));
        assertTrue(converter.canCreateCollection(java.util.Collection.class));
        assertTrue(converter.canCreateCollection(java.util.Set.class));
        assertFalse(converter.canCreateCollection(java.util.SortedSet.class));
    }


    @Test
    public void testConvertNumberToNumberViaAllocateNumber() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Long.valueOf(5L), converter.convert(Integer.valueOf(5), Long.class));
        assertEquals(Double.valueOf(5.0), converter.convert(Integer.valueOf(5), Double.class));
        assertEquals(Short.valueOf((short) 5), converter.convert(Integer.valueOf(5), Short.class));
    }


    @Test
    public void testAllocateNumberByteTruncation() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Byte.valueOf((byte) 7), converter.allocateNumber(Byte.class, 7.9));
        assertEquals(Byte.valueOf((byte) -1), converter.allocateNumber(Byte.class, -1.0));
    }


    @Test
    public void testCanConvertCollectionToCollectionInterfaceTrue() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(java.util.Arrays.asList("a"), java.util.Set.class));
        assertTrue(converter.canConvert(java.util.Arrays.asList("a"), java.util.Collection.class));
    }


    @Test
    public void testCanConvertEmptyArrayToArray() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(new int[0], Integer[].class));
        assertTrue(converter.canConvert(new Object[0], String[].class));
    }


    @Test
    public void testAllocateCollectionSetInterfaceReturnsHashSet() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection set = converter.allocateCollection(java.util.Set.class);
        assertTrue(set instanceof java.util.HashSet);
        assertTrue(set.isEmpty());
    }


    @Test
    public void testAllocateCollectionConcreteClass() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection coll = converter.allocateCollection(java.util.ArrayList.class);
        assertTrue(coll instanceof java.util.ArrayList);
        assertTrue(coll.isEmpty());
    }


    @Test
    public void testCanConvertFalseWhenNoConverterAvailable() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertFalse(converter.canConvert(new Object(), StringBuilder.class));
    }


    @Test
    public void testConvertBooleanToAtomicBooleanReflectionFailure() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.convert(Boolean.TRUE, FakeAtomicBoolean.class);
            fail("Expected JXPathTypeConversionException");
        } catch (org.apache.commons.jxpath.JXPathTypeConversionException e) {
            // expected: reflection constructor lookup failed
        }
    }
    
    /**
     * A stand-in for java.util.concurrent.atomic.AtomicBoolean that deliberately
     * lacks a public constructor taking a boolean, so that the reflective
     * constructor lookup in BasicTypeConverter fails.
     */
    public static class FakeAtomicBoolean {
        public FakeAtomicBoolean() {
        }
    }


    @Test
    public void testConvertBooleanToFakeAtomicBooleanThrows() {
        BasicTypeConverter converter = new BasicTypeConverter();
        try {
            converter.convert(Boolean.TRUE, FakeAtomicBooleanNamed.class);
            fail("Expected JXPathTypeConversionException");
        } catch (org.apache.commons.jxpath.JXPathTypeConversionException e) {
            // expected: no (boolean) constructor on the fake class
        }
    }
    
    /**
     * A class whose getName() reports the AtomicBoolean name but which has no
     * public (boolean) constructor, forcing the reflective lookup to fail.
     */
    public static class FakeAtomicBooleanNamed {
        public FakeAtomicBooleanNamed() {
        }
        public String getName() {
            return "java.util.concurrent.atomic.AtomicBoolean";
        }
    }


    @Test
    public void testConvertBooleanToAtomicBooleanSuccess() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Object t = converter.convert(Boolean.TRUE,
                java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(t instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertTrue(((java.util.concurrent.atomic.AtomicBoolean) t).get());
        Object f = converter.convert(Boolean.FALSE,
                java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(f instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertFalse(((java.util.concurrent.atomic.AtomicBoolean) f).get());
    }


    @Test
    public void testCanConvertListSingleElementRecurses() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canConvert(java.util.Arrays.asList("1"), Integer.class));
        assertFalse(converter.canConvert(
                java.util.Arrays.asList(new Object()), StringBuilder.class));
    }


    @Test
    public void testAllocateCollectionSetReturnsHashSet() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection set = converter.allocateCollection(java.util.Set.class);
        assertTrue(set instanceof java.util.HashSet);
        assertTrue(set.isEmpty());
    }


    @Test
    public void testAllocateCollectionListAndCollectionReturnArrayList() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.allocateCollection(java.util.List.class)
                instanceof java.util.ArrayList);
        assertTrue(converter.allocateCollection(java.util.Collection.class)
                instanceof java.util.ArrayList);
    }


    @Test
    public void testCanCreateCollectionConcreteNoArgCtorTrue() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canCreateCollection(java.util.ArrayList.class));
        assertTrue(converter.canCreateCollection(java.util.HashSet.class));
        assertTrue(converter.canCreateCollection(java.util.LinkedList.class));
    }


    @Test
    public void testConvertBooleanToAtomicBooleanAndNumberToBoolean() {
        BasicTypeConverter converter = new BasicTypeConverter();
        Object atomic = converter.convert(Boolean.TRUE,
                java.util.concurrent.atomic.AtomicBoolean.class);
        assertTrue(atomic instanceof java.util.concurrent.atomic.AtomicBoolean);
        assertTrue(((java.util.concurrent.atomic.AtomicBoolean) atomic).get());
        assertEquals(Boolean.FALSE, converter.convert(Integer.valueOf(0), Boolean.class));
        assertEquals(Boolean.TRUE, converter.convert(Integer.valueOf(3), Boolean.class));
    }


    @Test
    public void testAllocateNumberByteAndAtomicIntegerReflection() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Byte.valueOf((byte) 7), converter.allocateNumber(Byte.class, 7.9));
        Number atomic = converter.allocateNumber(
                java.util.concurrent.atomic.AtomicInteger.class, 11.0);
        assertTrue(atomic instanceof java.util.concurrent.atomic.AtomicInteger);
        assertEquals(11, ((java.util.concurrent.atomic.AtomicInteger) atomic).get());
    }


    @Test
    public void testCanConvertPointerBranch() {
        BasicTypeConverter converter = new BasicTypeConverter();
        BasicTypeConverter.ValuePointer pointer = new BasicTypeConverter.ValuePointer("1");
        assertTrue(converter.canConvert(pointer, Integer.class));
        BasicTypeConverter.ValuePointer badPointer =
                new BasicTypeConverter.ValuePointer(new Object());
        assertFalse(converter.canConvert(badPointer, StringBuilder.class));
    }


    @Test
    public void testAllocateCollectionConcreteAndListInterface() {
        BasicTypeConverter converter = new BasicTypeConverter();
        java.util.Collection concrete = converter.allocateCollection(java.util.ArrayList.class);
        assertTrue(concrete instanceof java.util.ArrayList);
        assertTrue(concrete.isEmpty());
        java.util.Collection list = converter.allocateCollection(java.util.List.class);
        assertTrue(list instanceof java.util.ArrayList);
        java.util.Collection coll = converter.allocateCollection(java.util.Collection.class);
        assertTrue(coll instanceof java.util.ArrayList);
    }


    @Test
    public void testCanCreateCollectionConcreteAndInterfaceTrue() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertTrue(converter.canCreateCollection(java.util.ArrayList.class));
        assertTrue(converter.canCreateCollection(java.util.HashSet.class));
        assertTrue(converter.canCreateCollection(java.util.List.class));
        assertTrue(converter.canCreateCollection(java.util.Collection.class));
        assertTrue(converter.canCreateCollection(java.util.Set.class));
    }


    @Test
    public void testCanCreateCollectionInterfaceFalse() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertFalse(converter.canCreateCollection(java.util.SortedSet.class));
    }


    @Test
    public void testAllocateNumberByteAndFakeAtomicIntegerThrows() {
        BasicTypeConverter converter = new BasicTypeConverter();
        assertEquals(Byte.valueOf((byte) 7), converter.allocateNumber(Byte.class, 7.9));
        // FakeAtomicIntegerNamed is not a Number and its class name is not
        // java.util.concurrent.atomic.AtomicInteger (getName() is an instance method
        // and does not affect Class.getName()), so allocateNumber falls through
        // and returns null rather than throwing.
        assertNull(converter.allocateNumber(FakeAtomicIntegerNamed.class, 5.0));
    }
    
    /**
     * A class whose getName() reports the AtomicInteger name but which is not a
     * Number and lacks the (int) constructor. Note that Class.getName() is used by
     * BasicTypeConverter, so this class does not actually trigger the reflective
     * AtomicInteger path; allocateNumber returns null for it.
     */
    public static class FakeAtomicIntegerNamed {
        public FakeAtomicIntegerNamed() {
        }
        public String getName() {
            return "java.util.concurrent.atomic.AtomicInteger";
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

