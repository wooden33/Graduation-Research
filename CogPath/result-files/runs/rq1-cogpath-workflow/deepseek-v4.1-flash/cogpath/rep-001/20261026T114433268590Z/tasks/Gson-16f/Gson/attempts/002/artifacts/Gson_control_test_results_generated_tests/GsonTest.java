package com.google.gson;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import com.google.gson.FieldNamingPolicy;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import com.google.gson.JsonSyntaxException;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.GsonBuilder;

public class GsonTest {


    @Test
    public void testDefaultConstructorAccessors() {
        Gson gson = new Gson();
        assertNotNull(gson.excluder());
        assertEquals(FieldNamingPolicy.IDENTITY, gson.fieldNamingStrategy());
        assertFalse(gson.serializeNulls());
        assertTrue(gson.htmlSafe());
    }


    @Test
    public void testToJsonNullObject() {
        Gson gson = new Gson();
        assertEquals("null", gson.toJson((Object) null));
    }


    @Test
    public void testToJsonString() {
        Gson gson = new Gson();
        assertEquals("\"hello\"", gson.toJson("hello"));
    }


    @Test
    public void testToJsonTreeNull() {
        Gson gson = new Gson();
        JsonElement element = gson.toJsonTree(null);
        assertTrue(element.isJsonNull());
    }


    @Test
    public void testToJsonTreeNonNull() {
        Gson gson = new Gson();
        JsonElement element = gson.toJsonTree(42);
        assertTrue(element.isJsonPrimitive());
        assertEquals(42, element.getAsInt());
    }


    @Test
    public void testToJsonWithType() {
        Gson gson = new Gson();
        java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<java.util.List<String>>() {}.getType();
        java.util.List<String> list = new java.util.ArrayList<String>();
        list.add("a");
        list.add("b");
        assertEquals("[\"a\",\"b\"]", gson.toJson(list, listType));
    }


    @Test
    public void testToJsonAppendableNull() {
        Gson gson = new Gson();
        StringBuilder sb = new StringBuilder();
        gson.toJson(null, sb);
        assertEquals("null", sb.toString());
    }


    @Test
    public void testToJsonAppendableNonNull() {
        Gson gson = new Gson();
        StringBuilder sb = new StringBuilder();
        gson.toJson("abc", sb);
        assertEquals("\"abc\"", sb.toString());
    }


    @Test
    public void testToJsonJsonElement() {
        Gson gson = new Gson();
        JsonElement element = new JsonPrimitive("x");
        assertEquals("\"x\"", gson.toJson(element));
    }


    @Test
    public void testToJsonJsonElementAppendable() {
        Gson gson = new Gson();
        StringBuilder sb = new StringBuilder();
        gson.toJson(new JsonPrimitive(5), sb);
        assertEquals("5", sb.toString());
    }


    @Test
    public void testNewJsonWriterAndReader() throws Exception {
        Gson gson = new Gson();
        java.io.StringWriter sw = new java.io.StringWriter();
        com.google.gson.stream.JsonWriter writer = gson.newJsonWriter(sw);
        assertNotNull(writer);
        com.google.gson.stream.JsonReader reader = gson.newJsonReader(new java.io.StringReader("{}"));
        assertNotNull(reader);
    }


    @Test
    public void testFromJsonNullString() {
        Gson gson = new Gson();
        assertNull(gson.fromJson((String) null, String.class));
    }


    @Test
    public void testFromJsonStringClass() {
        Gson gson = new Gson();
        Integer value = gson.fromJson("42", Integer.class);
        assertEquals(Integer.valueOf(42), value);
    }


    @Test
    public void testFromJsonStringType() {
        Gson gson = new Gson();
        java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<java.util.List<String>>() {}.getType();
        java.util.List<String> list = gson.fromJson("[\"a\",\"b\"]", listType);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
    }


    @Test
    public void testFromJsonReaderClass() {
        Gson gson = new Gson();
        Integer value = gson.fromJson(new java.io.StringReader("7"), Integer.class);
        assertEquals(Integer.valueOf(7), value);
    }


    @Test
    public void testFromJsonReaderType() {
        Gson gson = new Gson();
        java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<java.util.List<Integer>>() {}.getType();
        java.util.List<Integer> list = gson.fromJson(new java.io.StringReader("[1,2,3]"), listType);
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
    }


