package org.apache.commons.collections4;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.ResourceBundle;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Collection;
import org.apache.commons.collections4.map.MultiValueMap;

public class MapUtilsTest {


    @Test
    public void testTypeSafeGetters() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("obj", "value");
        map.put("bool", Boolean.TRUE);
        map.put("boolStr", "true");
        map.put("num", Integer.valueOf(5));
        map.put("numStr", "42");
        map.put("badNumStr", "notANumber");
        map.put("map", new HashMap<String, Object>());
        map.put("notMap", "string");
    
        assertNull(MapUtils.getObject(null, "obj"));
        assertEquals("value", MapUtils.getObject(map, "obj"));
        assertNull(MapUtils.getObject(map, "missing"));
    
        assertNull(MapUtils.getString(null, "obj"));
        assertEquals("value", MapUtils.getString(map, "obj"));
        assertNull(MapUtils.getString(map, "missing"));
    
        assertNull(MapUtils.getBoolean(null, "bool"));
        assertEquals(Boolean.TRUE, MapUtils.getBoolean(map, "bool"));
        assertEquals(Boolean.TRUE, MapUtils.getBoolean(map, "boolStr"));
        assertEquals(Boolean.TRUE, MapUtils.getBoolean(map, "num"));
        assertNull(MapUtils.getBoolean(map, "missing"));
        map.put("zero", Integer.valueOf(0));
        assertEquals(Boolean.FALSE, MapUtils.getBoolean(map, "zero"));
        map.put("other", new Object());
        assertNull(MapUtils.getBoolean(map, "other"));
    
        assertNull(MapUtils.getNumber(null, "num"));
        assertEquals(Integer.valueOf(5), MapUtils.getNumber(map, "num"));
        assertEquals(42, MapUtils.getNumber(map, "numStr").intValue());
        assertNull(MapUtils.getNumber(map, "badNumStr"));
        assertNull(MapUtils.getNumber(map, "missing"));
    
