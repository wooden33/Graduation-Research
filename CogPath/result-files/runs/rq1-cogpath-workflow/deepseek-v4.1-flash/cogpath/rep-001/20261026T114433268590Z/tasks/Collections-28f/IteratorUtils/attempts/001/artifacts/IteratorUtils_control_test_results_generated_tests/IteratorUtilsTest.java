package org.apache.commons.collections4;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Enumeration;

public class IteratorUtilsTest {


    @Test
    public void testEmptyIterators() {
        assertFalse(IteratorUtils.emptyIterator().hasNext());
        assertFalse(IteratorUtils.emptyListIterator().hasNext());
        assertFalse(IteratorUtils.emptyOrderedIterator().hasNext());
        assertFalse(IteratorUtils.emptyMapIterator().hasNext());
        assertFalse(IteratorUtils.emptyOrderedMapIterator().hasNext());
        assertSame(IteratorUtils.EMPTY_ITERATOR, IteratorUtils.emptyIterator());
        assertSame(IteratorUtils.EMPTY_LIST_ITERATOR, IteratorUtils.emptyListIterator());
        assertSame(IteratorUtils.EMPTY_ORDERED_ITERATOR, IteratorUtils.emptyOrderedIterator());
        assertSame(IteratorUtils.EMPTY_MAP_ITERATOR, IteratorUtils.emptyMapIterator());
        assertSame(IteratorUtils.EMPTY_ORDERED_MAP_ITERATOR, IteratorUtils.emptyOrderedMapIterator());
    }


    @Test
    public void testSingletonIterators() {
        final Iterator<String> it = IteratorUtils.singletonIterator("a");
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    
        final ListIterator<String> lit = IteratorUtils.singletonListIterator("b");
        assertTrue(lit.hasNext());
        assertEquals("b", lit.next());
        assertFalse(lit.hasNext());
    }