    @Test
    public void testFromJsonJsonElementClass() {
        Gson gson = new Gson();
        Integer value = gson.fromJson(new JsonPrimitive(99), Integer.class);
        assertEquals(Integer.valueOf(99), value);
    }


    @Test
    public void testFromJsonJsonElementNull() {
        Gson gson = new Gson();
        assertNull(gson.fromJson((JsonElement) null, String.class));
    }


    @Test
    public void testFromJsonEmptyReader() {
        Gson gson = new Gson();
        com.google.gson.stream.JsonReader reader = new com.google.gson.stream.JsonReader(new java.io.StringReader(""));
        Object result = gson.fromJson(reader, String.class);
        assertNull(result);
    }


    @Test(expected = JsonSyntaxException.class)
    public void testFromJsonMalformed() {
        Gson gson = new Gson();
        com.google.gson.stream.JsonReader reader = new com.google.gson.stream.JsonReader(new java.io.StringReader("{invalid"));
        gson.fromJson(reader, java.util.Map.class);
    }


    @Test
    public void testGetAdapterClass() {
        Gson gson = new Gson();
        TypeAdapter<String> adapter = gson.getAdapter(String.class);
        assertNotNull(adapter);
        // second call should hit the cache
        assertSame(adapter, gson.getAdapter(String.class));
    }


