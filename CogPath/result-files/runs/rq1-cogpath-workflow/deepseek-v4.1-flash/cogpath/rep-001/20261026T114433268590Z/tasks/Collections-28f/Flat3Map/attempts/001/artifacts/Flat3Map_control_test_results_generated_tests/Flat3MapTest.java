package org.apache.commons.collections4.map;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class Flat3MapTest {


    @Test
    public void testFlatModeBasicOperations() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("a"));
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsValue("A"));
    
        assertNull(map.put("a", "A"));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals("A", map.get("a"));
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsValue("A"));
    
        assertNull(map.put("b", "B"));
        assertNull(map.put("c", "C"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    
        // update existing
        assertEquals("A", map.put("a", "A2"));
        assertEquals("A2", map.get("a"));
        assertEquals(3, map.size());
    
        // null key and null value
        assertNull(map.put(null, "NULLKEY"));
        assertEquals(4, map.size()); // now delegate mode
        assertEquals("NULLKEY", map.get(null));
        assertTrue(map.containsKey(null));
    
        // remove
        assertEquals("NULLKEY", map.remove(null));
        assertNull(map.get(null));
        assertEquals(3, map.size());
    }


    @Test
    public void testNullKeyAndNullValueFlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        assertNull(map.put(null, "V1"));
        assertEquals(1, map.size());
        assertEquals("V1", map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue("V1"));
    
        assertNull(map.put("k", null));
        assertEquals(2, map.size());
        assertNull(map.get("k"));
        assertTrue(map.containsKey("k"));
        assertTrue(map.containsValue(null));
    
        assertNull(map.put("k2", "V2"));
        assertEquals(3, map.size());
    
        // remove null key at position 1
        assertEquals("V1", map.remove(null));
        assertEquals(2, map.size());
        assertFalse(map.containsKey(null));
    
        // remove null value key
        assertNull(map.remove("k"));
        assertEquals(1, map.size());
        assertFalse(map.containsKey("k"));
    }


    @Test
    public void testRemoveAtVariousPositions() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
    
        // remove key3
        assertEquals("C", map.remove("c"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("c"));
    
        // remove key1 (shift key2 down)
        assertEquals("A", map.remove("a"));
        assertEquals(1, map.size());
        assertEquals("B", map.get("b"));
    
        // remove key1 at size 1
        assertEquals("B", map.remove("b"));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    
        // remove from empty
        assertNull(map.remove("x"));
    
        // remove non-existent from size 3
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
    
        // remove key2 at size 3 (shift key3 down)
        assertEquals("B", map.remove("b"));
        assertEquals(2, map.size());
        assertEquals("C", map.get("c"));
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testRemoveNullKeyAtVariousPositions() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N1");
        map.put("b", "B");
        map.put("c", "C");
    
        // remove null key at position 1 (shift key3 down)
        assertEquals("N1", map.remove(null));
        assertEquals(2, map.size());
        assertFalse(map.containsKey(null));
    
        // now size 2 with keys b, c
        map.put(null, "N2");
        assertEquals(3, map.size());
        // remove null key at position 3
        assertEquals("N2", map.remove(null));
        assertEquals(2, map.size());
    
        // size 2 with null key at position 1
        Flat3Map<String, String> map2 = new Flat3Map<String, String>();
        map2.put(null, "N");
        map2.put("x", "X");
        assertEquals("N", map2.remove(null));
        assertEquals(1, map2.size());
        assertEquals("X", map2.get("x"));
    
        // size 1 with null key
        Flat3Map<String, String> map3 = new Flat3Map<String, String>();
        map3.put(null, "N");
        assertEquals("N", map3.remove(null));
        assertEquals(0, map3.size());
    
        // size 3 null key at position 2 (shift key3 down)
        Flat3Map<String, String> map4 = new Flat3Map<String, String>();
        map4.put("a", "A");
        map4.put(null, "N");
        map4.put("c", "C");
        assertEquals("N", map4.remove(null));
        assertEquals(2, map4.size());
        assertEquals("C", map4.get("c"));
        assertEquals("A", map4.get("a"));
    }


    @Test
    public void testDelegateModeOperations() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertTrue(map.containsKey("d"));
        assertTrue(map.containsValue("D"));
    
        // update in delegate mode
        assertEquals("D", map.put("d", "D2"));
        assertEquals("D2", map.get("d"));
    
        // remove in delegate mode
        assertEquals("D2", map.remove("d"));
        assertEquals(3, map.size());
        assertFalse(map.containsKey("d"));
    
        // clear switches back to flat mode
        map.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertNull(map.get("a"));
    
        // after clear, flat mode again
        map.put("x", "X");
        assertEquals(1, map.size());
        assertEquals("X", map.get("x"));
    }


    @Test
    public void testPutAllVariants() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.putAll(new java.util.HashMap<String, String>());
        assertEquals(0, map.size());
    
        java.util.Map<String, String> small = new java.util.HashMap<String, String>();
        small.put("a", "A");
        small.put("b", "B");
        map.putAll(small);
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    
        java.util.Map<String, String> large = new java.util.HashMap<String, String>();
        large.put("c", "C");
        large.put("d", "D");
        large.put("e", "E");
        map.putAll(large);
        assertEquals(5, map.size());
        assertEquals("E", map.get("e"));
    
        // putAll in delegate mode
        java.util.Map<String, String> more = new java.util.HashMap<String, String>();
        more.put("f", "F");
        map.putAll(more);
        assertEquals(6, map.size());
        assertEquals("F", map.get("f"));
    }


    @Test
    public void testCopyConstructor() {
        java.util.Map<String, String> src = new java.util.HashMap<String, String>();
        src.put("a", "A");
        src.put("b", "B");
        Flat3Map<String, String> map = new Flat3Map<String, String>(src);
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    
        java.util.Map<String, String> src2 = new java.util.HashMap<String, String>();
        src2.put("a", "A");
        src2.put("b", "B");
        src2.put("c", "C");
        src2.put("d", "D");
        Flat3Map<String, String> map2 = new Flat3Map<String, String>(src2);
        assertEquals(4, map2.size());
        assertEquals("D", map2.get("d"));
    }


    @Test
    public void testMapIteratorDelegateAndEmpty() {
        Flat3Map<String, String> empty = new Flat3Map<String, String>();
        org.apache.commons.collections4.MapIterator<String, String> it = empty.mapIterator();
        assertFalse(it.hasNext());
    
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        org.apache.commons.collections4.MapIterator<String, String> dit = map.mapIterator();
        assertTrue(dit.hasNext());
        int count = 0;
        while (dit.hasNext()) {
            dit.next();
            count++;
        }
        assertEquals(4, count);
    }


    @Test
    public void testEntrySetDelegateMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        java.util.Set<java.util.Map.Entry<String, String>> es = map.entrySet();
        assertEquals(4, es.size());
        java.util.Iterator<java.util.Map.Entry<String, String>> it = es.iterator();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals(4, count);
    }


    @Test
    public void testMapIteratorFlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        org.apache.commons.collections4.MapIterator<String, String> it = map.mapIterator();
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected
        }
    
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        org.apache.commons.collections4.ResettableIterator<String> rit =
                (org.apache.commons.collections4.ResettableIterator<String>) map.mapIterator();
        org.apache.commons.collections4.MapIterator<String, String> mit =
                (org.apache.commons.collections4.MapIterator<String, String>) rit;
        assertEquals("Iterator[]", mit.toString());
        assertTrue(mit.hasNext());
        assertEquals("a", mit.next());
        assertEquals("a", mit.getKey());
        assertEquals("A", mit.getValue());
        assertEquals("Iterator[a=A]", mit.toString());
        assertEquals("A", mit.setValue("A2"));
        assertEquals("A2", map.get("a"));
    
        assertEquals("b", mit.next());
        assertEquals("c", mit.next());
        assertFalse(mit.hasNext());
    
        // reset
        rit.reset();
        assertTrue(mit.hasNext());
        assertEquals("a", mit.next());
    
        // remove
        mit.remove();
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
    
        // remove without next
        try {
            mit.remove();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    
        // getKey/getValue/setValue without next
        try {
            mit.getKey();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
        try {
            mit.getValue();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
        try {
            mit.setValue("X");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }


    @Test
    public void testRemoveNullKeyAtPosition2Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put(null, "N");
        assertEquals(2, map.size());
        assertEquals("N", map.remove(null));
        assertEquals(1, map.size());
        assertFalse(map.containsKey(null));
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testRemoveNonExistentSize2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutExistingKey2Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(3, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutExistingKey2Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(2, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetNullKeyAtPosition2Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put(null, "N");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("N", map.get(null));
    }


    @Test
    public void testContainsKeyNullAtPosition2Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put(null, "N");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey(null));
    }


    @Test
    public void testContainsValueNullAtPosition1Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", null);
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsValue(null));
    }


    @Test
    public void testContainsValueNullAtPosition2Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", null);
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsValue(null));
    }


    @Test
    public void testEqualsSize3MissingKey2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("x", "X");
        other.put("c", "C");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize3MissingKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("x", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testHashCodeSize2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringEmpty() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        assertEquals("{}", map.toString());
    }


    @Test
    public void testClearFlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        map.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertNull(map.get("a"));
        assertNull(map.get("b"));
    }


    @Test
    public void testClearDelegateMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        map.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertNull(map.get("a"));
        // back in flat mode
        map.put("x", "X");
        assertEquals(1, map.size());
        assertEquals("X", map.get("x"));
    }


    @Test
    public void testCloneDelegateMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        Flat3Map<String, String> cloned = map.clone();
        assertEquals(4, cloned.size());
        assertEquals("D", cloned.get("d"));
        cloned.put("e", "E");
        assertEquals(5, cloned.size());
        assertEquals(4, map.size());
        assertFalse(map.containsKey("e"));
    }


    @Test
    public void testCloneFlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        Flat3Map<String, String> cloned = map.clone();
        assertEquals(2, cloned.size());
        assertEquals("A", cloned.get("a"));
        cloned.put("c", "C");
        assertEquals(3, cloned.size());
        assertEquals(2, map.size());
        assertFalse(map.containsKey("c"));
    }


    @Test
    public void testEntrySetFlatModeView() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        java.util.Set<java.util.Map.Entry<String, String>> es = map.entrySet();
        assertEquals(2, es.size());
        java.util.Iterator<java.util.Map.Entry<String, String>> it = es.iterator();
        assertTrue(it.hasNext());
        java.util.Map.Entry<String, String> e = it.next();
        assertEquals("a", e.getKey());
        assertEquals("A", e.getValue());
        assertTrue(es.contains(new java.util.AbstractMap.SimpleEntry<String, String>("b", "B")));
    }


    @Test
    public void testEntrySetDelegateModeView() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        java.util.Set<java.util.Map.Entry<String, String>> es = map.entrySet();
        assertEquals(4, es.size());
        java.util.Iterator<java.util.Map.Entry<String, String>> it = es.iterator();
        int count = 0;
        while (it.hasNext()) {
            java.util.Map.Entry<String, String> e = it.next();
            assertNotNull(e.getKey());
            assertNotNull(e.getValue());
            count++;
        }
        assertEquals(4, count);
        assertTrue(es.contains(new java.util.AbstractMap.SimpleEntry<String, String>("a", "A")));
        assertTrue(es.contains(new java.util.AbstractMap.SimpleEntry<String, String>("d", "D")));
        assertFalse(es.contains(new java.util.AbstractMap.SimpleEntry<String, String>("x", "X")));
    }


    @Test
    public void testRemoveKey1Size3ShiftsKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("C", map.get("c"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutNullKeyUpdatesKey2Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put(null, "N");
        assertEquals(2, map.size());
        assertEquals("N", map.put(null, "N2"));
        assertEquals(2, map.size());
        assertEquals("N2", map.get(null));
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetNullKeyFallsThroughToKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("N", map.get(null));
    }


    @Test
    public void testGetKey1Size1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testContainsKeyKey2Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testContainsKeyNullAbsentSize3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertFalse(map.containsKey(null));
    }


    @Test
    public void testContainsValueValue2Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsValue("B"));
    }


    @Test
    public void testContainsValueValue1Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsValue("A"));
    }


    @Test
    public void testEqualsSize2MissingKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("b", "B");
        other.put("x", "X");
        assertEquals(2, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize2ValueMismatchKey2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "X");
        assertEquals(2, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize3WithNullValue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", null);
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ 0)
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testHashCodeInvalidSizeThrows() throws Exception {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        java.lang.reflect.Field sizeField = Flat3Map.class.getDeclaredField("size");
        sizeField.setAccessible(true);
        sizeField.setInt(map, 4);
        try {
            map.hashCode();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }


    @Test
    public void testToStringSize3Normal() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringInvalidSizeThrows() throws Exception {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        java.lang.reflect.Field sizeField = Flat3Map.class.getDeclaredField("size");
        sizeField.setAccessible(true);
        sizeField.setInt(map, 4);
        try {
            map.toString();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }


    @Test
    public void testKeySetFlatModeReturnsView() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        java.util.Set<String> ks = map.keySet();
        assertNotNull(ks);
        assertEquals(0, ks.size());
        map.put("a", "A");
        assertEquals(1, ks.size());
        assertTrue(ks.contains("a"));
    }


    @Test
    public void testValuesFlatModeReturnsView() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        java.util.Collection<String> vs = map.values();
        assertNotNull(vs);
        assertEquals(0, vs.size());
        map.put("a", "A");
        assertEquals(1, vs.size());
        assertTrue(vs.contains("A"));
    }


    @Test
    public void testValuesDelegateMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        java.util.Collection<String> vs = map.values();
        assertEquals(4, vs.size());
        assertTrue(vs.contains("D"));
    }


    @Test
    public void testSerializationDelegateMode() throws Exception {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(map);
        oos.close();
    
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        @SuppressWarnings("unchecked")
        Flat3Map<String, String> restored = (Flat3Map<String, String>) ois.readObject();
        ois.close();
    
        assertEquals(4, restored.size());
        assertEquals("A", restored.get("a"));
        assertEquals("D", restored.get("d"));
    }


    @Test
    public void testRemoveKey1Size3ShiftsKey3Down() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("C", map.get("c"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testRemoveNullKeySize1Key1NonNullReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertNull(map.remove(null));
        assertEquals(1, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testPutExistingKey3Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("C", map.put("c", "C2"));
        assertEquals(3, map.size());
        assertEquals("C2", map.get("c"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutNullKeyUpdatesKey1Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("N", map.put(null, "N2"));
        assertEquals(2, map.size());
        assertEquals("N2", map.get(null));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetKey1Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetMissingKeySize1ReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertNull(map.get("z"));
    }


    @Test
    public void testContainsKeyKey1Size2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testContainsKeyKey1Size1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testContainsValueNullAtValue3Size3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", null);
        assertEquals(3, map.size());
        assertTrue(map.containsValue(null));
    }


    @Test
    public void testContainsValueMismatchSize1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertFalse(map.containsValue("Z"));
    }


    @Test
    public void testEqualsSize1Matching() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }


    @Test
    public void testHashCodeSize3FlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testHashCodeDelegateMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        java.util.Map<String, String> ref = new java.util.HashMap<String, String>();
        ref.put("a", "A");
        ref.put("b", "B");
        ref.put("c", "C");
        ref.put("d", "D");
        assertEquals(ref.hashCode(), map.hashCode());
    }


    @Test
    public void testToStringSize3FlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize2FlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testKeySetDelegateMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        java.util.Set<String> ks = map.keySet();
        assertEquals(4, ks.size());
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains("d"));
    }


    @Test
    public void testReadObjectDelegateMode() throws Exception {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(map);
        oos.close();
    
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        @SuppressWarnings("unchecked")
        Flat3Map<String, String> restored = (Flat3Map<String, String>) ois.readObject();
        ois.close();
    
        assertEquals(4, restored.size());
        assertEquals("A", restored.get("a"));
        assertEquals("D", restored.get("d"));
        // delegate mode: adding a 5th entry should still work
        restored.put("e", "E");
        assertEquals(5, restored.size());
        assertEquals("E", restored.get("e"));
    }


    @Test
    public void testReadObjectFlatMode() throws Exception {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
    
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(map);
        oos.close();
    
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()));
        @SuppressWarnings("unchecked")
        Flat3Map<String, String> restored = (Flat3Map<String, String>) ois.readObject();
        ois.close();
    
        assertEquals(2, restored.size());
        assertEquals("A", restored.get("a"));
        assertEquals("B", restored.get("b"));
        // flat mode: adding a 3rd entry should still work
        restored.put("c", "C");
        assertEquals(3, restored.size());
        assertEquals("C", restored.get("c"));
    }


    @Test
    public void testRemoveSize3NoMatchReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveSize2MatchingKey2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("B", map.remove("b"));
        assertEquals(1, map.size());
        assertFalse(map.containsKey("b"));
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testPutSize2MatchingKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize3NewKeyConvertsToDelegate() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.put("d", "D"));
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testGetSize2MatchingKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetNullKeySize2Key2Null() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put(null, "N");
        assertEquals(2, map.size());
        assertEquals("N", map.get(null));
    }


    @Test
    public void testContainsKeySize2MatchingKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testContainsKeyNullSize2Key2Null() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put(null, "N");
        assertEquals(2, map.size());
        assertTrue(map.containsKey(null));
    }


    @Test
    public void testContainsValueNullSize2Value1Null() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", null);
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsValue(null));
    }


    @Test
    public void testContainsValueNullEmptyReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        assertEquals(0, map.size());
        assertFalse(map.containsValue(null));
    }


    @Test
    public void testEqualsSize3ValueMismatchKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize3Sum() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testHashCodeEmptyReturnsZero() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        assertEquals(0, map.size());
        assertEquals(0, map.hashCode());
    }


    @Test
    public void testToStringSize3ReverseOrder() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringDelegateMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        String s = map.toString();
        assertNotNull(s);
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("a=A"));
        assertTrue(s.contains("d=D"));
    }


    @Test
    public void testRemoveSize3Key1MatchShiftsKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveSize3Key2MatchShiftsKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.remove("b"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutSize2Key1MatchReturnsOld() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize1Key1MatchReturnsOld() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(1, map.size());
        assertEquals("A2", map.get("a"));
    }


    @Test
    public void testGetSize2Key1Match() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetNullKeyAbsentReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.get(null));
    }


    @Test
    public void testContainsKeySize3Key2Match() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testContainsKeySize3NoMatch() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertFalse(map.containsKey("zzz"));
    }


    @Test
    public void testContainsValueNullSize1NonNullValue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertFalse(map.containsValue(null));
    }


    @Test
    public void testEqualsSize1ValueMismatch() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "X");
        assertEquals(1, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsNonMapObject() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertFalse(map.equals("not a map"));
        assertFalse(map.equals(null));
    }


    @Test
    public void testHashCodeSize3SumAll() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testHashCodeSize1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testToStringSize3Reverse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testRemoveSize3NoMatchReturnsNullAndKeepsState() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveNullKeyAtSlot2Size3ShiftsKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put(null, "N");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("N", map.remove(null));
        assertEquals(2, map.size());
        assertFalse(map.containsKey(null));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutSize2MatchingKey1ReturnsOld() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize3NewKeyConvertsToDelegateReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.put("d", "D"));
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testGetSize2MatchingKey1ReturnsValue1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetNullKeySize1Key1NonNullReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertNull(map.get(null));
    }


    @Test
    public void testContainsKeySize3MatchingKey2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testContainsKeyNullSize1Key1Null() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
    }


    @Test
    public void testContainsValueSize3MatchingValue3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsValue("C"));
    }


    @Test
    public void testEqualsSize3Key3MatchesKey2Missing() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("c", "C");
        other.put("x", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize3AllMatchReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "C");
        assertEquals(3, other.size());
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }


    @Test
    public void testHashCodeSize3SumOfEntries() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testHashCodeSize2SumOfEntries() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize3ReverseInsertionOrder() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize2ReverseInsertionOrder() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testRemoveSize3Key1MatchShiftsKey3ToKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("C", map.get("c"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testRemoveSize3Key3MatchClearsKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("C", map.remove("c"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("c"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize2Key1MatchUpdatesValue1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize3NullKeyMatchesKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put(null, "N");
        assertEquals(3, map.size());
        assertEquals("N", map.put(null, "N2"));
        assertEquals(3, map.size());
        assertEquals("N2", map.get(null));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetSize2Key1MatchReturnsValue1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetSize2Key2MatchReturnsValue2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testContainsKeySize2Key2Match() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testEqualsSize1ValueMismatchReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "X");
        assertEquals(1, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsEmptyMapsReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        assertEquals(0, map.size());
        assertEquals(0, other.size());
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }


    @Test
    public void testHashCodeSize3AllNonNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize1SingleEntry() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testHashCodeSize1SingleEntry() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testKeySetFlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        java.util.Set<String> ks = map.keySet();
        assertEquals(0, ks.size());
        assertFalse(ks.iterator().hasNext());
    
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        ks = map.keySet();
        assertEquals(3, ks.size());
        assertTrue(ks.contains("a"));
        assertFalse(ks.contains("z"));
    
        java.util.Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    
        ks = map.keySet();
        assertTrue(ks.remove("b"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("b"));
        assertFalse(ks.remove("zzz"));
    
        ks.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }


    @Test
    public void testToStringSize3ReverseOrderFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testRemoveNullKeySize2ShiftsKey2ToKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("N", map.remove(null));
        assertEquals(1, map.size());
        assertFalse(map.containsKey(null));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize3Key3MatchReturnsOld() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("C", map.put("c", "C2"));
        assertEquals(3, map.size());
        assertEquals("C2", map.get("c"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetSize3Key2MatchReturnsValue2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetNullKeySize1Key1NullReturnsValue1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        assertEquals(1, map.size());
        assertEquals("N", map.get(null));
    }


    @Test
    public void testContainsKeySize3Key2MatchReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testContainsKeySize1NoMatchReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertFalse(map.containsKey("z"));
    }


    @Test
    public void testEqualsSize3Key2MissingReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("c", "C");
        other.put("x", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsDelegateModeReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        map.put("d", "D");
        assertEquals(4, map.size());
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "C");
        other.put("d", "D");
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }


    @Test
    public void testToStringSize3AllEntries() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize2AllEntries() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testRemoveSize3NonNullKeyNoMatchReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveNullKeySize3NoNullKeyReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove(null));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutSize3Key2MatchReturnsOldValue2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(3, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testGetSize3NonNullKeyNoMatchReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.get("zzz"));
    }


    @Test
    public void testContainsKeyNullSize1Key1NonNullReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertFalse(map.containsKey(null));
    }


    @Test
    public void testEqualsSize1MatchingReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        assertEquals(1, other.size());
        assertTrue(map.equals(other));
    }


    @Test
    public void testEqualsSameInstanceReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertTrue(map.equals(map));
    }


    @Test
    public void testHashCodeSize3SumsAllEntries() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize1SingleEntryFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testPutSize2Key1MatchReturnsOldValue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testHashCodeSize1SingleEntryFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testToStringSize3AllEntriesFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testHashCodeSize2SumOfEntriesFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testRemoveSize1MatchingKey1EmptiesMap() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey("a"));
        assertNull(map.get("a"));
    }


    @Test
    public void testPutSize2Key1MatchReturnsOldValue1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize2Key2MatchReturnsOldValue2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(2, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetSize2Key1MatchReturnsValue1Only() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetSize3Key3MatchReturnsValue3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testContainsKeySize2Key1MatchOnly() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testContainsKeyNullSize2Key1Null() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey(null));
    }


    @Test
    public void testEqualsSize1MatchingMapReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        assertEquals(1, other.size());
        assertTrue(map.equals(other));
    }


    @Test
    public void testEqualsSizeMismatchReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        assertEquals(2, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize3DropThrough() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testHashCodeSize2DropThrough() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize3DropThrough() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("{c=C,b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize1SingleEntryUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testHashCodeSize3SumOfEntriesFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode())
                     + ("c".hashCode() ^ "C".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testGetSize2Key1MatchReturnsValue1OnlyFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testRemoveSize3NonNullKeyNoMatchReturnsNullFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveSize3Key1MatchShiftsKey3IntoKey1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveSize1NonMatchingKeyReturnsNull() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(1, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testPutDefaultBranchConvertsToDelegate() throws Exception {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        // Force size to 3 while delegateMap is null to reach the default branch
        java.lang.reflect.Field sizeField = Flat3Map.class.getDeclaredField("size");
        sizeField.setAccessible(true);
        sizeField.setInt(map, 3);
        assertNull(map.put("d", "D"));
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testGetNullKeySize3Key3NullReturnsValue3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put(null, "N");
        assertEquals(3, map.size());
        assertEquals("N", map.get(null));
    }


    @Test
    public void testContainsKeySize2Key1MatchReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testContainsKeySize3Key3MatchReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("c"));
    }


    @Test
    public void testEqualsSize3Value3MismatchReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize2Key2MissingReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("x", "X");
        assertEquals(2, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize2SumsEntries() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize2ReverseOrder() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testContainsKeySize3Key2MatchReturnsTrueFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testEntrySetFlatMode() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        java.util.Set<java.util.Map.Entry<String, String>> es = map.entrySet();
        assertEquals(0, es.size());
        assertFalse(es.iterator().hasNext());
    
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        es = map.entrySet();
        assertEquals(3, es.size());
    
        java.util.Iterator<java.util.Map.Entry<String, String>> it = es.iterator();
        java.util.Map.Entry<String, String> e = it.next();
        assertEquals("a", e.getKey());
        assertEquals("A", e.getValue());
        assertEquals("a=A", e.toString());
        assertEquals("A", e.setValue("A2"));
        assertEquals("A2", map.get("a"));
        assertTrue(e.equals(new java.util.AbstractMap.SimpleEntry<String, String>("a", "A2")));
        assertFalse(e.equals("notAnEntry"));
        assertEquals("a".hashCode() ^ "A2".hashCode(), e.hashCode());
    
        // entrySet.remove (re-obtain view)
        es = map.entrySet();
        assertTrue(es.remove(new java.util.AbstractMap.SimpleEntry<String, String>("b", "B")));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("b"));
        assertFalse(es.remove("notAnEntry"));
    
        // clear
        es.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }


    @Test
    public void testContainsKeySize3Key2MatchFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testRemoveSize3NoMatchReturnsNullAndKeepsStateUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveNullKeySize3Key1NullShiftsKey3() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("N", map.remove(null));
        assertEquals(2, map.size());
        assertFalse(map.containsKey(null));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutSize1Key1MatchReturnsOldValue1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(1, map.size());
        assertEquals("A2", map.get("a"));
    }


    @Test
    public void testContainsKeyNullSize3Key3NullReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put(null, "N");
        assertEquals(3, map.size());
        assertTrue(map.containsKey(null));
    }


    @Test
    public void testEqualsSize1MissingKey1ReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("x", "X");
        assertEquals(1, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize1ReturnsHash1XorValue1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testToStringSize2RendersReverseOrder() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize1RendersSingleEntry() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testGetSize3Key2MatchReturnsValue2Fixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testHashCodeSize1SingleEntryXor() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testRemoveSize3NullKeyMatchesKey3Path() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put(null, "N");
        assertEquals(3, map.size());
        assertEquals("N", map.remove(null));
        assertEquals(2, map.size());
        assertFalse(map.containsKey(null));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize2Key1MatchReturnsOldValue1Path() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize3NewKeyConvertsToDelegatePath() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.put("d", "D"));
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testGetSize3Key2MatchReturnsValue2Path() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetSize1NullKeyMatchesKey1Path() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        assertEquals(1, map.size());
        assertEquals("N", map.get(null));
    }


    @Test
    public void testContainsKeySize3Key2MatchReturnsTruePath() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testContainsKeySize3NoMatchReturnsFalsePath() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertFalse(map.containsKey("zzz"));
    }


    @Test
    public void testEqualsSize3Value3MismatchReturnsFalsePath() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize2Key1MissingReturnsFalsePath() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("b", "B");
        other.put("x", "X");
        assertEquals(2, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize1Path() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testToStringSize2Path() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testRemoveSize3Key1MatchShiftsKey3IntoKey1Path() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
        // key3 was shifted into key1 slot, key2 remains in slot 2
        assertEquals("{b=B,c=C}", map.toString());
    }


    @Test
    public void testGetNullKeySize1Key1NonNullReturnsNullFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertNull(map.get(null));
    }


    @Test
    public void testRemoveSize3NonNullKeyNoMatchReturnsNullUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveNullKeySize2BothNonNullReturnsNullUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertNull(map.remove(null));
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize2Key1MatchReturnsOldUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize3NewKeyConvertsToDelegateUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.put("d", "D"));
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testGetSize2Key1MatchReturnsValue1Unique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetSize1Key1MatchReturnsValue1Unique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testContainsKeySize3Key2MatchReturnsTrueUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void testContainsKeySize1NoMatchReturnsFalseUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertFalse(map.containsKey("z"));
    }


    @Test
    public void testEqualsSize3Value3MismatchReturnsFalseUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize3AllMatchReturnsTrueUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "C");
        assertEquals(3, other.size());
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }


    @Test
    public void testHashCodeSize2SumUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize2ReverseOrderUnique() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize1SingleEntryUniqueRenamed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testRemoveSize3NonNullKeyNoMatchReturnsNullCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveEmptyMapReturnsNullCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        assertEquals(0, map.size());
        assertNull(map.remove("x"));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }


    @Test
    public void testPutSize3Key2MatchReturnsOldCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(3, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutDefaultBranchConvertsToDelegateCov() throws Exception {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.lang.reflect.Field sizeField = Flat3Map.class.getDeclaredField("size");
        sizeField.setAccessible(true);
        sizeField.setInt(map, 3);
        assertNull(map.put("d", "D"));
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testGetSize3Key2MatchReturnsValue2Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetSize1NoMatchReturnsNullCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertNull(map.get("z"));
    }


    @Test
    public void testContainsKeySize2Key1MatchReturnsTrueCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testContainsKeyNullSize1Key1NonNullReturnsFalseCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertFalse(map.containsKey(null));
    }


    @Test
    public void testEqualsSize2ValueMismatchKey2Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "X");
        assertEquals(2, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize1Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testToStringSize2Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize1Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testPutSize3Key2MatchReturnsOldValue2Fixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(3, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testRemoveSize3Key1MatchShiftsKey3IntoKey1Slot() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
        assertEquals("{b=B,c=C}", map.toString());
    }


    @Test
    public void testRemoveSize2Key1MatchShiftsKey2IntoKey1Slot() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(1, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("B", map.get("b"));
        assertEquals("{b=B}", map.toString());
    }


    @Test
    public void testPutSize2Key1MatchUpdatesValue1ReturnsOld() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testPutSize1Key1MatchUpdatesValue1ReturnsOld() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(1, map.size());
        assertEquals("A2", map.get("a"));
    }


    @Test
    public void testContainsKeyNullSize2Key1NullReturnsTrue() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey(null));
    }


    @Test
    public void testEqualsSize1Key1MissingReturnsFalse() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("x", "X");
        assertEquals(1, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize2SumsBothEntries() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testPutSize2Key1MatchUpdatesValue1Fixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.put("a", "A2"));
        assertEquals(2, map.size());
        assertEquals("A2", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetSize2Key1MatchReturnsValue1Fixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetSize2Key2MatchReturnsValue2Fixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testHashCodeSize1ReturnsHash1XorValue1Renamed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }


    @Test
    public void testToStringSize1RendersSingleEntryFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testEqualsSize3Value3MismatchReturnsFalseUniqueFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("c", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize3Key2MissingReturnsFalseRenamed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("c", "C");
        other.put("x", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testToStringSize2RendersReverseOrderFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testRemoveSize3Key1MatchShiftsKey3IntoKey1SlotCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
        assertEquals("{b=B,c=C}", map.toString());
    }


    @Test
    public void testRemoveNullKeySize1Key1NullEmptiesMapCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put(null, "N");
        assertEquals(1, map.size());
        assertEquals("N", map.remove(null));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertNull(map.get(null));
    }


    @Test
    public void testPutSize3Key2MatchUpdatesValue2Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(3, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutSize3Key3MatchUpdatesValue3Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("C", map.put("c", "C2"));
        assertEquals(3, map.size());
        assertEquals("C2", map.get("c"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetSize2Key1MatchReturnsValue1Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetSize3Key3MatchReturnsValue3Cov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testContainsKeySize1Key1MatchReturnsTrueCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testEqualsSize1ValueMismatchReturnsFalseCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "X");
        assertEquals(1, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize2Key2MissingReturnsFalseCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("x", "X");
        assertEquals(2, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize2SumsBothEntriesCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize2RendersReverseOrderCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("{b=B,a=A}", map.toString());
    }


    @Test
    public void testToStringSize1RendersSingleEntryCov() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void testRemoveSize3NonNullKeyNoMatchReturnsNullUniqueFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testContainsKeySize2Key1MatchReturnsTrueCovFixed() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testRemoveSize3Key1MatchShiftsKey3IntoKey1SlotCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("A", map.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
        assertEquals("{b=B,c=C}", map.toString());
    }


    @Test
    public void testRemoveNullKeySize3NoNullKeyReturnsNullCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove(null));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutSize3Key2MatchReturnsOldValue2Cov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(3, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void testPutSize2Key2MatchReturnsOldValue2Cov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(2, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
    }


    @Test
    public void testGetSize3Key2MatchReturnsValue2Cov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void testGetSize3NoMatchReturnsNullCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.get("zzz"));
    }


    @Test
    public void testContainsKeySize2Key1MatchReturnsTrueCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void testContainsKeySize3Key3MatchReturnsTrueCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("c"));
    }


    @Test
    public void testEqualsSize3Key2MissingReturnsFalseCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("c", "C");
        other.put("x", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testEqualsSize3Key3MissingReturnsFalseCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        other.put("b", "B");
        other.put("x", "X");
        assertEquals(3, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void testHashCodeSize2DropThroughCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void testToStringSize1SingleEntryCov2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("{a=A}", map.toString());
    }


    @Test
    public void cov_removeSize3NonNullKeyNoMatch() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void cov_removeSize1NonNullKeyNoMatch() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertNull(map.remove("zzz"));
        assertEquals(1, map.size());
        assertEquals("A", map.get("a"));
    }


    @Test
    public void cov_putSize3Key2MatchReturnsOld() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.put("b", "B2"));
        assertEquals(3, map.size());
        assertEquals("B2", map.get("b"));
        assertEquals("A", map.get("a"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void cov_putSize3NewKeyConvertsToDelegate() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertNull(map.put("d", "D"));
        assertEquals(4, map.size());
        assertEquals("D", map.get("d"));
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("C", map.get("c"));
    }


    @Test
    public void cov_getSize3Key2Match() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals(3, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void cov_getSize2Key2Match() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertEquals("B", map.get("b"));
    }


    @Test
    public void cov_containsKeySize2Key1Match() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
    }


    @Test
    public void cov_containsKeySize2Key2Match() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("b"));
    }


    @Test
    public void cov_equalsSize1Matching() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("a", "A");
        assertEquals(1, other.size());
        assertTrue(map.equals(other));
    }


    @Test
    public void cov_equalsSize1MissingKey() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        java.util.Map<String, String> other = new java.util.HashMap<String, String>();
        other.put("x", "X");
        assertEquals(1, other.size());
        assertFalse(map.equals(other));
    }


    @Test
    public void cov_hashCodeSize2() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        map.put("b", "B");
        assertEquals(2, map.size());
        int expected = ("a".hashCode() ^ "A".hashCode())
                     + ("b".hashCode() ^ "B".hashCode());
        assertEquals(expected, map.hashCode());
    }


    @Test
    public void cov_hashCodeSize1() {
        Flat3Map<String, String> map = new Flat3Map<String, String>();
        map.put("a", "A");
        assertEquals(1, map.size());
        assertEquals("a".hashCode() ^ "A".hashCode(), map.hashCode());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