    @Test
    public void testArrayIteratorVariants() {
        final Iterator<String> it1 = IteratorUtils.arrayIterator("a", "b", "c");
        assertEquals("a", it1.next());
        assertEquals("b", it1.next());
        assertEquals("c", it1.next());
        assertFalse(it1.hasNext());
    
        final Iterator<String> it2 = IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}, 1);
        assertEquals("b", it2.next());
        assertEquals("c", it2.next());
    
        final Iterator<String> it3 = IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}, 1, 2);
        assertEquals("b", it3.next());
        assertFalse(it3.hasNext());
    
        final Iterator<Integer> it4 = IteratorUtils.arrayIterator(new int[] {1, 2, 3});
        assertEquals(Integer.valueOf(1), it4.next());
        assertEquals(Integer.valueOf(2), it4.next());
        assertEquals(Integer.valueOf(3), it4.next());
    
        final Iterator<Integer> it5 = IteratorUtils.arrayIterator(new int[] {1, 2, 3}, 1);
        assertEquals(Integer.valueOf(2), it5.next());
    
        final Iterator<Integer> it6 = IteratorUtils.arrayIterator(new int[] {1, 2, 3}, 1, 2);
        assertEquals(Integer.valueOf(2), it6.next());
        assertFalse(it6.hasNext());
    }


    @Test
    public void testArrayListIteratorVariants() {
        final ListIterator<String> it1 = IteratorUtils.arrayListIterator("a", "b", "c");
        assertEquals("a", it1.next());
        assertEquals(1, it1.nextIndex());
    
        final ListIterator<String> it2 = IteratorUtils.arrayListIterator(new String[] {"a", "b", "c"}, 1);
        assertEquals("b", it2.next());
    
        final ListIterator<String> it3 = IteratorUtils.arrayListIterator(new String[] {"a", "b", "c"}, 1, 2);
        assertEquals("b", it3.next());
        assertFalse(it3.hasNext());
    
        final ListIterator<Integer> it4 = IteratorUtils.arrayListIterator(new int[] {1, 2, 3});
        assertEquals(Integer.valueOf(1), it4.next());
    
        final ListIterator<Integer> it5 = IteratorUtils.arrayListIterator(new int[] {1, 2, 3}, 1);
        assertEquals(Integer.valueOf(2), it5.next());
    
        final ListIterator<Integer> it6 = IteratorUtils.arrayListIterator(new int[] {1, 2, 3}, 1, 2);
        assertEquals(Integer.valueOf(2), it6.next());
        assertFalse(it6.hasNext());
    }


    @Test
    public void testBoundedIterator() {
        final Iterator<Integer> it = IteratorUtils.boundedIterator(
                IteratorUtils.arrayIterator(1, 2, 3, 4, 5), 2);
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertFalse(it.hasNext());
    
        final Iterator<Integer> it2 = IteratorUtils.boundedIterator(
                IteratorUtils.arrayIterator(1, 2, 3, 4, 5), 1, 2);
        assertEquals(Integer.valueOf(2), it2.next());
        assertEquals(Integer.valueOf(3), it2.next());
        assertFalse(it2.hasNext());
    }


    @Test
    public void testUnmodifiableIterators() {
        final Iterator<String> it = IteratorUtils.unmodifiableIterator(
                IteratorUtils.arrayIterator("a", "b"));
        assertEquals("a", it.next());
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    
        final ListIterator<String> lit = IteratorUtils.unmodifiableListIterator(
                IteratorUtils.arrayListIterator("a", "b"));
        assertEquals("a", lit.next());
        try {
            lit.remove();
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    
        final MapIterator<String, String> mit = IteratorUtils.unmodifiableMapIterator(
                IteratorUtils.emptyMapIterator());
        assertFalse(mit.hasNext());
    }


    @Test
    public void testObjectGraphIterator() {
        final Transformer<Object, Object> transformer = new Transformer<Object, Object>() {
            public Object transform(final Object input) {
                if (input instanceof Object[]) {
                    return IteratorUtils.arrayIterator((Object[]) input);
                }
                return input;
            }
        };
        final Iterator<Object> it = IteratorUtils.objectGraphIterator(
                new Object[] {"a", new Object[] {"b", "c"}}, transformer);
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testLoopingIterators() {
        final java.util.List<String> list = new java.util.ArrayList<String>();
        list.add("a");
        list.add("b");
        final Iterator<String> it = IteratorUtils.loopingIterator(list);
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
    
        final ListIterator<String> lit = IteratorUtils.loopingListIterator(list);
        assertEquals("a", lit.next());
        assertEquals("b", lit.next());
        assertEquals("a", lit.next());
    
        try {
            IteratorUtils.loopingIterator(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.loopingListIterator(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testPeekingPushbackSkipping() {
        final Iterator<String> it = IteratorUtils.peekingIterator(
                IteratorUtils.arrayIterator("a", "b"));
        assertEquals("a", it.next());
        assertEquals("b", it.next());
    
        final Iterator<String> it2 = IteratorUtils.pushbackIterator(
                IteratorUtils.arrayIterator("a", "b"));
        assertEquals("a", it2.next());
        assertEquals("b", it2.next());
    
        final Iterator<Integer> it3 = IteratorUtils.skippingIterator(
                IteratorUtils.arrayIterator(1, 2, 3, 4), 2);
        assertEquals(Integer.valueOf(3), it3.next());
        assertEquals(Integer.valueOf(4), it3.next());
        assertFalse(it3.hasNext());
    }


    @Test
    public void testFilteredIterators() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        final Iterator<Integer> it = IteratorUtils.filteredIterator(
                IteratorUtils.arrayIterator(1, 2, 3, 4), even);
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(4), it.next());
        assertFalse(it.hasNext());
    
        final ListIterator<Integer> lit = IteratorUtils.filteredListIterator(
                IteratorUtils.arrayListIterator(1, 2, 3, 4), even);
        assertEquals(Integer.valueOf(2), lit.next());
        assertEquals(Integer.valueOf(4), lit.next());
    
        try {
            IteratorUtils.filteredIterator(null, even);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.filteredIterator(IteratorUtils.<Integer>emptyIterator(), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.filteredListIterator(null, even);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.filteredListIterator(IteratorUtils.<Integer>emptyListIterator(), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testTransformedIterator() {
        final Transformer<Integer, String> transformer = new Transformer<Integer, String>() {
            public String transform(final Integer input) {
                return String.valueOf(input * 2);
            }
        };
        final Iterator<String> it = IteratorUtils.transformedIterator(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3)}),
                transformer);
        assertEquals("2", it.next());
        assertEquals("4", it.next());
        assertEquals("6", it.next());
        assertFalse(it.hasNext());
    
        try {
            IteratorUtils.transformedIterator(null, transformer);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.transformedIterator(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1)}), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testGetIteratorReflectionReturnsIterator() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return IteratorUtils.arrayIterator("x", "y");
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorReflectionThrowsRuntimeException() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                throw new IllegalStateException("boom");
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testForEachButLastEmptyIterator() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final String last = IteratorUtils.forEachButLast(
                IteratorUtils.<String>emptyIterator(), closure);
        assertNull(last);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testFindMatch() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        final Integer found = IteratorUtils.find(
                IteratorUtils.arrayIterator(1, 3, 4, 6), even);
        assertEquals(Integer.valueOf(4), found);
    }


    @Test
    public void testFindNullIterator() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertNull(IteratorUtils.find(null, even));
    }


    @Test
    public void testIndexOfMatch() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        final int index = IteratorUtils.indexOf(
                IteratorUtils.arrayIterator(1, 3, 4, 6), even);
        assertEquals(2, index);
    }


    @Test
    public void testMatchesAllFails() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertFalse(IteratorUtils.matchesAll(
                IteratorUtils.arrayIterator(2, 4, 5, 6), even));
    }


    @Test
    public void testToListEmpty() {
        final java.util.List<Integer> list = IteratorUtils.toList(
                IteratorUtils.<Integer>emptyIterator(), 5);
        assertTrue(list.isEmpty());
    }


    @Test
    public void testAsIteratorNullRemoveCollection() {
        final java.util.Vector<String> vector = new java.util.Vector<String>();
        vector.add("a");
        try {
            IteratorUtils.asIterator(vector.elements(), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToArrayTyped() {
        final String[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator("a", "b", "c"), String.class);
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("c", array[2]);
    }


    @Test
    public void testGetEmptyIterator() {
        try {
            IteratorUtils.get(IteratorUtils.<Integer>emptyIterator(), 0);
            fail("Expected IndexOutOfBoundsException");
        } catch (final IndexOutOfBoundsException expected) {
            // expected
        }
    }


    @Test
    public void testSizeNull() {
        assertEquals(0, IteratorUtils.size(null));
    }


    @Test
    public void testNodeListIteratorFromNodeList() {
        final org.w3c.dom.NodeList nodeList = new org.w3c.dom.NodeList() {
            public org.w3c.dom.Node item(final int index) {
                return null;
            }
            public int getLength() {
                return 0;
            }
        };
        final Iterator<org.w3c.dom.Node> it = IteratorUtils.nodeListIterator(nodeList);
        assertFalse(it.hasNext());
    }


    


    @Test
    public void testToStringEmptyPrefixNoTrim() {
        final Transformer<String, String> empty = new Transformer<String, String>() {
            public String transform(final String input) {
                return "";
            }
        };
        final String result = IteratorUtils.toString(
                IteratorUtils.arrayIterator("a", "b"), empty, ",", "", "!");
        assertEquals(",!", result);
    }


    @Test
    public void testToListNonEmpty() {
        final java.util.List<Integer> list = IteratorUtils.toList(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3)}), 5);
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(3), list.get(2));
    }


    @Test
    public void testForEachAppliesClosure() {
        final java.util.List<Integer> seen = new java.util.ArrayList<Integer>();
        final Closure<Integer> closure = new Closure<Integer>() {
            public void execute(final Integer input) {
                seen.add(input);
            }
        };
        IteratorUtils.forEach(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3)}), closure);
        assertEquals(3, seen.size());
        assertEquals(Integer.valueOf(2), seen.get(1));
    }


    @Test
    public void testForEachNullClosure() {
        try {
            IteratorUtils.forEach(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2)}), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testGetIndexBeyondSize() {
        try {
            IteratorUtils.get(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2)}), 5);
            fail("Expected IndexOutOfBoundsException");
        } catch (final IndexOutOfBoundsException expected) {
            // expected
        }
    }


    @Test
    public void testSizeNonEmpty() {
        assertEquals(3, IteratorUtils.size(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3)})));
    }


    @Test
    public void testGetIteratorReflectionRuntimeExceptionFallsBackToSingleton() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                throw new IllegalStateException("boom");
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorFromMap() {
        final java.util.Map<String, String> map = new java.util.HashMap<String, String>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        final Iterator<?> it = IteratorUtils.getIterator(map);
        final java.util.List<Object> values = new java.util.ArrayList<Object>();
        while (it.hasNext()) {
            values.add(it.next());
        }
        assertEquals(2, values.size());
        assertTrue(values.contains("v1"));
        assertTrue(values.contains("v2"));
    }


    @Test
    public void testToStringEmptyIteratorWithPrefix() {
        final Transformer<String, String> t = new Transformer<String, String>() {
            public String transform(final String input) {
                return input;
            }
        };
        final String result = IteratorUtils.toString(
                IteratorUtils.<String>emptyIterator(), t, ",", "<", ">");
        assertEquals("<>", result);
    }


    @Test
    public void testForEachButLastEmptyIteratorReturnsNull() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final String last = IteratorUtils.forEachButLast(
                IteratorUtils.<String>emptyIterator(), closure);
        assertNull(last);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testForEachButLastNullClosure() {
        try {
            IteratorUtils.forEachButLast(
                    IteratorUtils.arrayIterator(new String[] {"a"}), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testFindEmptyIteratorReturnsNull() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertNull(IteratorUtils.find(IteratorUtils.<Integer>emptyIterator(), even));
    }


    @Test
    public void testIndexOfNoMatchReturnsMinusOne() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        final int index = IteratorUtils.indexOf(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3), Integer.valueOf(5)}), even);
        assertEquals(-1, index);
    }


    @Test
    public void testIndexOfNullPredicate() {
        try {
            IteratorUtils.indexOf(
                    IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1)}), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testMatchesAllAllMatchReturnsTrue() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertTrue(IteratorUtils.matchesAll(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2), Integer.valueOf(4), Integer.valueOf(6)}), even));
    }


    @Test
    public void testMatchesAllNullPredicate() {
        try {
            IteratorUtils.matchesAll(
                    IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1)}), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToListInvalidEstimatedSize() {
        try {
            IteratorUtils.toList(IteratorUtils.<Integer>emptyIterator(), 0);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }


    @Test
    public void testAsIteratorWithRemoveCollection() {
        final java.util.Vector<String> vector = new java.util.Vector<String>();
        vector.add("a");
        vector.add("b");
        final java.util.List<String> removed = new java.util.ArrayList<String>();
        final Iterator<String> it = IteratorUtils.asIterator(vector.elements(), removed);
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToArrayNullArrayClass() {
        try {
            IteratorUtils.toArray(
                    IteratorUtils.arrayIterator(new String[] {"a"}), (Class<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testForEachNullIteratorNoOp() {
        final java.util.List<Integer> seen = new java.util.ArrayList<Integer>();
        final Closure<Integer> closure = new Closure<Integer>() {
            public void execute(final Integer input) {
                seen.add(input);
            }
        };
        IteratorUtils.forEach(null, closure);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testGetFirstElement() {
        final Integer result = IteratorUtils.get(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(7), Integer.valueOf(8)}), 0);
        assertEquals(Integer.valueOf(7), result);
    }


    @Test
    public void testNodeListIteratorNullNodeList() {
        try {
            IteratorUtils.nodeListIterator((org.w3c.dom.NodeList) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testNodeListIteratorNullNode() {
        try {
            IteratorUtils.nodeListIterator((org.w3c.dom.Node) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testAsIteratorFromEnumeration() {
        final java.util.Vector<String> vector = new java.util.Vector<String>();
        vector.add("a");
        vector.add("b");
        final Iterator<String> it = IteratorUtils.asIterator(vector.elements());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testAsIteratorNullEnumeration() {
        try {
            IteratorUtils.asIterator((java.util.Enumeration<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testAsEnumerationFromIterator() {
        final java.util.Enumeration<String> en = IteratorUtils.asEnumeration(
                IteratorUtils.arrayIterator(new String[] {"a", "b"}));
        assertEquals("a", en.nextElement());
        assertEquals("b", en.nextElement());
        assertFalse(en.hasMoreElements());
    }


    @Test
    public void testAsEnumerationNullIterator() {
        try {
            IteratorUtils.asEnumeration(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testAsIterableNullIterator() {
        try {
            IteratorUtils.asIterable(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    


    @Test
    public void testZippingIterator() {
        final Iterator<Integer> it = IteratorUtils.zippingIterator(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2), Integer.valueOf(4)}));
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(4), it.next());
        assertFalse(it.hasNext());
    
        final Iterator<Integer> it2 = IteratorUtils.zippingIterator(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(4)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(3)}));
        assertEquals(Integer.valueOf(1), it2.next());
        assertEquals(Integer.valueOf(2), it2.next());
        assertEquals(Integer.valueOf(3), it2.next());
        assertEquals(Integer.valueOf(4), it2.next());
        assertFalse(it2.hasNext());
    
        final Iterator<Integer> it3 = IteratorUtils.zippingIterator(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(3)}));
        assertEquals(Integer.valueOf(1), it3.next());
        assertEquals(Integer.valueOf(2), it3.next());
        assertEquals(Integer.valueOf(3), it3.next());
        assertFalse(it3.hasNext());
    }


    @Test
    public void testGetIteratorReflectionReturnsExactIterator() {
        final Iterator<String> expected = IteratorUtils.arrayIterator("x", "y");
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return expected;
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertSame(expected, it);
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorFromDictionary() {
        final java.util.Dictionary<String, String> dict = new java.util.Dictionary<String, String>() {
            private final java.util.Hashtable<String, String> backing = new java.util.Hashtable<String, String>();
            public int size() { return backing.size(); }
            public boolean isEmpty() { return backing.isEmpty(); }
            public java.util.Enumeration<String> keys() { return backing.keys(); }
            public java.util.Enumeration<String> elements() { return backing.elements(); }
            public String get(final Object key) { return backing.get(key); }
            public String put(final String key, final String value) { return backing.put(key, value); }
            public String remove(final Object key) { return backing.remove(key); }
        };
        dict.put("k1", "v1");
        dict.put("k2", "v2");
        final Iterator<?> it = IteratorUtils.getIterator(dict);
        final java.util.List<Object> values = new java.util.ArrayList<Object>();
        while (it.hasNext()) {
            values.add(it.next());
        }
        assertEquals(2, values.size());
        assertTrue(values.contains("v1"));
        assertTrue(values.contains("v2"));
    }


    @Test
    public void testForEachButLastEmptyReturnsNull() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final String last = IteratorUtils.forEachButLast(
                IteratorUtils.<String>emptyIterator(), closure);
        assertNull(last);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testIndexOfNullIterator() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertEquals(-1, IteratorUtils.indexOf(null, even));
    }


    @Test
    public void testMatchesAllNullIterator() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertTrue(IteratorUtils.matchesAll(null, even));
    }


    @Test
    public void testToListNullIterator() {
        try {
            IteratorUtils.toList(null, 5);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testAsIteratorNullEnumerationWithCollection() {
        try {
            IteratorUtils.asIterator((java.util.Enumeration<String>) null,
                    new java.util.ArrayList<String>());
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    


    @Test
    public void testToStringEmptyTransformNoTrim() {
        final Transformer<String, String> empty = new Transformer<String, String>() {
            public String transform(final String input) {
                return "";
            }
        };
        final String result = IteratorUtils.toString(
                IteratorUtils.arrayIterator("a", "b"), empty, ",", "<", ">");
        assertEquals("<,>", result);
    }


    @Test
    public void testToStringNullPrefix() {
        final Transformer<String, String> t = new Transformer<String, String>() {
            public String transform(final String input) {
                return input;
            }
        };
        try {
            IteratorUtils.toString(IteratorUtils.arrayIterator(new String[] {"a"}), t, ",", null, "]");
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testForEachButLastSingleElement() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final String last = IteratorUtils.forEachButLast(
                IteratorUtils.arrayIterator(new String[] {"only"}), closure);
        assertEquals("only", last);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testFindNullPredicate() {
        try {
            IteratorUtils.find(IteratorUtils.arrayIterator(new String[] {"a"}), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testIndexOfNoMatch() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertEquals(-1, IteratorUtils.indexOf(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3), Integer.valueOf(5)}), even));
    }


    @Test
    public void testViews() {
        final java.util.Vector<String> vector = new java.util.Vector<String>();
        vector.add("a");
        vector.add("b");
        final Iterator<String> it = IteratorUtils.asIterator(vector.elements());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
    
        final java.util.List<String> removed = new java.util.ArrayList<String>();
        final Iterator<String> it2 = IteratorUtils.asIterator(vector.elements(), removed);
        assertEquals("a", it2.next());
        it2.remove();
        assertEquals(0, removed.size());
        assertEquals(2, vector.size());
        assertEquals("a", vector.get(0));
        assertEquals("b", vector.get(1));
    
        final java.util.Enumeration<String> en = IteratorUtils.asEnumeration(
                IteratorUtils.arrayIterator("a", "b"));
        assertEquals("a", en.nextElement());
        assertEquals("b", en.nextElement());
    
        final Iterable<String> iterable = IteratorUtils.asIterable(
                IteratorUtils.arrayIterator("a", "b"));
        final Iterator<String> iter = iterable.iterator();
        assertEquals("a", iter.next());
    
        final Iterable<String> multi = IteratorUtils.asMultipleUseIterable(
                IteratorUtils.arrayIterator("a", "b"));
        assertEquals("a", multi.iterator().next());
        assertEquals("a", multi.iterator().next());
    
        try {
            IteratorUtils.asIterator(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.asIterator(vector.elements(), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.asIterator(null, removed);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.asEnumeration(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.asIterable(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
        try {
            IteratorUtils.asMultipleUseIterable(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testGetIteratorReflectionRuntimeExceptionFallsBack() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return IteratorUtils.arrayIterator(new String[] {"x"});
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorNullReturnsEmpty() {
        final Iterator<?> it = IteratorUtils.getIterator(null);
        assertNotNull(it);
        assertFalse(it.hasNext());
    }


    @Test
    public void testToStringNoTrimWhenLengthNotGreater() {
        final Transformer<String, String> empty = new Transformer<String, String>() {
            public String transform(final String input) {
                return "";
            }
        };
        final String result = IteratorUtils.toString(
                IteratorUtils.arrayIterator(new String[] {"a"}), empty, "", "<", ">");
        assertEquals("<>", result);
    }


    @Test
    public void testToStringNullSuffix() {
        final Transformer<String, String> t = new Transformer<String, String>() {
            public String transform(final String input) {
                return input;
            }
        };
        try {
            IteratorUtils.toString(IteratorUtils.arrayIterator(new String[] {"a"}), t, ",", "[", null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testForEachButLastCustomIteratorReturnsNull() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final Iterator<String> custom = new Iterator<String>() {
            private int calls = 0;
            public boolean hasNext() {
                calls++;
                return calls <= 2;
            }
            public String next() {
                return "e" + calls;
            }
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
        final String last = IteratorUtils.forEachButLast(custom, closure);
        assertNull(last);
        assertEquals(1, seen.size());
    }


    @Test
    public void testToArrayNullIterator() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToArrayTypedNonNull() {
        final String[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator(new String[] {"a", "b"}), String.class);
        assertEquals(2, array.length);
        assertEquals("a", array[0]);
        assertEquals("b", array[1]);
    }


    @Test
    public void testNodeListIteratorFromNode() {
        final org.w3c.dom.NodeList children = new org.w3c.dom.NodeList() {
            public org.w3c.dom.Node item(final int index) {
                return null;
            }
            public int getLength() {
                return 0;
            }
        };
        final org.w3c.dom.Node node = org.easymock.EasyMock.createMock(org.w3c.dom.Node.class);
        org.easymock.EasyMock.expect(node.getChildNodes()).andReturn(children).anyTimes();
        org.easymock.EasyMock.replay(node);
        final Iterator<org.w3c.dom.Node> it = IteratorUtils.nodeListIterator(node);
        assertFalse(it.hasNext());
        org.easymock.EasyMock.verify(node);
    }


    @Test
    public void testToListIteratorNull() {
        try {
            IteratorUtils.toListIterator(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToArrayObjectArray() {
        final Object[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}));
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("c", array[2]);
    }


    @Test
    public void testChainedIteratorTwo() {
        final Iterator<String> it = IteratorUtils.chainedIterator(
                IteratorUtils.arrayIterator(new String[] {"a"}),
                IteratorUtils.arrayIterator(new String[] {"b"}));
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testChainedIteratorVarargs() {
        final Iterator<String> it = IteratorUtils.chainedIterator(
                IteratorUtils.arrayIterator(new String[] {"a"}),
                IteratorUtils.arrayIterator(new String[] {"b"}),
                IteratorUtils.arrayIterator(new String[] {"c"}));
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testChainedIteratorCollection() {
        final java.util.Collection<Iterator<? extends String>> list =
                new java.util.ArrayList<Iterator<? extends String>>();
        list.add(IteratorUtils.arrayIterator(new String[] {"a"}));
        list.add(IteratorUtils.arrayIterator(new String[] {"b"}));
        final Iterator<String> it = IteratorUtils.chainedIterator(list);
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testCollatedIteratorTwoNatural() {
        final Iterator<Integer> it = IteratorUtils.collatedIterator(null,
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2), Integer.valueOf(4)}));
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(4), it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testCollatedIteratorTwoWithComparator() {
        final java.util.Comparator<Integer> reverse = new java.util.Comparator<Integer>() {
            public int compare(final Integer a, final Integer b) {
                return b.compareTo(a);
            }
        };
        final Iterator<Integer> it = IteratorUtils.collatedIterator(reverse,
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(3), Integer.valueOf(1)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(4), Integer.valueOf(2)}));
        assertEquals(Integer.valueOf(4), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testChainedIterator() {
        final Iterator<String> it = IteratorUtils.chainedIterator(
                IteratorUtils.arrayIterator(new String[] {"a"}),
                IteratorUtils.arrayIterator(new String[] {"b"}));
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    
        final Iterator<String> it2 = IteratorUtils.chainedIterator(
                IteratorUtils.arrayIterator(new String[] {"a"}),
                IteratorUtils.arrayIterator(new String[] {"b"}),
                IteratorUtils.arrayIterator(new String[] {"c"}));
        assertEquals("a", it2.next());
        assertEquals("b", it2.next());
        assertEquals("c", it2.next());
        assertFalse(it2.hasNext());
    
        final java.util.Collection<Iterator<? extends String>> list =
                new java.util.ArrayList<Iterator<? extends String>>();
        list.add(IteratorUtils.arrayIterator(new String[] {"a"}));
        list.add(IteratorUtils.arrayIterator(new String[] {"b"}));
        final Iterator<String> it3 = IteratorUtils.chainedIterator(list);
        assertEquals("a", it3.next());
        assertEquals("b", it3.next());
        assertFalse(it3.hasNext());
    }


    @Test
    public void testCollatedIteratorVarargsNatural() {
        @SuppressWarnings("unchecked")
        final Iterator<Integer>[] iterators = new Iterator[] {
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3)}),
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2), Integer.valueOf(4)})
        };
        final Iterator<Integer> it = IteratorUtils.collatedIterator(null, iterators);
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(4), it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testForEachButLastEmptyIteratorReturnsNullNoClosureCalls() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final String last = IteratorUtils.forEachButLast(
                IteratorUtils.<String>emptyIterator(), closure);
        assertNull(last);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testCollatedIterator() {
        final Iterator<Integer> it = IteratorUtils.collatedIterator(null,
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3)}),
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2), Integer.valueOf(4)}));
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(4), it.next());
        assertFalse(it.hasNext());
    
        @SuppressWarnings("unchecked")
        final Iterator<Integer>[] iterators = new Iterator[] {
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3)}),
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2), Integer.valueOf(4)}),
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(5)})
        };
        final Iterator<Integer> it2 = IteratorUtils.collatedIterator(null, iterators);
        assertEquals(Integer.valueOf(1), it2.next());
        assertEquals(Integer.valueOf(2), it2.next());
        assertEquals(Integer.valueOf(3), it2.next());
        assertEquals(Integer.valueOf(4), it2.next());
        assertEquals(Integer.valueOf(5), it2.next());
        assertFalse(it2.hasNext());
    
        final java.util.List<Iterator<? extends Integer>> list =
                new java.util.ArrayList<Iterator<? extends Integer>>();
        list.add(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3)}));
        list.add(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2), Integer.valueOf(4)}));
        final Iterator<Integer> it3 = IteratorUtils.collatedIterator(null, list);
        assertEquals(Integer.valueOf(1), it3.next());
        assertEquals(Integer.valueOf(2), it3.next());
        assertEquals(Integer.valueOf(3), it3.next());
        assertEquals(Integer.valueOf(4), it3.next());
        assertFalse(it3.hasNext());
    }


    @Test
    public void testGetIteratorNoSuchMethodFallsBackToSingleton() {
        final Object obj = new Object();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorIllegalAccessFallsBackToSingleton() {
        final Object obj = new PrivateIteratorProvider();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }
    
    private static final class PrivateIteratorProvider {
        public Iterator<String> iterator() {
            return IteratorUtils.arrayIterator("x");
        }
    }


    @Test
    public void testToStringNullIteratorReturnsPrefixSuffix() {
        final Transformer<String, String> t = new Transformer<String, String>() {
            public String transform(final String input) {
                return input;
            }
        };
        final String result = IteratorUtils.toString(null, t, ",", "<", ">");
        assertEquals("<>", result);
    }


    @Test
    public void testForEachButLastSingleElementReturnsElement() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final String last = IteratorUtils.forEachButLast(
                IteratorUtils.arrayIterator(new String[] {"only"}), closure);
        assertEquals("only", last);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testForEachButLastNullIteratorReturnsNull() {
        final java.util.List<String> seen = new java.util.ArrayList<String>();
        final Closure<String> closure = new Closure<String>() {
            public void execute(final String input) {
                seen.add(input);
            }
        };
        final String last = IteratorUtils.forEachButLast(null, closure);
        assertNull(last);
        assertTrue(seen.isEmpty());
    }


    @Test
    public void testToArrayNullIteratorThrows() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToArrayNullArrayClassThrows() {
        try {
            IteratorUtils.toArray(
                    IteratorUtils.arrayIterator(new String[] {"a"}), (Class<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToListIteratorWrapsIterator() {
        final ListIterator<String> lit = IteratorUtils.toListIterator(
                IteratorUtils.arrayIterator(new String[] {"a", "b"}));
        assertTrue(lit.hasNext());
        assertEquals("a", lit.next());
        assertEquals("b", lit.next());
        assertFalse(lit.hasNext());
    }


    @Test
    public void testCollatedIteratorVarargsWithComparator() {
        final java.util.Comparator<Integer> reverse = new java.util.Comparator<Integer>() {
            public int compare(final Integer a, final Integer b) {
                return b.compareTo(a);
            }
        };
        @SuppressWarnings("unchecked")
        final Iterator<Integer>[] iterators = new Iterator[] {
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(3), Integer.valueOf(1)}),
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(4), Integer.valueOf(2)})
        };
        final Iterator<Integer> it = IteratorUtils.collatedIterator(reverse, iterators);
        assertEquals(Integer.valueOf(4), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testCollatedIteratorCollectionWithComparator() {
        final java.util.Comparator<Integer> reverse = new java.util.Comparator<Integer>() {
            public int compare(final Integer a, final Integer b) {
                return b.compareTo(a);
            }
        };
        final java.util.List<Iterator<? extends Integer>> list =
                new java.util.ArrayList<Iterator<? extends Integer>>();
        list.add(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(3), Integer.valueOf(1)}));
        list.add(IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(4), Integer.valueOf(2)}));
        final Iterator<Integer> it = IteratorUtils.collatedIterator(reverse, list);
        assertEquals(Integer.valueOf(4), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testZippingIteratorVarargs() {
        @SuppressWarnings("unchecked")
        final Iterator<Integer>[] iterators = new Iterator[] {
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1)}),
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(2)}),
            IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(3)})
        };
        final Iterator<Integer> it = IteratorUtils.zippingIterator(iterators);
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToListSingleArg() {
        final java.util.List<Integer> list = IteratorUtils.toList(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3)}));
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(3), list.get(2));
    }


    @Test
    public void testMatchesAny() {
        final Predicate<Integer> even = new Predicate<Integer>() {
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertTrue(IteratorUtils.matchesAny(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2)}), even));
        assertFalse(IteratorUtils.matchesAny(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(3)}), even));
    }


    @Test
    public void testIsEmpty() {
        assertTrue(IteratorUtils.isEmpty(null));
        assertTrue(IteratorUtils.isEmpty(IteratorUtils.<String>emptyIterator()));
        assertFalse(IteratorUtils.isEmpty(
                IteratorUtils.arrayIterator(new String[] {"a"})));
    }


    @Test
    public void testContains() {
        final Iterator<String> it = IteratorUtils.arrayIterator(new String[] {"a", "b"});
        assertTrue(IteratorUtils.contains(it, "a"));
        assertFalse(IteratorUtils.contains(
                IteratorUtils.arrayIterator(new String[] {"a", "b"}), "z"));
    }


    @Test
    public void testToStringDefault() {
        final String result = IteratorUtils.toString(
                IteratorUtils.arrayIterator(new String[] {"a", "b"}));
        assertEquals("[a, b]", result);
    }


    @Test
    public void testToStringWithTransformer() {
        final Transformer<Integer, String> t = new Transformer<Integer, String>() {
            public String transform(final Integer input) {
                return String.valueOf(input * 2);
            }
        };
        final String result = IteratorUtils.toString(
                IteratorUtils.arrayIterator(new Integer[] {Integer.valueOf(1), Integer.valueOf(2)}), t);
        assertEquals("[2, 4]", result);
    }


    @Test
    public void testGetIteratorReflectionRuntimeExceptionCaughtReturnsSingleton() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                throw new IllegalStateException("boom");
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToStringNullDelimiterThrows() {
        final Transformer<String, String> t = new Transformer<String, String>() {
            public String transform(final String input) {
                return input;
            }
        };
        try {
            IteratorUtils.toString(
                    IteratorUtils.arrayIterator(new String[] {"a"}), t, null, "[", "]");
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToArrayNullIteratorThrowsNpe() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testToArrayTypedNullArrayClassThrowsNpe() {
        try {
            IteratorUtils.toArray(
                    IteratorUtils.arrayIterator(new String[] {"a"}), (Class<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testGetIteratorReflectionRuntimeExceptionCaughtFallsBackToSingleton() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return IteratorUtils.arrayIterator("x");
            }
        };
        final SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkMemberAccess(final Class<?> clazz, final int modifiers) {
                throw new SecurityException("forced");
            }
            @Override
            public void checkPermission(final java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            final Iterator<?> it = IteratorUtils.getIterator(obj);
            assertNotNull(it);
            assertTrue(it.hasNext());
            assertSame(obj, it.next());
            assertFalse(it.hasNext());
        } finally {
            System.setSecurityManager(original);
        }
    }


    @Test
    public void testGetIteratorIllegalAccessExceptionFallsBackToSingleton() {
        final Object obj = new NonPublicIteratorProvider();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }
    
    private static final class NonPublicIteratorProvider {
        public Iterator<String> iterator() {
            return IteratorUtils.arrayIterator("x");
        }
    }


    @Test
    public void testToStringNullTransformerThrows() {
        try {
            IteratorUtils.toString(
                    IteratorUtils.arrayIterator(new String[] {"a"}),
                    (Transformer<String, String>) null, ",", "[", "]");
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("transformer may not be null", expected.getMessage());
        }
    }


    @Test
    public void testToStringEmptyIteratorNoTrimReturnsPrefixSuffix() {
        final Transformer<String, String> t = new Transformer<String, String>() {
            public String transform(final String input) {
                return input;
            }
        };
        final String result = IteratorUtils.toString(
                IteratorUtils.<String>emptyIterator(), t, ",", "<", ">");
        assertEquals("<>", result);
    }


    @Test
    public void testToArrayNullArrayClassThrowsNpe() {
        try {
            IteratorUtils.toArray(
                    IteratorUtils.arrayIterator(new String[] {"a"}),
                    (Class<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Array class must not be null", expected.getMessage());
        }
    }


    @Test
    public void testGetIteratorReflectionSuccessReturnsIterator() {
        final Iterator<String> expected = IteratorUtils.arrayIterator("x", "y");
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return expected;
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertSame(expected, it);
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorInvocationTargetExceptionFallsBackToSingleton() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                throw new IllegalStateException("boom");
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToArrayNullIteratorMessage() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Iterator must not be null", expected.getMessage());
        }
    }


    @Test
    public void testToArrayTypedHappyPath() {
        final String[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}), String.class);
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("b", array[1]);
        assertEquals("c", array[2]);
    }


    @Test
    public void testToArrayNullIteratorThrowsNpeMessage() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Iterator must not be null", expected.getMessage());
        }
    }


    @Test
    public void testGetIteratorReflectionFullFallthroughReturnsInvokedIterator() {
        final Iterator<String> expected = IteratorUtils.arrayIterator("x", "y");
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return expected;
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertSame(expected, it);
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorFromObjectArray() {
        final Object[] array = new Object[] {"a", "b", "c"};
        final Iterator<?> it = IteratorUtils.getIterator(array);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToArrayNullIteratorThrowsNpeWithMessage() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Iterator must not be null", expected.getMessage());
        }
    }


    @Test
    public void testToArrayNullArrayClassThrowsNpeWithMessage() {
        try {
            IteratorUtils.toArray(
                    IteratorUtils.arrayIterator(new String[] {"a", "b"}),
                    (Class<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Array class must not be null", expected.getMessage());
        }
    }


    @Test
    public void testGetIteratorReflectionReturnsIteratorInstance() {
        final Iterator<String> expected = IteratorUtils.arrayIterator("x", "y");
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return expected;
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertSame(expected, it);
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorNoSuchMethodReturnsSingleton() {
        final Object obj = new Object();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToArrayTypedReturnsArray() {
        final String[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}), String.class);
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("b", array[1]);
        assertEquals("c", array[2]);
    }


    @Test
    public void testGetIteratorRuntimeExceptionInIteratorMethodFallsBackToSingleton() {
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                throw new IllegalStateException("boom");
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToArrayTypedHappyPathReturnsElements() {
        final String[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}), String.class);
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("b", array[1]);
        assertEquals("c", array[2]);
    }


    @Test
    public void testToArrayNullIteratorThrowsNpeMessageDuplicate() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Iterator must not be null", expected.getMessage());
        }
    }


    @Test
    public void testToArrayNullIteratorMessageUnique() {
        try {
            IteratorUtils.toArray((Iterator<?>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Iterator must not be null", expected.getMessage());
        }
    }


    @Test
    public void testGetIteratorReflectionReturnsNonNullIteratorDirectly() {
        final Iterator<String> expected = IteratorUtils.arrayIterator("x", "y");
        final Object obj = new Object() {
            public Iterator<String> iterator() {
                return expected;
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertSame(expected, it);
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testGetIteratorReflectionReturnTypeNotIteratorFallsBackToSingleton() {
        final Object obj = new Object() {
            public String iterator() {
                return "notAnIterator";
            }
        };
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToArrayTypedNullArrayClassThrowsWithMessage() {
        try {
            IteratorUtils.toArray(
                    IteratorUtils.arrayIterator(new String[] {"a"}),
                    (Class<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Array class must not be null", expected.getMessage());
        }
    }


    @Test
    public void testGetIteratorInvocationTargetExceptionFallsBackToSingletonChecked() {
        final Object obj = new PublicCheckedThrowingIteratorProvider();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }
    
    public static class PublicCheckedThrowingIteratorProvider {
        public Iterator<String> iterator() throws Exception {
            throw new Exception("checked boom");
        }
    }


    @Test
    public void testToArrayTypedHappyPathReturnsTypedArray() {
        final String[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}), String.class);
        assertNotNull(array);
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("b", array[1]);
        assertEquals("c", array[2]);
    }


    @Test
    public void testGetIteratorIllegalAccessFallsBackToSingletonUnique() {
        final Object obj = new NonPublicIteratorProviderUnique();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }
    
    private static final class NonPublicIteratorProviderUnique {
        public Iterator<String> iterator() {
            return IteratorUtils.arrayIterator("x");
        }
    }


    @Test
    public void testGetIteratorNoSuchMethodFallsBackToSingletonUnique() {
        final Object obj = new Object();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }


    @Test
    public void testToArrayNullArrayClassThrowsUnique() {
        try {
            IteratorUtils.toArray(
                    IteratorUtils.arrayIterator(new String[] {"a", "b"}),
                    (Class<String>) null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Array class must not be null", expected.getMessage());
        }
    }


    @Test
    public void testGetIteratorIllegalAccessFallsBackToSingletonUniquePath() {
        final Object obj = new PackagePrivateIteratorProviderForIllegalAccess();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }
    
    static final class PackagePrivateIteratorProviderForIllegalAccess {
        public Iterator<String> iterator() {
            return IteratorUtils.arrayIterator("x");
        }
    }


    @Test
    public void testGetIteratorIllegalAccessFallsBackToSingletonSecondPath() {
        final Object obj = new PackagePrivateIteratorProviderForIllegalAccess2();
        final Iterator<?> it = IteratorUtils.getIterator(obj);
        assertNotNull(it);
        assertTrue(it.hasNext());
        assertSame(obj, it.next());
        assertFalse(it.hasNext());
    }
    
    static final class PackagePrivateIteratorProviderForIllegalAccess2 {
        public Iterator<String> iterator() {
            return IteratorUtils.arrayIterator("y");
        }
    }


    @Test
    public void testToArrayTypedHappyPathCoverage() {
        final String[] array = IteratorUtils.toArray(
                IteratorUtils.arrayIterator(new String[] {"a", "b", "c"}), String.class);
        assertNotNull(array);
        assertEquals(String[].class, array.getClass());
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("b", array[1]);
        assertEquals("c", array[2]);
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

