package com.google.gson.internal.bind;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.google.gson.JsonNull;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.google.gson.JsonArray;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.google.gson.JsonArray;
import java.io.IOException;

public class JsonTreeReaderTest {


    @Test
    public void testStringPrimitive() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("hello"));
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("hello", reader.nextString());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testBooleanPrimitive() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        assertEquals(JsonToken.BOOLEAN, reader.peek());
        assertTrue(reader.nextBoolean());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testNumberPrimitive() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(JsonToken.NUMBER, reader.peek());
        assertEquals(42, reader.nextInt());
    
        reader = new JsonTreeReader(new JsonPrimitive(42L));
        assertEquals(42L, reader.nextLong());
    
        reader = new JsonTreeReader(new JsonPrimitive(42.5));
        assertEquals(42.5, reader.nextDouble(), 0.0);
    }


    @Test
    public void testNullPrimitive() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(JsonNull.INSTANCE);
        assertEquals(JsonToken.NULL, reader.peek());
        reader.nextNull();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testEmptyArray() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonArray());
        assertEquals(JsonToken.BEGIN_ARRAY, reader.peek());
        reader.beginArray();
        assertFalse(reader.hasNext());
        assertEquals(JsonToken.END_ARRAY, reader.peek());
        reader.endArray();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testNonEmptyArray() throws IOException {
        JsonArray array = new JsonArray();
        array.add("a");
        array.add(1);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertTrue(reader.hasNext());
        assertEquals("$[0]", reader.getPath());
        assertEquals("a", reader.nextString());
        assertEquals("$[1]", reader.getPath());
        assertEquals(1, reader.nextInt());
        assertFalse(reader.hasNext());
        reader.endArray();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testEmptyObject() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonObject());
        assertEquals(JsonToken.BEGIN_OBJECT, reader.peek());
        reader.beginObject();
        assertFalse(reader.hasNext());
        assertEquals(JsonToken.END_OBJECT, reader.peek());
        reader.endObject();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testNonEmptyObject() throws IOException {
        JsonObject object = new JsonObject();
        object.addProperty("name", "value");
        object.addProperty("num", 5);
        JsonTreeReader reader = new JsonTreeReader(object);
        reader.beginObject();
        assertTrue(reader.hasNext());
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals("name", reader.nextName());
        assertEquals("$.name", reader.getPath());
        assertEquals("value", reader.nextString());
        assertEquals("num", reader.nextName());
        assertEquals(5, reader.nextInt());
        assertFalse(reader.hasNext());
        reader.endObject();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextStringWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextString();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextBooleanWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.nextBoolean();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextNullWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.nextNull();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextDoubleWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextDouble();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextLongWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextLong();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextIntWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextInt();
    }


    @Test(expected = IllegalStateException.class)
    public void testBeginArrayWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.beginArray();
    }


    @Test(expected = IllegalStateException.class)
    public void testEndArrayWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.endArray();
    }


    @Test(expected = IllegalStateException.class)
    public void testBeginObjectWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.beginObject();
    }


    @Test(expected = IllegalStateException.class)
    public void testEndObjectWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.endObject();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextNameWrongToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.nextName();
    }


    @Test(expected = IllegalStateException.class)
    public void testClose() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("str"));
        reader.close();
        reader.peek();
    }


    @Test
    public void testSkipValueNonName() throws IOException {
        JsonArray array = new JsonArray();
        array.add("a");
        array.add("b");
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        reader.skipValue();
        assertEquals("b", reader.nextString());
        reader.endArray();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testPromoteNameToValue() throws IOException {
        JsonObject object = new JsonObject();
        object.addProperty("key", "value");
        JsonTreeReader reader = new JsonTreeReader(object);
        reader.beginObject();
        assertEquals(JsonToken.NAME, reader.peek());
        reader.promoteNameToValue();
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("key", reader.nextString());
        assertEquals("value", reader.nextString());
        reader.endObject();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testToString() {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("x"));
        assertEquals("JsonTreeReader", reader.toString());
    }


    @Test(expected = NumberFormatException.class)
    public void testNextDoubleNaNNotLenient() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(Double.NaN));
        reader.nextDouble();
    }


    @Test
    public void testNextDoubleNaNLenient() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(Double.NaN));
        reader.setLenient(true);
        assertTrue(Double.isNaN(reader.nextDouble()));
    }


    @Test(expected = NumberFormatException.class)
    public void testNextDoubleInfiniteNotLenient() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(Double.POSITIVE_INFINITY));
        reader.nextDouble();
    }


    @Test
    public void testNestedPath() throws IOException {
        JsonObject inner = new JsonObject();
        inner.addProperty("k", "v");
        JsonArray array = new JsonArray();
        array.add(inner);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        reader.beginObject();
        assertEquals("k", reader.nextName());
        assertEquals("$[0].k", reader.getPath());
        assertEquals("v", reader.nextString());
        reader.endObject();
        reader.endArray();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testStackGrowth() throws IOException {
        JsonElement current = new JsonPrimitive("leaf");
        for (int i = 0; i < 40; i++) {
            JsonArray arr = new JsonArray();
            arr.add(current);
            current = arr;
        }
        JsonTreeReader reader = new JsonTreeReader(current);
        for (int i = 0; i < 40; i++) {
            reader.beginArray();
        }
        assertEquals("leaf", reader.nextString());
        for (int i = 0; i < 40; i++) {
            reader.endArray();
        }
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testSkipValueName() throws IOException {
        JsonObject object = new JsonObject();
        object.addProperty("a", "b");
        object.addProperty("c", "d");
        JsonTreeReader reader = new JsonTreeReader(object);
        reader.beginObject();
        assertEquals(JsonToken.NAME, reader.peek());
        reader.skipValue();
        // skipValue() on a NAME pushes the skipped value onto the stack; consume it
        // so the reader advances to the next name.
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("b", reader.nextString());
        assertEquals("c", reader.nextName());
        assertEquals("d", reader.nextString());
        reader.endObject();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testPeekNumberPrimitive() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(JsonToken.NUMBER, reader.peek());
    }


    @Test
    public void testGetPathObjectWithName() throws IOException {
        JsonObject object = new JsonObject();
        object.addProperty("name", "value");
        JsonTreeReader reader = new JsonTreeReader(object);
        reader.beginObject();
        assertEquals("name", reader.nextName());
        assertEquals("$.name", reader.getPath());
    }


    @Test
    public void testGetPathArrayIndex() throws IOException {
        JsonArray array = new JsonArray();
        array.add("a");
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals("$[0]", reader.getPath());
    }


    @Test
    public void testNextDoubleNestedIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add(1.5);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(1.5, reader.nextDouble(), 0.0);
        assertEquals("$[1]", reader.getPath());
    }


    @Test(expected = NumberFormatException.class)
    public void testNextDoubleNaNThrows() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(Double.NaN));
        reader.nextDouble();
    }


    @Test
    public void testSkipValueTopLevelPrimitive() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("x"));
        reader.skipValue();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextStringWrongTokenBoolean() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextString();
    }


    @Test
    public void testNextLongNestedIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add(42L);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(42L, reader.nextLong());
        assertEquals("$[1]", reader.getPath());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextIntWrongTokenBoolean() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextInt();
    }


    @Test
    public void testNextBooleanNestedIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add(true);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertTrue(reader.nextBoolean());
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testNextBooleanTopLevel() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        assertTrue(reader.nextBoolean());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testNextNullNestedIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add(JsonNull.INSTANCE);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        reader.nextNull();
        assertEquals("$[1]", reader.getPath());
    }


    @Test(expected = AssertionError.class)
    public void testPeekPrimitiveNeitherStringBooleanNumber() throws IOException {
        JsonElement weird = new JsonElement() {
            @Override public JsonElement deepCopy() { return this; }
        };
        JsonTreeReader reader = new JsonTreeReader(weird);
        reader.peek();
    }


    @Test
    public void testPeekNumberInsideArrayReturnsNumber() throws IOException {
        JsonArray array = new JsonArray();
        array.add(42);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
    }


    @Test
    public void testGetPathObjectWithNullName() throws IOException {
        JsonObject object = new JsonObject();
        object.addProperty("name", "value");
        JsonTreeReader reader = new JsonTreeReader(object);
        reader.beginObject();
        assertEquals("$.", reader.getPath());
    }


    @Test
    public void testGetPathObjectWithoutIterator() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonObject());
        assertEquals("$", reader.getPath());
    }


    @Test(expected = NumberFormatException.class)
    public void testNextDoubleNaNNotLenientThrows() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(Double.NaN));
        reader.nextDouble();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextDoubleWrongTokenBoolean() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextDouble();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextStringWrongTokenBooleanThrows() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextString();
    }


    @Test
    public void testNextStringNestedIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add("a");
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals("a", reader.nextString());
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testNextLongNestedIncrementsPathIndex() throws IOException {
        JsonArray array = new JsonArray();
        array.add(42L);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(42L, reader.nextLong());
        assertEquals("$[1]", reader.getPath());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextLongWrongTokenBooleanThrows() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextLong();
    }


    @Test
    public void testNextIntTopLevelNoPathIncrement() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(42, reader.nextInt());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testPeekPrimitiveCharacterReturnsString() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(Character.valueOf('c')));
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("c", reader.nextString());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testPeekNumberPrimitiveReturnsNumber() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(JsonToken.NUMBER, reader.peek());
    }


    @Test
    public void testGetPathArrayWithoutIterator() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonArray());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testNextDoubleTopLevelNoPathIncrement() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(1.5));
        assertEquals(1.5, reader.nextDouble(), 0.0);
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testNextStringNestedIncrementsPathIndex() throws IOException {
        JsonArray array = new JsonArray();
        array.add("a");
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals("a", reader.nextString());
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testNextStringTopLevelNoPathIncrement() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("x"));
        assertEquals("x", reader.nextString());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testNextLongTopLevelNoPathIncrement() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42L));
        assertEquals(42L, reader.nextLong());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextIntWrongTokenThrows() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextInt();
    }


    @Test
    public void testNextIntNestedIncrementsPathIndex() throws IOException {
        JsonArray array = new JsonArray();
        array.add(42);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(42, reader.nextInt());
        assertEquals("$[1]", reader.getPath());
    }


    @Test(expected = AssertionError.class)
    public void testPeekPrimitiveNotStringBooleanNumberThrows() throws IOException {
        JsonElement weird = new JsonElement() {
            @Override public JsonElement deepCopy() { return this; }
        };
        JsonTreeReader reader = new JsonTreeReader(weird);
        reader.peek();
    }


    @Test
    public void testPeekNumericPrimitiveReturnsNumber() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(JsonToken.NUMBER, reader.peek());
    }


    @Test
    public void testNextDoubleNestedFiniteIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add(1.5);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(1.5, reader.nextDouble(), 0.0);
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testNextStringNestedPopsAndIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add("a");
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals("a", reader.nextString());
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testNextStringTopLevelEmptyStackAfterPop() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("x"));
        assertEquals("x", reader.nextString());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextLongBooleanTokenThrows() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextLong();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextIntBooleanTokenThrows() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextInt();
    }


    @Test
    public void testNextIntNestedPopsAndIncrementsPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add(42);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(42, reader.nextInt());
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testPeekCharacterPrimitiveReturnsString() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(Character.valueOf('c')));
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("c", reader.nextString());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testPeekNumericPrimitiveReturnsNumberToken() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(JsonToken.NUMBER, reader.peek());
    }


    @Test
    public void testNextDoubleFiniteNestedIncrementsParentPath() throws IOException {
        JsonArray array = new JsonArray();
        array.add(1.5);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(1.5, reader.nextDouble(), 0.0);
        assertEquals("$[1]", reader.getPath());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextDoubleBooleanTokenThrowsIllegalState() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextDouble();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextStringBooleanTokenThrowsIllegalState() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextString();
    }


    @Test(expected = IllegalStateException.class)
    public void testNextLongBooleanTokenThrowsIllegalState() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextLong();
    }


    @Test
    public void testNextLongTopLevelReturnsValueAndEmptiesStack() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42L));
        assertEquals(42L, reader.nextLong());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testNextIntTopLevelReturnsValueAndEmptiesStack() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(42, reader.nextInt());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test(expected = AssertionError.class)
    public void testPeekPrimitiveNeitherStringBooleanNumberThrowsAssertion() throws IOException {
        JsonElement weird = new JsonElement() {
            @Override public JsonElement deepCopy() { return this; }
        };
        JsonTreeReader reader = new JsonTreeReader(weird);
        reader.peek();
    }


    @Test
    public void testNextDoubleTopLevelFiniteEmptiesStack() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(1.5));
        assertEquals(1.5, reader.nextDouble(), 0.0);
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testNextStringNestedIncrementsParentIndex() throws IOException {
        JsonArray array = new JsonArray();
        array.add("a");
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals("a", reader.nextString());
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testNextStringTopLevelEmptiesStack() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive("x"));
        assertEquals("x", reader.nextString());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test
    public void testNextLongNestedIncrementsParentIndex() throws IOException {
        JsonArray array = new JsonArray();
        array.add(42L);
        JsonTreeReader reader = new JsonTreeReader(array);
        reader.beginArray();
        assertEquals(42L, reader.nextLong());
        assertEquals("$[1]", reader.getPath());
    }


    @Test
    public void testNextLongTopLevelEmptiesStack() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42L));
        assertEquals(42L, reader.nextLong());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextIntBooleanTokenThrowsIllegalState() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextInt();
    }


    @Test
    public void testNextIntTopLevelEmptiesStack() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(42));
        assertEquals(42, reader.nextInt());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals("$", reader.getPath());
    }


    @Test(expected = IllegalStateException.class)
    public void testNextDoubleOnBooleanPrimitiveThrowsIllegalState() throws IOException {
        JsonTreeReader reader = new JsonTreeReader(new JsonPrimitive(true));
        reader.nextDouble();
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