    @Test
    public void testGetDelegateAdapter() {
        final TypeAdapterFactory[] captured = new TypeAdapterFactory[1];
        TypeAdapterFactory factory = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                captured[0] = this;
                return null;
            }
        };
        Gson gson = new GsonBuilder().registerTypeAdapterFactory(factory).create();
        TypeAdapter<String> adapter = gson.getDelegateAdapter(factory, com.google.gson.reflect.TypeToken.get(String.class));
        assertNotNull(adapter);
    }


    @Test
    public void testCheckValidFloatingPointInvalid() {
        try {
            Gson.checkValidFloatingPoint(Double.NaN);
            fail("Expected IllegalArgumentException for NaN");
        } catch (IllegalArgumentException expected) {
        }
        try {
            Gson.checkValidFloatingPoint(Double.POSITIVE_INFINITY);
            fail("Expected IllegalArgumentException for Infinity");
        } catch (IllegalArgumentException expected) {
        }
        // valid value should not throw
        Gson.checkValidFloatingPoint(1.5);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testSerializeNaNThrows() {
        Gson gson = new Gson();
        gson.toJson(Double.NaN);
    }


    @Test
    public void testSerializeSpecialFloatingPointValues() {
        Gson gson = new GsonBuilder().serializeSpecialFloatingPointValues().create();
        assertEquals("NaN", gson.toJson(Double.NaN));
        assertEquals("Infinity", gson.toJson(Double.POSITIVE_INFINITY));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testSerializeFloatNaNThrows() {
        Gson gson = new Gson();
        gson.toJson(Float.NaN);
    }


    @Test
    public void testSerializeNullDoubleAndFloat() {
        Gson gson = new Gson();
        assertEquals("null", gson.toJson((Double) null));
        assertEquals("null", gson.toJson((Float) null));
    }


    @Test
    public void testLongSerializationPolicyString() {
        Gson gson = new GsonBuilder().setLongSerializationPolicy(LongSerializationPolicy.STRING).create();
        assertEquals("\"123\"", gson.toJson(123L));
        Long value = gson.fromJson("\"456\"", Long.class);
        assertEquals(Long.valueOf(456L), value);
    }


    @Test(expected = JsonSyntaxException.class)
    public void testFromJsonNotFullyConsumed() {
        Gson gson = new Gson();
        gson.fromJson(new java.io.StringReader("1 2"), Integer.class);
    }


    @Test
    public void testGetDelegateAdapterUnregisteredFactory() {
        Gson gson = new Gson();
        TypeAdapterFactory unregistered = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                return null;
            }
        };
        TypeAdapter<Object> adapter = gson.getDelegateAdapter(
            unregistered, com.google.gson.reflect.TypeToken.get(Object.class));
        assertNotNull(adapter);
    }


    @Test
    public void testAtomicLongAndArray() {
        Gson gson = new Gson();
        java.util.concurrent.atomic.AtomicLong al = new java.util.concurrent.atomic.AtomicLong(5L);
        assertEquals("5", gson.toJson(al));
        java.util.concurrent.atomic.AtomicLong al2 = gson.fromJson("7", java.util.concurrent.atomic.AtomicLong.class);
        assertEquals(7L, al2.get());
    
        java.util.concurrent.atomic.AtomicLongArray arr = new java.util.concurrent.atomic.AtomicLongArray(new long[]{1L, 2L, 3L});
        assertEquals("[1,2,3]", gson.toJson(arr));
        java.util.concurrent.atomic.AtomicLongArray arr2 = gson.fromJson("[4,5,6]", java.util.concurrent.atomic.AtomicLongArray.class);
        assertEquals(3, arr2.length());
        assertEquals(4L, arr2.get(0));
        assertEquals(5L, arr2.get(1));
        assertEquals(6L, arr2.get(2));
    }


    @Test
    public void testFromJsonReaderIOExceptionWrapped() {
        Gson gson = new Gson();
        java.io.Reader throwingReader = new java.io.Reader() {
            @Override public int read(char[] cbuf, int off, int len) throws java.io.IOException {
                throw new java.io.IOException("boom");
            }
            @Override public void close() {}
        };
        com.google.gson.stream.JsonReader reader = new com.google.gson.stream.JsonReader(throwingReader);
        try {
            gson.fromJson(reader, String.class);
            fail("Expected JsonSyntaxException");
        } catch (JsonSyntaxException expected) {
            assertTrue(expected.getCause() instanceof java.io.IOException);
        }
    }


    @Test
    public void testToJsonAppendableNullSrc() {
        Gson gson = new Gson();
        StringBuilder sb = new StringBuilder();
        gson.toJson((Object) null, sb);
        assertEquals("null", sb.toString());
    }


    @Test
    public void testToJsonAppendableNonNullSrc() {
        Gson gson = new Gson();
        StringBuilder sb = new StringBuilder();
        gson.toJson(Integer.valueOf(7), sb);
        assertEquals("7", sb.toString());
    }


    @Test
    public void testNewJsonWriterNonExecutableNoPrettyPrint() throws Exception {
        Gson gson = new GsonBuilder().generateNonExecutableJson().create();
        java.io.StringWriter sw = new java.io.StringWriter();
        com.google.gson.stream.JsonWriter writer = gson.newJsonWriter(sw);
        assertNotNull(writer);
        writer.beginObject();
        writer.endObject();
        writer.flush();
        assertEquals(")]}'\n{}", sw.toString());
    }


    @Test
    public void testToJsonJsonElementWriterIOExceptionWrapped() {
        Gson gson = new Gson();
        java.io.Writer throwingWriter = new java.io.Writer() {
            @Override public void write(char[] cbuf, int off, int len) throws java.io.IOException {
                throw new java.io.IOException("write failed");
            }
            @Override public void flush() {}
            @Override public void close() {}
        };
        com.google.gson.stream.JsonWriter jw = new com.google.gson.stream.JsonWriter(throwingWriter);
        try {
            gson.toJson(new JsonPrimitive("x"), jw);
            fail("Expected JsonIOException");
        } catch (JsonIOException expected) {
            assertTrue(expected.getCause() instanceof java.io.IOException);
        }
    }


    @Test
    public void testToStringContainsConfig() {
        Gson gson = new Gson();
        String s = gson.toString();
        assertNotNull(s);
        assertTrue(s.startsWith("{serializeNulls:false"));
        assertTrue(s.contains("factories:"));
        assertTrue(s.contains("instanceCreators:"));
        assertTrue(s.endsWith("}"));
    }


    @Test
    public void testGetAdapterReentrantReturnsOngoingCall() {
        final TypeAdapter<ReentrantType> realAdapter = new TypeAdapter<ReentrantType>() {
            @Override public void write(com.google.gson.stream.JsonWriter out, ReentrantType value) throws java.io.IOException {
                out.value("ok");
            }
            @Override public ReentrantType read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                in.nextString();
                return new ReentrantType();
            }
        };
        final boolean[] reentered = new boolean[1];
        TypeAdapterFactory factory = new TypeAdapterFactory() {
            @SuppressWarnings("unchecked")
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                if (type.getRawType() == ReentrantType.class) {
                    TypeAdapter<T> inner = (TypeAdapter<T>) gson.getAdapter(type);
                    assertNotNull(inner);
                    reentered[0] = true;
                    return (TypeAdapter<T>) realAdapter;
                }
                return null;
            }
        };
        Gson gson = new GsonBuilder().registerTypeAdapterFactory(factory).create();
        TypeAdapter<ReentrantType> adapter = gson.getAdapter(ReentrantType.class);
        assertNotNull(adapter);
        assertTrue(reentered[0]);
        assertEquals("\"ok\"", gson.toJson(new ReentrantType()));
    }
    
    private static class ReentrantType {
    }


    @Test
    public void testToJsonWriterAdapterIOExceptionWrapped() {
        TypeAdapter<ThrowingType> throwingAdapter = new TypeAdapter<ThrowingType>() {
            @Override public void write(com.google.gson.stream.JsonWriter out, ThrowingType value) throws java.io.IOException {
                throw new java.io.IOException("write failed");
            }
            @Override public ThrowingType read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                return new ThrowingType();
            }
        };
        Gson gson = new GsonBuilder().registerTypeAdapter(ThrowingType.class, throwingAdapter).create();
        java.io.StringWriter sw = new java.io.StringWriter();
        com.google.gson.stream.JsonWriter jw = new com.google.gson.stream.JsonWriter(sw);
        try {
            gson.toJson(new ThrowingType(), ThrowingType.class, jw);
            fail("Expected JsonIOException");
        } catch (JsonIOException expected) {
            assertTrue(expected.getCause() instanceof java.io.IOException);
        }
    }
    
    private static class ThrowingType {
    }


    @Test
    public void testFromJsonIllegalStateWrapped() {
        TypeAdapter<IllegalStateType> adapter = new TypeAdapter<IllegalStateType>() {
            @Override public void write(com.google.gson.stream.JsonWriter out, IllegalStateType value) throws java.io.IOException {
                out.value("x");
            }
            @Override public IllegalStateType read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                throw new IllegalStateException("bad state");
            }
        };
        Gson gson = new GsonBuilder().registerTypeAdapter(IllegalStateType.class, adapter).create();
        com.google.gson.stream.JsonReader reader =
            new com.google.gson.stream.JsonReader(new java.io.StringReader("\"x\""));
        try {
            gson.fromJson(reader, IllegalStateType.class);
            fail("Expected JsonSyntaxException");
        } catch (JsonSyntaxException expected) {
            assertTrue(expected.getCause() instanceof IllegalStateException);
        }
    }
    
    private static class IllegalStateType {
    }


    


    @Test
    public void testGetDelegateAdapterReturnsCandidate() {
        TypeAdapterFactory skipPast = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                return null;
            }
        };
        Gson gson = new GsonBuilder().registerTypeAdapterFactory(skipPast).create();
        TypeAdapter<String> adapter = gson.getDelegateAdapter(skipPast, com.google.gson.reflect.TypeToken.get(String.class));
        assertNotNull(adapter);
        try {
            java.io.StringWriter sw = new java.io.StringWriter();
            com.google.gson.stream.JsonWriter writer = new com.google.gson.stream.JsonWriter(sw);
            adapter.write(writer, "hello");
            writer.flush();
            assertEquals("\"hello\"", sw.toString());
        } catch (java.io.IOException e) {
            fail("Unexpected IOException: " + e);
        }
    }


    @Test
    public void testGetAdapterNullTypeToken() {
        Gson gson = new Gson();
        try {
            gson.getAdapter((com.google.gson.reflect.TypeToken) null);
            fail("Expected NullPointerException for null TypeToken");
        } catch (NullPointerException expected) {
            // expected: null TypeToken is not supported
        }
    }


    @Test
    public void testGetAdapterReentrantLoopExhaustsThrows() throws Exception {
        final boolean[] innerThrew = new boolean[1];
        final TypeAdapterFactory reentrant = new TypeAdapterFactory() {
            @SuppressWarnings("unchecked")
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                if (type.getRawType() == OuterType.class) {
                    try {
                        gson.getAdapter(com.google.gson.reflect.TypeToken.get(InnerType.class));
                    } catch (IllegalArgumentException e) {
                        innerThrew[0] = e.getMessage().contains("GSON cannot handle");
                    }
                    return (TypeAdapter<T>) new TypeAdapter<OuterType>() {
                        @Override public void write(com.google.gson.stream.JsonWriter out, OuterType value) throws java.io.IOException {
                            out.value("ok");
                        }
                        @Override public OuterType read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                            in.nextString();
                            return new OuterType();
                        }
                    };
                }
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(reentrant));
    
        TypeAdapter<OuterType> adapter = gson.getAdapter(OuterType.class);
        assertNotNull(adapter);
        assertTrue(innerThrew[0]);
    }
    
    private static class OuterType {
    }
    
    private static class InnerType {
    }


    @Test
    public void testGetAdapterReentrantInnerSucceeds() throws Exception {
        final TypeAdapter<InnerOk> innerAdapter = new TypeAdapter<InnerOk>() {
            @Override public void write(com.google.gson.stream.JsonWriter out, InnerOk value) throws java.io.IOException {
                out.value("inner");
            }
            @Override public InnerOk read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                in.nextString();
                return new InnerOk();
            }
        };
        final boolean[] innerResolved = new boolean[1];
        TypeAdapterFactory factory = new TypeAdapterFactory() {
            @SuppressWarnings("unchecked")
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                if (type.getRawType() == OuterOk.class) {
                    TypeAdapter<InnerOk> inner = gson.getAdapter(InnerOk.class);
                    assertNotNull(inner);
                    innerResolved[0] = true;
                    return (TypeAdapter<T>) new TypeAdapter<OuterOk>() {
                        @Override public void write(com.google.gson.stream.JsonWriter out, OuterOk value) throws java.io.IOException {
                            out.value("outer");
                        }
                        @Override public OuterOk read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                            in.nextString();
                            return new OuterOk();
                        }
                    };
                }
                if (type.getRawType() == InnerOk.class) {
                    return (TypeAdapter<T>) innerAdapter;
                }
                return null;
            }
        };
        Gson gson = new GsonBuilder().registerTypeAdapterFactory(factory).create();
        TypeAdapter<OuterOk> adapter = gson.getAdapter(OuterOk.class);
        assertNotNull(adapter);
        assertTrue(innerResolved[0]);
        assertEquals("\"outer\"", gson.toJson(new OuterOk()));
        assertEquals("\"inner\"", gson.toJson(new InnerOk()));
    }
    
    private static class OuterOk {
    }
    
    private static class InnerOk {
    }


    @Test
    public void testGetDelegateAdapterSkipPastIsLastThrows() throws Exception {
        TypeAdapterFactory skipPast = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(skipPast));
    
        try {
            gson.getDelegateAdapter(skipPast, com.google.gson.reflect.TypeToken.get(String.class));
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("GSON cannot serialize"));
        }
    }


    @Test
    public void testNewJsonWriterPrettyPrinting() throws Exception {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        java.io.StringWriter sw = new java.io.StringWriter();
        com.google.gson.stream.JsonWriter writer = gson.newJsonWriter(sw);
        writer.beginObject();
        writer.name("a").value(1);
        writer.endObject();
        writer.flush();
        String out = sw.toString();
        assertTrue(out.contains("\n"));
        assertTrue(out.contains("  \"a\""));
    }


    @Test
    public void testNewJsonWriterCompact() throws Exception {
        Gson gson = new Gson();
        java.io.StringWriter sw = new java.io.StringWriter();
        com.google.gson.stream.JsonWriter writer = gson.newJsonWriter(sw);
        writer.beginObject();
        writer.name("a").value(1);
        writer.endObject();
        writer.flush();
        assertEquals("{\"a\":1}", sw.toString());
    }


    @Test
    public void testGetDelegateAdapterNoCandidateThrows() throws Exception {
        TypeAdapterFactory skipPast = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(skipPast));
    
        com.google.gson.reflect.TypeToken<?> token =
            com.google.gson.reflect.TypeToken.get(UnhandledType.class);
        try {
            gson.getDelegateAdapter(skipPast, token);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("GSON cannot serialize"));
        }
    }
    
    private interface UnhandledType {
    }


    @Test
    public void testGetAdapterNoFactoryHandlesType() throws Exception {
        TypeAdapterFactory noOpFactory = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(noOpFactory));
    
        com.google.gson.reflect.TypeToken<?> token =
            com.google.gson.reflect.TypeToken.get(String.class);
        try {
            gson.getAdapter(token);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("GSON cannot handle"));
        }
        // Second call must also throw (thread-local was cleaned up, no leak)
        try {
            gson.getAdapter(token);
            fail("Expected IllegalArgumentException on second call");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("GSON cannot handle"));
        }
    }


    @Test
    public void testGetDelegateAdapterNoCandidateThrowsFixed() throws Exception {
        TypeAdapterFactory skipPast = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(skipPast));
    
        com.google.gson.reflect.TypeToken<?> token =
            com.google.gson.reflect.TypeToken.get(UnhandledTypeFixed.class);
        try {
            gson.getDelegateAdapter(skipPast, token);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("GSON cannot serialize"));
        }
    }
    
    private interface UnhandledTypeFixed {
    }


    @Test
    public void testGetDelegateAdapterNoCandidateAfterSkipPastThrows() throws Exception {
        TypeAdapterFactory skipPast = new TypeAdapterFactory() {
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(skipPast));
    
        try {
            gson.getDelegateAdapter(skipPast, com.google.gson.reflect.TypeToken.get(UnhandledDelegateType.class));
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("GSON cannot serialize"));
        }
    }
    
    private interface UnhandledDelegateType {
    }


    @Test
    public void testGetAdapterReentrantNoFactoryThrowsFixed() throws Exception {
        final boolean[] innerThrew = new boolean[1];
        final boolean[] innerMessageOk = new boolean[1];
        TypeAdapterFactory factory = new TypeAdapterFactory() {
            @SuppressWarnings("unchecked")
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                if (type.getRawType() == ReentrantOuterFixed.class) {
                    try {
                        gson.getAdapter(com.google.gson.reflect.TypeToken.get(ReentrantInnerFixed.class));
                    } catch (IllegalArgumentException e) {
                        innerThrew[0] = true;
                        innerMessageOk[0] = e.getMessage() != null
                            && e.getMessage().contains("GSON cannot handle");
                    }
                    return (TypeAdapter<T>) new TypeAdapter<ReentrantOuterFixed>() {
                        @Override public void write(com.google.gson.stream.JsonWriter out, ReentrantOuterFixed value) throws java.io.IOException {
                            out.value("ok");
                        }
                        @Override public ReentrantOuterFixed read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                            in.nextString();
                            return new ReentrantOuterFixed();
                        }
                    };
                }
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(factory));
    
        TypeAdapter<ReentrantOuterFixed> adapter = gson.getAdapter(ReentrantOuterFixed.class);
        assertNotNull(adapter);
        assertTrue(innerThrew[0]);
        assertTrue(innerMessageOk[0]);
    }
    
    private static class ReentrantOuterFixed {
    }
    
    private static class ReentrantInnerFixed {
    }


    @Test
    public void testGetAdapterReentrantNoFactoryThrows() throws Exception {
        final boolean[] innerThrew = new boolean[1];
        final boolean[] innerMessageOk = new boolean[1];
        TypeAdapterFactory factory = new TypeAdapterFactory() {
            @SuppressWarnings("unchecked")
            public <T> TypeAdapter<T> create(Gson gson, com.google.gson.reflect.TypeToken<T> type) {
                if (type.getRawType() == ReentrantOuter.class) {
                    try {
                        gson.getAdapter(com.google.gson.reflect.TypeToken.get(ReentrantInner.class));
                    } catch (IllegalArgumentException e) {
                        innerThrew[0] = true;
                        innerMessageOk[0] = e.getMessage() != null
                            && e.getMessage().contains("GSON cannot handle");
                    }
                    return (TypeAdapter<T>) new TypeAdapter<ReentrantOuter>() {
                        @Override public void write(com.google.gson.stream.JsonWriter out, ReentrantOuter value) throws java.io.IOException {
                            out.value("ok");
                        }
                        @Override public ReentrantOuter read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
                            in.nextString();
                            return new ReentrantOuter();
                        }
                    };
                }
                return null;
            }
        };
        Gson gson = new Gson();
        java.lang.reflect.Field factoriesField = Gson.class.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        factoriesField.set(gson, java.util.Collections.singletonList(factory));
    
        TypeAdapter<ReentrantOuter> adapter = gson.getAdapter(ReentrantOuter.class);
        assertNotNull(adapter);
        assertTrue(innerThrew[0]);
        assertTrue(innerMessageOk[0]);
    }
    
    private static class ReentrantOuter {
    }
    
    private static class ReentrantInner {
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