        assertNull(MapUtils.getMap(null, "map"));
        assertNotNull(MapUtils.getMap(map, "map"));
        assertNull(MapUtils.getMap(map, "notMap"));
        assertNull(MapUtils.getMap(map, "missing"));
    }


    @Test
    public void testNumberGetters() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("byte", Byte.valueOf((byte) 1));
        map.put("short", Short.valueOf((short) 2));
        map.put("int", Integer.valueOf(3));
        map.put("long", Long.valueOf(4L));
        map.put("float", Float.valueOf(5.0f));
        map.put("double", Double.valueOf(6.0d));
        map.put("intAsLong", Long.valueOf(7L));
    
        assertNull(MapUtils.getByte(null, "byte"));
        assertEquals(Byte.valueOf((byte) 1), MapUtils.getByte(map, "byte"));
        assertEquals(Byte.valueOf((byte) 3), MapUtils.getByte(map, "int"));
        assertNull(MapUtils.getByte(map, "missing"));
    
        assertNull(MapUtils.getShort(null, "short"));
        assertEquals(Short.valueOf((short) 2), MapUtils.getShort(map, "short"));
        assertEquals(Short.valueOf((short) 3), MapUtils.getShort(map, "int"));
        assertNull(MapUtils.getShort(map, "missing"));
    
        assertNull(MapUtils.getInteger(null, "int"));
        assertEquals(Integer.valueOf(3), MapUtils.getInteger(map, "int"));
        assertEquals(Integer.valueOf(7), MapUtils.getInteger(map, "intAsLong"));
        assertNull(MapUtils.getInteger(map, "missing"));
    
        assertNull(MapUtils.getLong(null, "long"));
        assertEquals(Long.valueOf(4L), MapUtils.getLong(map, "long"));
        assertEquals(Long.valueOf(3L), MapUtils.getLong(map, "int"));
        assertNull(MapUtils.getLong(map, "missing"));
    
        assertNull(MapUtils.getFloat(null, "float"));
        assertEquals(Float.valueOf(5.0f), MapUtils.getFloat(map, "float"));
        assertEquals(Float.valueOf(3.0f), MapUtils.getFloat(map, "int"));
        assertNull(MapUtils.getFloat(map, "missing"));
    
        assertNull(MapUtils.getDouble(null, "double"));
        assertEquals(Double.valueOf(6.0d), MapUtils.getDouble(map, "double"));
        assertEquals(Double.valueOf(3.0d), MapUtils.getDouble(map, "int"));
        assertNull(MapUtils.getDouble(map, "missing"));
    }


    @Test
    public void testGettersWithDefault() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("obj", "value");
        map.put("bool", Boolean.TRUE);
        map.put("num", Integer.valueOf(5));
        map.put("byte", Byte.valueOf((byte) 1));
        map.put("short", Short.valueOf((short) 2));
        map.put("int", Integer.valueOf(3));
        map.put("long", Long.valueOf(4L));
        map.put("float", Float.valueOf(5.0f));
        map.put("double", Double.valueOf(6.0d));
        map.put("map", new HashMap<String, Object>());
    
        assertEquals("value", MapUtils.getObject(map, "obj", "def"));
        assertEquals("def", MapUtils.getObject(map, "missing", "def"));
        assertEquals("def", MapUtils.getObject(null, "obj", "def"));
    
        assertEquals("value", MapUtils.getString(map, "obj", "def"));
        assertEquals("def", MapUtils.getString(map, "missing", "def"));
    
        assertEquals(Boolean.TRUE, MapUtils.getBoolean(map, "bool", Boolean.FALSE));
        assertEquals(Boolean.FALSE, MapUtils.getBoolean(map, "missing", Boolean.FALSE));
    
        assertEquals(Integer.valueOf(5), MapUtils.getNumber(map, "num", Integer.valueOf(9)));
        assertEquals(Integer.valueOf(9), MapUtils.getNumber(map, "missing", Integer.valueOf(9)));
    
        assertEquals(Byte.valueOf((byte) 1), MapUtils.getByte(map, "byte", Byte.valueOf((byte) 9)));
        assertEquals(Byte.valueOf((byte) 9), MapUtils.getByte(map, "missing", Byte.valueOf((byte) 9)));
    
        assertEquals(Short.valueOf((short) 2), MapUtils.getShort(map, "short", Short.valueOf((short) 9)));
        assertEquals(Short.valueOf((short) 9), MapUtils.getShort(map, "missing", Short.valueOf((short) 9)));
    
        assertEquals(Integer.valueOf(3), MapUtils.getInteger(map, "int", Integer.valueOf(9)));
        assertEquals(Integer.valueOf(9), MapUtils.getInteger(map, "missing", Integer.valueOf(9)));
    
        assertEquals(Long.valueOf(4L), MapUtils.getLong(map, "long", Long.valueOf(9L)));
        assertEquals(Long.valueOf(9L), MapUtils.getLong(map, "missing", Long.valueOf(9L)));
    
        assertEquals(Float.valueOf(5.0f), MapUtils.getFloat(map, "float", Float.valueOf(9.0f)));
        assertEquals(Float.valueOf(9.0f), MapUtils.getFloat(map, "missing", Float.valueOf(9.0f)));
    
        assertEquals(Double.valueOf(6.0d), MapUtils.getDouble(map, "double", Double.valueOf(9.0d)));
        assertEquals(Double.valueOf(9.0d), MapUtils.getDouble(map, "missing", Double.valueOf(9.0d)));
    
        assertNotNull(MapUtils.getMap(map, "map", null));
        assertNull(MapUtils.getMap(map, "missing", null));
    }


    @Test
    public void testPrimitiveGetters() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("bool", Boolean.TRUE);
        map.put("byte", Byte.valueOf((byte) 1));
        map.put("short", Short.valueOf((short) 2));
        map.put("int", Integer.valueOf(3));
        map.put("long", Long.valueOf(4L));
        map.put("float", Float.valueOf(5.0f));
        map.put("double", Double.valueOf(6.0d));
    
        assertTrue(MapUtils.getBooleanValue(map, "bool"));
        assertFalse(MapUtils.getBooleanValue(map, "missing"));
        assertFalse(MapUtils.getBooleanValue(null, "bool"));
    
        assertEquals((byte) 1, MapUtils.getByteValue(map, "byte"));
        assertEquals((byte) 0, MapUtils.getByteValue(map, "missing"));
    
        assertEquals((short) 2, MapUtils.getShortValue(map, "short"));
        assertEquals((short) 0, MapUtils.getShortValue(map, "missing"));
    
        assertEquals(3, MapUtils.getIntValue(map, "int"));
        assertEquals(0, MapUtils.getIntValue(map, "missing"));
    
        assertEquals(4L, MapUtils.getLongValue(map, "long"));
        assertEquals(0L, MapUtils.getLongValue(map, "missing"));
    
        assertEquals(5.0f, MapUtils.getFloatValue(map, "float"), 0.0f);
        assertEquals(0.0f, MapUtils.getFloatValue(map, "missing"), 0.0f);
    
        assertEquals(6.0d, MapUtils.getDoubleValue(map, "double"), 0.0d);
        assertEquals(0.0d, MapUtils.getDoubleValue(map, "missing"), 0.0d);
    
        assertTrue(MapUtils.getBooleanValue(map, "bool", false));
        assertTrue(MapUtils.getBooleanValue(map, "missing", true));
    
        assertEquals((byte) 1, MapUtils.getByteValue(map, "byte", (byte) 9));
        assertEquals((byte) 9, MapUtils.getByteValue(map, "missing", (byte) 9));
    
        assertEquals((short) 2, MapUtils.getShortValue(map, "short", (short) 9));
        assertEquals((short) 9, MapUtils.getShortValue(map, "missing", (short) 9));
    
        assertEquals(3, MapUtils.getIntValue(map, "int", 9));
        assertEquals(9, MapUtils.getIntValue(map, "missing", 9));
    
        assertEquals(4L, MapUtils.getLongValue(map, "long", 9L));
        assertEquals(9L, MapUtils.getLongValue(map, "missing", 9L));
    
        assertEquals(5.0f, MapUtils.getFloatValue(map, "float", 9.0f), 0.0f);
        assertEquals(9.0f, MapUtils.getFloatValue(map, "missing", 9.0f), 0.0f);
    
        assertEquals(6.0d, MapUtils.getDoubleValue(map, "double", 9.0d), 0.0d);
        assertEquals(9.0d, MapUtils.getDoubleValue(map, "missing", 9.0d), 0.0d);
    }


    @Test
    public void testToPropertiesAndToMap() {
        final Properties empty = MapUtils.toProperties(null);
        assertTrue(empty.isEmpty());
    
        final Map<String, String> map = new HashMap<String, String>();
        map.put("a", "1");
        map.put("b", "2");
        final Properties props = MapUtils.toProperties(map);
        assertEquals("1", props.getProperty("a"));
        assertEquals("2", props.getProperty("b"));
    
        final ResourceBundle bundle = new java.util.ListResourceBundle() {
            @Override
            protected Object[][] getContents() {
                return new Object[][] { { "k1", "v1" }, { "k2", "v2" } };
            }
        };
        final Map<String, Object> result = MapUtils.toMap(bundle);
        assertEquals("v1", result.get("k1"));
        assertEquals("v2", result.get("k2"));
    }


    @Test
    public void testVerboseAndDebugPrint() {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final PrintStream out = new PrintStream(baos);
    
        MapUtils.verbosePrint(out, null, null);
        assertTrue(baos.toString().contains("null"));
    
        baos.reset();
        MapUtils.verbosePrint(out, "label", null);
        assertTrue(baos.toString().contains("label = "));
    
        baos.reset();
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("a", "b");
        MapUtils.verbosePrint(out, "root", map);
        assertTrue(baos.toString().contains("root = "));
        assertTrue(baos.toString().contains("a = b"));
    
        baos.reset();
        final Map<String, Object> nested = new HashMap<String, Object>();
        nested.put("inner", "value");
        final Map<String, Object> outer = new HashMap<String, Object>();
        outer.put("nested", nested);
        MapUtils.verbosePrint(out, null, outer);
        assertTrue(baos.toString().contains("inner = value"));
    
        baos.reset();
        final Map<Object, Object> self = new HashMap<Object, Object>();
        self.put("self", self);
        MapUtils.verbosePrint(out, null, self);
        assertTrue(baos.toString().contains("(this Map)"));
    
        baos.reset();
        final Map<Object, Object> parent = new HashMap<Object, Object>();
        final Map<Object, Object> child = new HashMap<Object, Object>();
        parent.put("child", child);
        child.put("parent", parent);
        MapUtils.verbosePrint(out, null, parent);
        assertTrue(baos.toString().contains("(ancestor[0] Map)"));
    
        baos.reset();
        final Map<String, Object> debugMap = new HashMap<String, Object>();
        debugMap.put("a", "b");
        debugMap.put("n", null);
        MapUtils.debugPrint(out, "dbg", debugMap);
        assertTrue(baos.toString().contains("java.lang.String"));
    }


    @Test
    public void testMiscMethods() {
        final Map<String, String> map = new HashMap<String, String>();
        map.put("a", "1");
        map.put("b", "2");
        final Map<String, String> inverted = MapUtils.invertMap(map);
        assertEquals("a", inverted.get("1"));
        assertEquals("b", inverted.get("2"));
    
        final Map<String, Object> safe = new HashMap<String, Object>();
        MapUtils.safeAddToMap(safe, "k", null);
        assertEquals("", safe.get("k"));
        MapUtils.safeAddToMap(safe, "k2", "v");
        assertEquals("v", safe.get("k2"));
    
        assertTrue(MapUtils.emptyIfNull(null).isEmpty());
        assertSame(map, MapUtils.emptyIfNull(map));
    
        assertTrue(MapUtils.isEmpty(null));
        assertTrue(MapUtils.isEmpty(new HashMap<String, String>()));
        assertFalse(MapUtils.isEmpty(map));
    
        assertFalse(MapUtils.isNotEmpty(null));
        assertFalse(MapUtils.isNotEmpty(new HashMap<String, String>()));
        assertTrue(MapUtils.isNotEmpty(map));
    
        assertEquals(0, MapUtils.size(null));
        assertEquals(2, MapUtils.size(map));
    }


    @Test(expected = NullPointerException.class)
    public void testPutAllNullMap() {
        MapUtils.putAll(null, new Object[] { "a", "b" });
    }


    @Test
    public void testPutAllObjectArrayValid() {
        final Map<String, String> map = new HashMap<String, String>();
        final Object[] array = new Object[][] { { "a", "1" }, { "b", "2" } };
        final Map<String, String> result = MapUtils.putAll(map, array);
        assertSame(map, result);
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testPutAllObjectArrayInvalidSubArray() {
        final Map<String, String> map = new HashMap<String, String>();
        final Object[] array = new Object[] { new Object[] { "a", "1" }, new Object[] { "b" } };
        MapUtils.putAll(map, array);
    }


    @Test
    public void testGetNumberParseFailure() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("bad", "notANumber");
        assertNull(MapUtils.getNumber(map, "bad"));
    }


    @Test
    public void testIterableMapWrapsPlainMap() {
        final Map<String, String> map = new HashMap<String, String>();
        final IterableMap<String, String> result = MapUtils.iterableMap(map);
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        assertEquals("v", result.get("k"));
    }


    @Test(expected = NullPointerException.class)
    public void testIterableMapNull() {
        MapUtils.iterableMap(null);
    }


    @Test
    public void testIterableSortedMapWrapsPlainMap() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final IterableSortedMap<String, String> result = MapUtils.iterableSortedMap(map);
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        assertEquals("v", result.get("k"));
    }


    @Test
    public void testSynchronizedMap() {
        final Map<String, String> map = new HashMap<String, String>();
        final Map<String, String> result = MapUtils.synchronizedMap(map);
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
    }


    @Test
    public void testUnmodifiableMap() {
        final Map<String, String> map = new HashMap<String, String>();
        map.put("k", "v");
        final Map<String, String> result = MapUtils.unmodifiableMap(map);
        assertEquals("v", result.get("k"));
        try {
            result.put("x", "y");
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }


    @Test
    public void testPredicatedMap() {
        final Map<String, String> map = new HashMap<String, String>();
        final IterableMap<String, String> result =
            MapUtils.predicatedMap(map, PredicateUtils.notNullPredicate(), PredicateUtils.notNullPredicate());
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        try {
            result.put(null, "v");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }


    @Test
    public void testTransformedMap() {
        final Map<String, String> map = new HashMap<String, String>();
        final IterableMap<String, String> result =
            MapUtils.transformedMap(map, null, TransformerUtils.stringValueTransformer());
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
    }


    @Test
    public void testLazyMapWithFactory() {
        final Map<String, String> map = new HashMap<String, String>();
        final Factory<String> factory = new Factory<String>() {
            public String create() {
                return "created";
            }
        };
        final IterableMap<String, String> result = MapUtils.lazyMap(map, factory);
        assertEquals("created", result.get("missing"));
        assertEquals("created", map.get("missing"));
    }


    @Test
    public void testLazyMapWithTransformer() {
        final Map<String, String> map = new HashMap<String, String>();
        final Transformer<String, String> transformer = new Transformer<String, String>() {
            public String transform(final String input) {
                return "T:" + input;
            }
        };
        final IterableMap<String, String> result = MapUtils.lazyMap(map, transformer);
        assertEquals("T:key", result.get("key"));
        assertEquals("T:key", map.get("key"));
    }


    @Test
    public void testOrderedMap() {
        final Map<String, String> map = new HashMap<String, String>();
        final OrderedMap<String, String> result = MapUtils.orderedMap(map);
        result.put("b", "2");
        result.put("a", "1");
        assertEquals("b", result.keySet().iterator().next());
    }


    @Test
    public void testMultiValueMapBasic() {
        final Map<String, Collection<String>> map = new HashMap<String, Collection<String>>();
        final MultiValueMap<String, String> result = MapUtils.multiValueMap(map);
        assertNotNull(result);
        result.put("k", "v");
        assertTrue(result.containsValue("k", "v"));
    }


    @Test
    public void testMultiValueMapWithFactory() {
        final Map<String, Collection<String>> map = new HashMap<String, Collection<String>>();
        final Factory<Collection<String>> factory = new Factory<Collection<String>>() {
            public Collection<String> create() {
                return new java.util.ArrayList<String>();
            }
        };
        final MultiValueMap<String, String> result = MapUtils.multiValueMap(map, factory);
        assertNotNull(result);
        result.put("k", "v");
        assertTrue(result.containsValue("k", "v"));
    }


    @Test
    public void testSynchronizedSortedMap() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final SortedMap<String, String> result = MapUtils.synchronizedSortedMap(map);
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
    }


    @Test
    public void testUnmodifiableSortedMap() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        map.put("k", "v");
        final SortedMap<String, String> result = MapUtils.unmodifiableSortedMap(map);
        assertEquals("v", result.get("k"));
        try {
            result.put("x", "y");
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }


    @Test
    public void testPredicatedSortedMap() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final SortedMap<String, String> result =
            MapUtils.predicatedSortedMap(map, PredicateUtils.notNullPredicate(), PredicateUtils.notNullPredicate());
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        try {
            result.put(null, "v");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }


    @Test
    public void testTransformedSortedMap() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final SortedMap<String, String> result =
            MapUtils.transformedSortedMap(map, null, TransformerUtils.stringValueTransformer());
        assertNotNull(result);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
    }


    @Test
    public void testFixedSizeMap() {
        final Map<String, String> map = new HashMap<String, String>();
        map.put("k", "v");
        final IterableMap<String, String> result = MapUtils.fixedSizeMap(map);
        assertEquals("v", result.get("k"));
        result.put("k", "v2");
        assertEquals("v2", result.get("k"));
        assertEquals("v2", map.get("k"));
        try {
            result.put("x", "y");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }


    @Test
    public void testFixedSizeSortedMap() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        map.put("k", "v");
        final SortedMap<String, String> result = MapUtils.fixedSizeSortedMap(map);
        assertEquals("v", result.get("k"));
        result.put("k", "v2");
        assertEquals("v2", result.get("k"));
        assertEquals("v2", map.get("k"));
        try {
            result.put("x", "y");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected
        }
    }


    @Test
    public void testLazySortedMapWithFactory() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final Factory<String> factory = new Factory<String>() {
            public String create() {
                return "created";
            }
        };
        final SortedMap<String, String> result = MapUtils.lazySortedMap(map, factory);
        assertEquals("created", result.get("missing"));
        assertEquals("created", map.get("missing"));
    }


    @Test
    public void testMultiValueMapWithClass() {
        final Map<String, Collection<String>> map = new HashMap<String, Collection<String>>();
        @SuppressWarnings("unchecked")
        final MultiValueMap<String, String> result =
            MapUtils.multiValueMap(map, (Class<Collection<String>>) (Class<?>) java.util.ArrayList.class);
        assertNotNull(result);
        result.put("k", "v");
        assertTrue(result.containsValue("k", "v"));
        assertTrue(map.get("k") instanceof java.util.ArrayList);
    }


    @Test
    public void testPutAllAlternatingKeyValueArray() {
        final Map<String, String> map = new HashMap<String, String>();
        final Object[] array = new Object[] { "a", "1", "b", "2" };
        final Map<String, String> result = MapUtils.putAll(map, array);
        assertSame(map, result);
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
        assertEquals(2, map.size());
    }


    @Test
    public void testPutAllKeyValueArray() {
        final Map<String, String> map = new HashMap<String, String>();
        final KeyValue<String, String> kv = new KeyValue<String, String>() {
            public String getKey() {
                return "k";
            }
            public String getValue() {
                return "v";
            }
        };
        final Object[] array = new Object[] { kv };
        final Map<String, String> result = MapUtils.putAll(map, array);
        assertSame(map, result);
        assertEquals("v", map.get("k"));
        assertEquals(1, map.size());
    }


    @Test
    public void testGetNumberParsesString() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("numStr", "42");
        final Number result = MapUtils.getNumber(map, "numStr");
        assertNotNull(result);
        assertEquals(42, result.intValue());
    }


    @Test
    public void testIterableMapWrapsPlainMapDelegates() {
        final Map<String, String> map = new HashMap<String, String>();
        final IterableMap<String, String> result = MapUtils.iterableMap(map);
        assertNotNull(result);
        assertTrue(result instanceof IterableMap);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        assertEquals("v", result.get("k"));
    }


    @Test
    public void testIterableSortedMapWrapsPlainMapDelegates() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final IterableSortedMap<String, String> result = MapUtils.iterableSortedMap(map);
        assertNotNull(result);
        assertTrue(result instanceof IterableSortedMap);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        assertEquals("v", result.get("k"));
    }


    @Test(expected = NullPointerException.class)
    public void testIterableSortedMapNullThrows() {
        MapUtils.iterableSortedMap(null);
    }


    @Test
    public void testLazySortedMapWithTransformer() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final Transformer<String, String> transformer = new Transformer<String, String>() {
            public String transform(final String input) {
                return "T:" + input;
            }
        };
        final SortedMap<String, String> result = MapUtils.lazySortedMap(map, transformer);
        assertEquals("T:key", result.get("key"));
        assertEquals("T:key", map.get("key"));
    }


    @Test
    public void testPopulateMapWithKeyTransformerOnly() {
        final Map<String, String> map = new HashMap<String, String>();
        final java.util.List<String> elements = java.util.Arrays.asList("a", "b");
        MapUtils.populateMap(map, elements, TransformerUtils.<String>nopTransformer());
        assertEquals("a", map.get("a"));
        assertEquals("b", map.get("b"));
        assertEquals(2, map.size());
    }


    @Test
    public void testPopulateMapWithBothTransformers() {
        final Map<String, Integer> map = new HashMap<String, Integer>();
        final java.util.List<String> elements = java.util.Arrays.asList("ab", "cde");
        final Transformer<String, String> keyTransformer = new Transformer<String, String>() {
            public String transform(final String input) {
                return input.toUpperCase();
            }
        };
        final Transformer<String, Integer> valueTransformer = new Transformer<String, Integer>() {
            public Integer transform(final String input) {
                return Integer.valueOf(input.length());
            }
        };
        MapUtils.populateMap(map, elements, keyTransformer, valueTransformer);
        assertEquals(Integer.valueOf(2), map.get("AB"));
        assertEquals(Integer.valueOf(3), map.get("CDE"));
        assertEquals(2, map.size());
    }


    @Test
    public void testPopulateMultiMapWithKeyTransformerOnly() {
        final MultiValueMap<String, String> map = MapUtils.multiValueMap(new HashMap<String, Collection<String>>());
        final java.util.List<String> elements = java.util.Arrays.asList("a", "b");
        MapUtils.populateMap(map, elements, TransformerUtils.<String>nopTransformer());
        assertTrue(map.containsValue("a", "a"));
        assertTrue(map.containsValue("b", "b"));
    }


    @Test
    public void testPopulateMultiMapWithBothTransformers() {
        final MultiValueMap<String, Integer> map = MapUtils.multiValueMap(new HashMap<String, Collection<Integer>>());
        final java.util.List<String> elements = java.util.Arrays.asList("ab", "cde");
        final Transformer<String, String> keyTransformer = new Transformer<String, String>() {
            public String transform(final String input) {
                return input.toUpperCase();
            }
        };
        final Transformer<String, Integer> valueTransformer = new Transformer<String, Integer>() {
            public Integer transform(final String input) {
                return Integer.valueOf(input.length());
            }
        };
        MapUtils.populateMap(map, elements, keyTransformer, valueTransformer);
        assertTrue(map.containsValue("AB", Integer.valueOf(2)));
        assertTrue(map.containsValue("CDE", Integer.valueOf(3)));
    }


    @Test
    public void testPutAllMapEntryArray() {
        final Map<String, String> map = new HashMap<String, String>();
        final Object[] array = new Object[] {
            new java.util.AbstractMap.SimpleEntry<String, String>("a", "1"),
            new java.util.AbstractMap.SimpleEntry<String, String>("b", "2")
        };
        final Map<String, String> result = MapUtils.putAll(map, array);
        assertSame(map, result);
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
        assertEquals(2, map.size());
    }


    @Test
    public void testPutAllSingleElementAlternatingArray() {
        final Map<String, String> map = new HashMap<String, String>();
        final Object[] array = new Object[] { "onlyKey" };
        final Map<String, String> result = MapUtils.putAll(map, array);
        assertSame(map, result);
        assertTrue(map.isEmpty());
    }


    @Test
    public void testGetNumberParsesNumericString() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("numStr", "42");
        final Number result = MapUtils.getNumber(map, "numStr");
        assertNotNull(result);
        assertEquals(42, result.intValue());
    }


    @Test
    public void testGetNumberNonNumberNonStringReturnsNull() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("other", new Object());
        assertNull(MapUtils.getNumber(map, "other"));
    }


    @Test
    public void testIterableMapWrapsPlainMapDelegation() {
        final Map<String, String> map = new HashMap<String, String>();
        final IterableMap<String, String> result = MapUtils.iterableMap(map);
        assertNotNull(result);
        assertTrue(result instanceof IterableMap);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        assertEquals("v", result.get("k"));
    }


    @Test
    public void testIterableSortedMapWrapsPlainMapDelegation() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final IterableSortedMap<String, String> result = MapUtils.iterableSortedMap(map);
        assertNotNull(result);
        assertTrue(result instanceof IterableSortedMap);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        assertEquals("v", result.get("k"));
    }


    @Test
    public void testPutAllObjectArrayShortSubArrayThrows() {
        final Map<String, String> map = new HashMap<String, String>();
        final Object[] array = new Object[] { new Object[] { "a", "1" }, new Object[] { "b" } };
        try {
            MapUtils.putAll(map, array);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Invalid array element: 1"));
        }
    }


    @Test
    public void testPutAllNullArrayReturnsMap() {
        final Map<String, String> map = new HashMap<String, String>();
        final Map<String, String> result = MapUtils.putAll(map, null);
        assertSame(map, result);
        assertTrue(map.isEmpty());
    }


    @Test
    public void testIterableSortedMapWrapsPlainMapDelegationFixed() {
        final SortedMap<String, String> map = new TreeMap<String, String>();
        final IterableSortedMap<String, String> result = MapUtils.iterableSortedMap(map);
        assertNotNull(result);
        assertTrue(result instanceof IterableSortedMap);
        result.put("k", "v");
        assertEquals("v", map.get("k"));
        assertEquals("v", result.get("k"));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

