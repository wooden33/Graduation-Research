package org.apache.commons.collections4;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.Arrays;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.collections4.bag.HashBag;
import java.util.Comparator;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import org.apache.commons.collections4.Factory;
import org.apache.commons.collections4.FactoryUtils;
import org.apache.commons.collections4.Predicate;
import java.util.HashSet;
import java.util.Set;

public class IterableUtilsTest {


    @Test
    public void testEmptyIterable() {
        final Iterable<Object> empty = IterableUtils.emptyIterable();
        assertFalse(empty.iterator().hasNext());
        assertTrue(IterableUtils.isEmpty(empty));
        assertEquals(0, IterableUtils.size(empty));
    }


    @Test
    public void testChainedIterable() {
        final List<Integer> a = Arrays.asList(1, 2);
        final List<Integer> b = Arrays.asList(3, 4);
        final List<Integer> c = Arrays.asList(5);
        final List<Integer> d = Arrays.asList(6, 7);
        assertEquals(Arrays.asList(1, 2, 3, 4), IterableUtils.toList(IterableUtils.chainedIterable(a, b)));
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), IterableUtils.toList(IterableUtils.chainedIterable(a, b, c)));
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6, 7), IterableUtils.toList(IterableUtils.chainedIterable(a, b, c, d)));
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6, 7), IterableUtils.toList(IterableUtils.chainedIterable(a, b, c, d)));
    }


    @Test(expected = NullPointerException.class)
    public void testChainedIterableNullArray() {
        IterableUtils.chainedIterable((Iterable<Integer>[]) null);
    }


    @Test(expected = NullPointerException.class)
    public void testCollatedIterableNull() {
        IterableUtils.collatedIterable(null, Arrays.asList(1));
    }


    @Test
    public void testFilteredIterable() {
        final List<Integer> list = Arrays.asList(1, 2, 3, 4, 5);
        final Predicate<Integer> even = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertEquals(Arrays.asList(2, 4), IterableUtils.toList(IterableUtils.filteredIterable(list, even)));
    }
    
    @Test(expected = NullPointerException.class)
    public void testFilteredIterableNullPredicate() {
        IterableUtils.filteredIterable(Arrays.asList(1), null);
    }
    
    @Test(expected = NullPointerException.class)
    public void testFilteredIterableNullIterable() {
        IterableUtils.filteredIterable(null, new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return true;
            }
        });
    }


    @Test
    public void testBoundedIterable() {
        final List<Integer> list = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals(Arrays.asList(1, 2, 3), IterableUtils.toList(IterableUtils.boundedIterable(list, 3)));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBoundedIterableNegative() {
        IterableUtils.boundedIterable(Arrays.asList(1), -1);
    }
    
    @Test(expected = NullPointerException.class)
    public void testBoundedIterableNull() {
        IterableUtils.boundedIterable(null, 1);
    }


    @Test
    public void testLoopingIterable() {
        final Iterable<Integer> loop = IterableUtils.loopingIterable(Arrays.asList(1, 2));
        final Iterator<Integer> it = loop.iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertTrue(it.hasNext());
    }
    
    @Test
    public void testLoopingIterableEmpty() {
        final Iterable<Integer> loop = IterableUtils.loopingIterable(Collections.<Integer>emptyList());
        assertFalse(loop.iterator().hasNext());
    }
    
    @Test(expected = NullPointerException.class)
    public void testLoopingIterableNull() {
        IterableUtils.loopingIterable(null);
    }


    @Test
    public void testReversedIterable() {
        assertEquals(Arrays.asList(3, 2, 1), IterableUtils.toList(IterableUtils.reversedIterable(Arrays.asList(1, 2, 3))));
        final Iterable<Integer> nonList = new Iterable<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                return Arrays.asList(1, 2, 3).iterator();
            }
        };
        assertEquals(Arrays.asList(3, 2, 1), IterableUtils.toList(IterableUtils.reversedIterable(nonList)));
    }
    
    @Test(expected = NullPointerException.class)
    public void testReversedIterableNull() {
        IterableUtils.reversedIterable(null);
    }


    @Test
    public void testSkippingIterable() {
        assertEquals(Arrays.asList(3, 4, 5), IterableUtils.toList(IterableUtils.skippingIterable(Arrays.asList(1, 2, 3, 4, 5), 2)));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testSkippingIterableNegative() {
        IterableUtils.skippingIterable(Arrays.asList(1), -1);
    }
    
    @Test(expected = NullPointerException.class)
    public void testSkippingIterableNull() {
        IterableUtils.skippingIterable(null, 1);
    }


    @Test
    public void testTransformedIterable() {
        final Transformer<Integer, String> transformer = new Transformer<Integer, String>() {
            @Override
            public String transform(final Integer input) {
                return String.valueOf(input * 2);
            }
        };
        assertEquals(Arrays.asList("2", "4", "6"), IterableUtils.toList(IterableUtils.transformedIterable(Arrays.asList(1, 2, 3), transformer)));
    }
    
    @Test(expected = NullPointerException.class)
    public void testTransformedIterableNullTransformer() {
        IterableUtils.transformedIterable(Arrays.asList(1), null);
    }
    
    @Test(expected = NullPointerException.class)
    public void testTransformedIterableNullIterable() {
        IterableUtils.transformedIterable(null, new Transformer<Integer, String>() {
            @Override
            public String transform(final Integer input) {
                return String.valueOf(input);
            }
        });
    }


    @Test
    public void testUniqueIterable() {
        assertEquals(Arrays.asList(1, 2, 3), IterableUtils.toList(IterableUtils.uniqueIterable(Arrays.asList(1, 2, 1, 3, 2))));
    }
    
    @Test(expected = NullPointerException.class)
    public void testUniqueIterableNull() {
        IterableUtils.uniqueIterable(null);
    }


    @Test
    public void testUnmodifiableIterable() {
        final Iterable<Integer> list = Arrays.asList(1, 2, 3);
        final Iterable<Integer> unmod = IterableUtils.unmodifiableIterable(list);
        assertEquals(Arrays.asList(1, 2, 3), IterableUtils.toList(unmod));
        assertSame(unmod, IterableUtils.unmodifiableIterable(unmod));
        try {
            unmod.iterator().remove();
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }
    
    @Test(expected = NullPointerException.class)
    public void testUnmodifiableIterableNull() {
        IterableUtils.unmodifiableIterable(null);
    }


    @Test
    public void testZippingIterable() {
        assertEquals(Arrays.asList(1, 3, 2, 4), IterableUtils.toList(IterableUtils.zippingIterable(Arrays.asList(1, 2), Arrays.asList(3, 4))));
        assertEquals(Arrays.asList(1, 3, 5, 2, 4, 6), IterableUtils.toList(IterableUtils.zippingIterable(Arrays.asList(1, 2), Arrays.asList(3, 4), Arrays.asList(5, 6))));
    }
    
    @Test(expected = NullPointerException.class)
    public void testZippingIterableNullFirst() {
        IterableUtils.zippingIterable(null, Arrays.asList(1));
    }
    
    @Test(expected = NullPointerException.class)
    public void testZippingIterableNullSecond() {
        IterableUtils.zippingIterable(Arrays.asList(1), (Iterable<Integer>) null);
    }
    
    @Test(expected = NullPointerException.class)
    public void testZippingIterableVarargsNullFirst() {
        IterableUtils.zippingIterable(null, Arrays.asList(1), Arrays.asList(2));
    }
    
    @Test(expected = NullPointerException.class)
    public void testZippingIterableVarargsNullOthers() {
        IterableUtils.zippingIterable(Arrays.asList(1), (Iterable<Integer>[]) null);
    }


    @Test
    public void testEmptyIfNull() {
        assertTrue(IterableUtils.isEmpty(IterableUtils.emptyIfNull(null)));
        final List<Integer> list = Arrays.asList(1, 2);
        assertSame(list, IterableUtils.emptyIfNull(list));
    }


    @Test
    public void testForEach() {
        final List<Integer> collected = new ArrayList<Integer>();
        final Closure<Integer> closure = new Closure<Integer>() {
            @Override
            public void execute(final Integer input) {
                collected.add(input);
            }
        };
        IterableUtils.forEach(Arrays.asList(1, 2, 3), closure);
        assertEquals(Arrays.asList(1, 2, 3), collected);
        IterableUtils.forEach(null, closure);
        assertEquals(Arrays.asList(1, 2, 3), collected);
    }
    
    @Test
    public void testForEachButLast() {
        final List<Integer> collected = new ArrayList<Integer>();
        final Closure<Integer> closure = new Closure<Integer>() {
            @Override
            public void execute(final Integer input) {
                collected.add(input);
            }
        };
        final Integer last = IterableUtils.forEachButLast(Arrays.asList(1, 2, 3), closure);
        assertEquals(Integer.valueOf(3), last);
        assertEquals(Arrays.asList(1, 2), collected);
        assertNull(IterableUtils.forEachButLast(null, closure));
    }


    @Test
    public void testPredicateUtilities() {
        final List<Integer> list = Arrays.asList(1, 2, 3, 4, 5);
        final Predicate<Integer> even = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object % 2 == 0;
            }
        };
        assertEquals(Integer.valueOf(2), IterableUtils.find(list, even));
        assertNull(IterableUtils.find(null, even));
        assertEquals(1, IterableUtils.indexOf(list, even));
        assertEquals(-1, IterableUtils.indexOf(null, even));
        assertFalse(IterableUtils.matchesAll(list, even));
        assertTrue(IterableUtils.matchesAll(null, even));
        assertTrue(IterableUtils.matchesAny(list, even));
        assertFalse(IterableUtils.matchesAny(null, even));
        assertEquals(2L, IterableUtils.countMatches(list, even));
        assertEquals(0L, IterableUtils.countMatches(null, even));
    }
    
    @Test(expected = NullPointerException.class)
    public void testCountMatchesNullPredicate() {
        IterableUtils.countMatches(Arrays.asList(1), null);
    }


    @Test
    public void testIsEmptyAndContains() {
        assertTrue(IterableUtils.isEmpty(null));
        assertTrue(IterableUtils.isEmpty(Collections.emptyList()));
        assertFalse(IterableUtils.isEmpty(Arrays.asList(1)));
        final Iterable<Integer> nonCollection = new Iterable<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                return Arrays.asList(1, 2).iterator();
            }
        };
        assertFalse(IterableUtils.isEmpty(nonCollection));
        assertTrue(IterableUtils.contains(Arrays.asList(1, 2), 2));
        assertFalse(IterableUtils.contains(Arrays.asList(1, 2), 3));
        assertTrue(IterableUtils.contains(nonCollection, 1));
        assertFalse(IterableUtils.contains(nonCollection, 3));
        assertFalse(IterableUtils.contains(null, 1));
    }


    @Test
    public void testContainsWithEquator() {
        final Equator<Integer> equator = new Equator<Integer>() {
            @Override
            public boolean equate(final Integer o1, final Integer o2) {
                return o1 != null && o2 != null && o1.intValue() == o2.intValue();
            }
    
            @Override
            public int hash(final Integer o) {
                return o == null ? 0 : o.hashCode();
            }
        };
        assertTrue(IterableUtils.contains(Arrays.asList(1, 2, 3), Integer.valueOf(2), equator));
        assertFalse(IterableUtils.contains(Arrays.asList(1, 2, 3), Integer.valueOf(4), equator));
        assertFalse(IterableUtils.contains(null, Integer.valueOf(1), equator));
        try {
            IterableUtils.contains(Arrays.asList(1, 2, 3), Integer.valueOf(1), null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            // expected
        }
    }


    @Test
    public void testPartitionElementMatchesFirstPredicate() {
        final List<Integer> input = Arrays.asList(1, 2, 3, 4, 5);
        final Predicate<Integer> lessThanThree = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 3;
            }
        };
        final List<List<Integer>> result = IterableUtils.partition(input, lessThanThree);
        assertEquals(2, result.size());
        assertEquals(Arrays.asList(1, 2), result.get(0));
        assertEquals(Arrays.asList(3, 4, 5), result.get(1));
    }


    @Test
    public void testPartitionEmptyIterable() {
        final Predicate<Integer> any = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return true;
            }
        };
        final List<List<Integer>> result = IterableUtils.partition(Collections.<Integer>emptyList(), any);
        assertEquals(2, result.size());
        assertTrue(result.get(0).isEmpty());
        assertTrue(result.get(1).isEmpty());
    }


    @Test
    public void testFrequencyWithBag() {
        final Bag<Integer> bag = new HashBag<Integer>();
        bag.add(1, 3);
        bag.add(2, 1);
        assertEquals(3, IterableUtils.frequency(bag, Integer.valueOf(1)));
        assertEquals(1, IterableUtils.frequency(bag, Integer.valueOf(2)));
        assertEquals(0, IterableUtils.frequency(bag, Integer.valueOf(9)));
    }


    @Test
    public void testSizeWithCollection() {
        final List<Integer> list = new ArrayList<Integer>(Arrays.asList(1, 2, 3, 4));
        assertEquals(4, IterableUtils.size(list));
    }


    @Test
    public void testSizeWithNonCollection() {
        final Iterable<Integer> nonCollection = new Iterable<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                return Arrays.asList(1, 2, 3).iterator();
            }
        };
        assertEquals(3, IterableUtils.size(nonCollection));
    }


    @Test
    public void testGetWithNonList() {
        final Iterable<Integer> nonList = new Iterable<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                return Arrays.asList(10, 20, 30).iterator();
            }
        };
        assertEquals(Integer.valueOf(20), IterableUtils.get(nonList, 1));
    }


    @Test
    public void testPartitionSinglePredicateOverload() {
        final List<Integer> input = Arrays.asList(1, 2, 3, 4, 5);
        final Predicate<Integer> lessThanThree = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 3;
            }
        };
        final List<List<Integer>> result = IterableUtils.partition(input, lessThanThree);
        assertEquals(2, result.size());
        assertEquals(Arrays.asList(1, 2), result.get(0));
        assertEquals(Arrays.asList(3, 4, 5), result.get(1));
    }


    @Test(expected = NullPointerException.class)
    public void testToStringNullTransformer() {
        IterableUtils.toString(Arrays.asList(1, 2, 3), (Transformer<Integer, String>) null);
    }


    @Test
    public void testCollatedIterableNaturalOrder() {
        final List<Integer> a = Arrays.asList(1, 3, 5);
        final List<Integer> b = Arrays.asList(2, 4, 6);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6),
                IterableUtils.toList(IterableUtils.collatedIterable(a, b)));
    }


    @Test
    public void testCollatedIterableWithComparator() {
        final List<Integer> a = Arrays.asList(1, 3, 5);
        final List<Integer> b = Arrays.asList(2, 4, 6);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6),
                IterableUtils.toList(IterableUtils.collatedIterable(null, a, b)));
        final Comparator<Integer> reverse = Comparator.reverseOrder();
        final List<Integer> descA = Arrays.asList(5, 3, 1);
        final List<Integer> descB = Arrays.asList(6, 4, 2);
        assertEquals(Arrays.asList(6, 5, 4, 3, 2, 1),
                IterableUtils.toList(IterableUtils.collatedIterable(reverse, descA, descB)));
    }


    @Test
    public void testPartitionVarargsOverload() {
        final List<Integer> input = Arrays.asList(1, 2, 3, 4, 5);
        final Predicate<Integer> lessThanThree = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 3;
            }
        };
        final Predicate<Integer> lessThanFive = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 5;
            }
        };
        final List<List<Integer>> result = IterableUtils.partition(input, lessThanThree, lessThanFive);
        assertEquals(3, result.size());
        assertEquals(Arrays.asList(1, 2), result.get(0));
        assertEquals(Arrays.asList(3, 4), result.get(1));
        assertEquals(Arrays.asList(5), result.get(2));
    }


    @Test
    public void testToStringSimple() {
        assertEquals("[1, 2, 3]", IterableUtils.toString(Arrays.asList(1, 2, 3)));
        assertEquals("[]", IterableUtils.toString(null));
    }


    @Test
    public void testToStringWithTransformerAndFormat() {
        final Transformer<Integer, String> transformer = new Transformer<Integer, String>() {
            @Override
            public String transform(final Integer input) {
                return String.valueOf(input * 2);
            }
        };
        assertEquals("<2|4|6>",
                IterableUtils.toString(Arrays.asList(1, 2, 3), transformer, "|", "<", ">"));
    }


    @Test
    public void testCollatedIterable() {
        final List<Integer> a = Arrays.asList(1, 3, 5);
        final List<Integer> b = Arrays.asList(2, 4, 6);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6), IterableUtils.toList(IterableUtils.collatedIterable(a, b)));
        final Comparator<Integer> reverse = Comparator.reverseOrder();
        final List<Integer> descA = Arrays.asList(5, 3, 1);
        final List<Integer> descB = Arrays.asList(6, 4, 2);
        assertEquals(Arrays.asList(6, 5, 4, 3, 2, 1), IterableUtils.toList(IterableUtils.collatedIterable(reverse, descA, descB)));
    }


    @Test
    public void testPartitionNoElementMatches() {
        final List<Integer> input = Arrays.asList(1, 2, 3);
        final Predicate<Integer> alwaysFalse = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return false;
            }
        };
        final List<List<Integer>> result = IterableUtils.partition(input, alwaysFalse);
        assertEquals(2, result.size());
        assertTrue(result.get(0).isEmpty());
        assertEquals(Arrays.asList(1, 2, 3), result.get(1));
    }


    @Test
    public void testFrequencyWithPlainIterable() {
        final List<Integer> list = Arrays.asList(1, 2, 2, 3, 2);
        assertEquals(3, IterableUtils.frequency(list, Integer.valueOf(2)));
        assertEquals(1, IterableUtils.frequency(list, Integer.valueOf(1)));
        assertEquals(0, IterableUtils.frequency(list, Integer.valueOf(9)));
    }


    @Test
    public void testGetWithList() {
        final List<Integer> list = Arrays.asList(10, 20, 30);
        assertEquals(Integer.valueOf(10), IterableUtils.get(list, 0));
        assertEquals(Integer.valueOf(20), IterableUtils.get(list, 1));
        assertEquals(Integer.valueOf(30), IterableUtils.get(list, 2));
    }


    @Test(expected = NullPointerException.class)
    public void testPartitionNullPredicate() {
        IterableUtils.partition(Arrays.asList(1, 2, 3), (Predicate<Integer>) null);
    }


    @Test
    public void testToStringWithTransformer() {
        final Transformer<Integer, String> transformer = new Transformer<Integer, String>() {
            @Override
            public String transform(final Integer input) {
                return String.valueOf(input * 2);
            }
        };
        assertEquals("[2, 4, 6]", IterableUtils.toString(Arrays.asList(1, 2, 3), transformer));
        assertEquals("[]", IterableUtils.toString(null, transformer));
    }


    @Test
    public void testPartitionEmptyPredicatesArray() {
        final List<Integer> input = Arrays.asList(1, 2, 3, 4, 5);
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = new Predicate[0];
        final List<List<Integer>> result = IterableUtils.partition(input, factory, predicates);
        assertEquals(1, result.size());
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), result.get(0));
    }


    @Test(expected = NullPointerException.class)
    public void testPartitionNullPredicateInArray() {
        final List<Integer> input = Arrays.asList(1, 2, 3);
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        final Predicate<Integer> valid = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 3;
            }
        };
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = new Predicate[] { valid, null };
        IterableUtils.partition(input, factory, predicates);
    }


    @Test(expected = NullPointerException.class)
    public void testPartitionNullPredicatesArray() {
        final List<Integer> input = Arrays.asList(1, 2, 3);
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = null;
        IterableUtils.partition(input, factory, predicates);
    }


    @Test
    public void testFrequencyWithSet() {
        final Set<Integer> set = new HashSet<Integer>(Arrays.asList(1, 2, 3));
        assertEquals(1, IterableUtils.frequency(set, Integer.valueOf(2)));
        assertEquals(0, IterableUtils.frequency(set, Integer.valueOf(9)));
    }


    @Test
    public void testPartitionNullIterableWithFactory() {
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        final Predicate<Integer> lessThanThree = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 3;
            }
        };
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = new Predicate[] { lessThanThree };
        final List<List<Integer>> result = IterableUtils.partition(null, factory, predicates);
        assertEquals(2, result.size());
        assertTrue(result.get(0).isEmpty());
        assertTrue(result.get(1).isEmpty());
    }


    @Test
    public void testPartitionNullFirstPredicateInArray() {
        final List<Integer> input = Arrays.asList(1, 2, 3);
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = new Predicate[] { null };
        try {
            IterableUtils.partition(input, factory, predicates);
            fail("Expected NullPointerException");
        } catch (final NullPointerException expected) {
            assertEquals("Predicate must not be null.", expected.getMessage());
        }
    }


    @Test
    public void testToListNull() {
        final List<Integer> result = IterableUtils.toList(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


    @Test
    public void testZippingIterableVarargsEmptyOthers() {
        @SuppressWarnings("unchecked")
        final Iterable<Integer>[] others = new Iterable[0];
        assertEquals(Arrays.asList(1, 2, 3),
                IterableUtils.toList(IterableUtils.zippingIterable(Arrays.asList(1, 2, 3), others)));
    }


    @Test
    public void testChainedIterableEmptyArray() {
        @SuppressWarnings("unchecked")
        final Iterable<Integer>[] iterables = new Iterable[0];
        assertTrue(IterableUtils.toList(IterableUtils.chainedIterable(iterables)).isEmpty());
    }


    @Test(expected = NullPointerException.class)
    public void testPartitionNullIterableNullPredicates() {
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = null;
        IterableUtils.partition(null, factory, predicates);
    }


    @Test
    public void testFrequencyNullIterable() {
        assertEquals(0, IterableUtils.frequency(null, Integer.valueOf(1)));
    }


    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetNullIterable() {
        IterableUtils.get(null, 0);
    }


    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetNegativeIndex() {
        IterableUtils.get(Arrays.asList(1, 2, 3), -1);
    }


    @Test
    public void testPartitionNullIterableEmptyPredicates() {
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = new Predicate[0];
        final List<List<Integer>> result = IterableUtils.partition(null, factory, predicates);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isEmpty());
    }


    @Test(expected = NullPointerException.class)
    public void testPartitionNullIterableNullPredicateInArray() {
        @SuppressWarnings("unchecked")
        final Factory<List<Integer>> factory = FactoryUtils.instantiateFactory((Class) ArrayList.class);
        @SuppressWarnings("unchecked")
        final Predicate<Integer>[] predicates = new Predicate[] { null };
        IterableUtils.partition(null, factory, predicates);
    }


    


    @Test
    public void testChainedIterableExhaustion() {
        final Iterable<Integer> chained = IterableUtils.chainedIterable(Arrays.asList(1, 2), Arrays.asList(3));
        final Iterator<Integer> it = chained.iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
        assertFalse(it.hasNext());
    }


    @Test(expected = NullPointerException.class)
    public void testCollatedIterableNullSecond() {
        IterableUtils.collatedIterable(Comparator.<Integer>naturalOrder(), Arrays.asList(1), null);
    }


    @Test(expected = NullPointerException.class)
    public void testChainedIterableNullElement() {
        IterableUtils.chainedIterable(Arrays.asList(1), null);
    }


    @Test
    public void testSizeNull() {
        assertEquals(0, IterableUtils.size(null));
    }


    @Test
    public void testToStringFullFormatNullIterable() {
        final Transformer<Integer, String> transformer = new Transformer<Integer, String>() {
            @Override
            public String transform(final Integer input) {
                return String.valueOf(input);
            }
        };
        assertEquals("<>", IterableUtils.toString(null, transformer, "|", "<", ">"));
    }


    @Test
    public void testForEachButLastEmpty() {
        final List<Integer> collected = new ArrayList<Integer>();
        final Closure<Integer> closure = new Closure<Integer>() {
            @Override
            public void execute(final Integer input) {
                collected.add(input);
            }
        };
        assertNull(IterableUtils.forEachButLast(Collections.<Integer>emptyList(), closure));
        assertTrue(collected.isEmpty());
    }


    @Test
    public void testBoundedIterableZero() {
        assertTrue(IterableUtils.toList(IterableUtils.boundedIterable(Arrays.asList(1, 2, 3), 0)).isEmpty());
    }


    @Test
    public void testSkippingIterableZero() {
        assertEquals(Arrays.asList(1, 2, 3),
                IterableUtils.toList(IterableUtils.skippingIterable(Arrays.asList(1, 2, 3), 0)));
    }


    @Test(expected = NullPointerException.class)
    public void testZippingIterableVarargsNullElement() {
        IterableUtils.zippingIterable(Arrays.asList(1), Arrays.asList(2), null);
    }


    @Test
    public void testPartitionSinglePredicateNullIterable() {
        final Predicate<Integer> any = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return true;
            }
        };
        final List<List<Integer>> result = IterableUtils.partition((Iterable<Integer>) null, any);
        assertEquals(2, result.size());
        assertTrue(result.get(0).isEmpty());
        assertTrue(result.get(1).isEmpty());
    }


    @Test
    public void testPartitionVarargsNullIterable() {
        final Predicate<Integer> p1 = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 3;
            }
        };
        final Predicate<Integer> p2 = new Predicate<Integer>() {
            @Override
            public boolean evaluate(final Integer object) {
                return object < 5;
            }
        };
        final List<List<Integer>> result = IterableUtils.partition((Iterable<Integer>) null, p1, p2);
        assertEquals(3, result.size());
        assertTrue(result.get(0).isEmpty());
        assertTrue(result.get(1).isEmpty());
        assertTrue(result.get(2).isEmpty());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

