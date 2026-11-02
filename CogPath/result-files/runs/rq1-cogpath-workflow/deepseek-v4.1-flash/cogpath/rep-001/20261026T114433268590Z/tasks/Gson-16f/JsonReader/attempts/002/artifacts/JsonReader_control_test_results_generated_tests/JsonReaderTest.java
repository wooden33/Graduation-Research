package com.google.gson.stream;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;

public class JsonReaderTest {


    @Test
    public void testConstructorNullReader() {
        try {
            new JsonReader(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            assertEquals("in == null", expected.getMessage());
        }
    }


    @Test
    public void testSetAndIsLenient() {
        JsonReader reader = new JsonReader(new StringReader("[]"));
        assertFalse(reader.isLenient());
        reader.setLenient(true);
        assertTrue(reader.isLenient());
        reader.setLenient(false);
        assertFalse(reader.isLenient());
    }


    @Test
    public void testReadSimpleArray() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1,2,3]"));
        assertEquals(JsonToken.BEGIN_ARRAY, reader.peek());
        reader.beginArray();
        assertTrue(reader.hasNext());
        assertEquals(1, reader.nextInt());
        assertEquals(2, reader.nextInt());
        assertEquals(3, reader.nextInt());
        assertFalse(reader.hasNext());
        reader.endArray();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testReadSimpleObject() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":\"b\"}"));
        reader.beginObject();
        assertTrue(reader.hasNext());
        assertEquals("a", reader.nextName());
        assertEquals("b", reader.nextString());
        assertFalse(reader.hasNext());
        reader.endObject();
    }


    @Test
    public void testReadBooleanAndNull() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true,false,null]"));
        reader.beginArray();
        assertTrue(reader.nextBoolean());
        assertFalse(reader.nextBoolean());
        assertEquals(JsonToken.NULL, reader.peek());
        reader.nextNull();
        reader.endArray();
    }


    @Test
    public void testReadLongAndDouble() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1234567890123,3.14]"));
        reader.beginArray();
        assertEquals(1234567890123L, reader.nextLong());
        assertEquals(3.14, reader.nextDouble(), 0.0);
        reader.endArray();
    }


    @Test
    public void testNextStringFromNumber() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[123,1.5]"));
        reader.beginArray();
        assertEquals("123", reader.nextString());
        assertEquals("1.5", reader.nextString());
        reader.endArray();
    }


    @Test
    public void testNextIntAndLongFromString() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"42\",\"99\"]"));
        reader.beginArray();
        assertEquals(42, reader.nextInt());
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testNextIntOverflow() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1234567890123]"));
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextLongFractional() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextDoubleNaN() throws Exception {
        JsonReader strict = new JsonReader(new StringReader("[\"NaN\"]"));
        strict.beginArray();
        try {
            strict.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    
        JsonReader lenient = new JsonReader(new StringReader("[\"NaN\"]"));
        lenient.setLenient(true);
        lenient.beginArray();
        assertTrue(Double.isNaN(lenient.nextDouble()));
    }


    @Test
    public void testBeginArrayWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{}"));
        try {
            reader.beginArray();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testBeginObjectWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[]"));
        try {
            reader.beginObject();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testEndArrayAndObjectWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        reader.nextInt();
        try {
            reader.endObject();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    
        JsonReader reader2 = new JsonReader(new StringReader("{\"a\":1}"));
        reader2.beginObject();
        reader2.nextName();
        reader2.nextInt();
        try {
            reader2.endArray();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextNameWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[]"));
        reader.beginArray();
        try {
            reader.nextName();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextStringWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        try {
            reader.nextString();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextBooleanWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        try {
            reader.nextBoolean();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextNullWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        try {
            reader.nextNull();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextDoubleWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        try {
            reader.nextDouble();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextLongWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextIntWrongToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testSkipValueNested() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":{\"b\":[1,2,{\"c\":3}]},\"d\":4}"));
        reader.beginObject();
        assertEquals("a", reader.nextName());
        reader.skipValue();
        assertEquals("d", reader.nextName());
        assertEquals(4, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testSkipValueStrings() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"hello\",'world',bare]"));
        reader.setLenient(true);
        reader.beginArray();
        reader.skipValue();
        reader.skipValue();
        reader.skipValue();
        reader.endArray();
    }


    @Test
    public void testLenientSingleQuotedAndUnquoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{name:'value'}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("name", reader.nextName());
        assertEquals("value", reader.nextString());
        reader.endObject();
    }


    @Test
    public void testStrictRejectsSingleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("['a']"));
        reader.beginArray();
        try {
            reader.nextString();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testLenientNonExecutePrefix() throws Exception {
        JsonReader reader = new JsonReader(new StringReader(")]}'\n[1]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testLenientComments() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("// comment\n[1, /* block */ 2]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testLenientHashComment() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("# comment\n[1]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testLenientEqualsSeparator() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{a=1,b=>2}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        assertEquals("b", reader.nextName());
        assertEquals(2, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testLenientSemicolonSeparator() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1;2]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        assertEquals(2, reader.nextInt());
        reader.endArray();
    
        JsonReader reader2 = new JsonReader(new StringReader("{a:1;b:2}"));
        reader2.setLenient(true);
        reader2.beginObject();
        assertEquals("a", reader2.nextName());
        assertEquals(1, reader2.nextInt());
        assertEquals("b", reader2.nextName());
        assertEquals(2, reader2.nextInt());
        reader2.endObject();
    }


    @Test
    public void testLenientEmptyArrayElement() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1,,2]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        assertEquals(JsonToken.NULL, reader.peek());
        reader.nextNull();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testDoPeekNonEmptyDocumentDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("\"a\" \"b\""));
        reader.setLenient(true);
        assertEquals("a", reader.nextString());
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("b", reader.nextString());
    }


    @Test
    public void testDoPeekDanglingNameInvalidSeparator() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\" 1}"));
        reader.beginObject();
        assertEquals("a", reader.nextName());
        try {
            reader.peek();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextUnquotedValueLongLiteral() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1100; i++) {
            sb.append('a');
        }
        String literal = sb.toString();
        JsonReader reader = new JsonReader(new StringReader("[" + literal + "]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(literal, reader.nextString());
        reader.endArray();
    }


    @Test
    public void testPeekBufferedReturnsString() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        assertEquals(JsonToken.STRING, reader.peek());
    }


    @Test
    public void testPeekBeginArrayCached() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[]"));
        assertEquals(JsonToken.BEGIN_ARRAY, reader.peek());
        assertEquals(JsonToken.BEGIN_ARRAY, reader.peek());
    }


    @Test
    public void testNextIntUnquotedFractionalPrecisionLoss() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextIntBooleanThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextLongUnquotedFractionalPrecisionLoss() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextLongFromNumberFallback() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1e10]"));
        reader.beginArray();
        assertEquals(10000000000L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testSkipValueNumber() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1e10,2]"));
        reader.beginArray();
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testSkipValueSingleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("['a',2]"));
        reader.setLenient(true);
        reader.beginArray();
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testGetPathDanglingNameNull() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{}"));
        reader.beginObject();
        reader.peek();
        assertEquals("$.", reader.getPath());
    }


    @Test
    public void testNextStringBuffered() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        assertEquals("1.5", reader.nextString());
    }


    @Test
    public void testNextStringFromNumberLiteral() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1e10]"));
        reader.beginArray();
        assertEquals("1e10", reader.nextString());
        reader.endArray();
    }


    @Test
    public void testNextDoubleBufferedNaNStrict() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"NaN\"]"));
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextDoubleFromLong() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1234567890123]"));
        reader.beginArray();
        assertEquals(1234567890123.0, reader.nextDouble(), 0.0);
        assertFalse(reader.hasNext());
        reader.endArray();
    }


    @Test
    public void testDoPeekEmptyObjectNonLiteralName() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{:1}"));
        reader.setLenient(true);
        reader.beginObject();
        try {
            reader.peek();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testDoPeekNonEmptyArrayInvalidSeparator() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1 2]"));
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        try {
            reader.peek();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextUnquotedValueBufferFullEof() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1024; i++) {
            sb.append('a');
        }
        String literal = sb.toString();
        JsonReader reader = new JsonReader(new StringReader(literal));
        reader.setLenient(true);
        assertEquals(literal, reader.nextString());
    }


    @Test
    public void testNextUnquotedValueShortAtEof() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("abc"));
        reader.setLenient(true);
        assertEquals("abc", reader.nextString());
    }


    @Test
    public void testPeekCachedName() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":1}"));
        reader.beginObject();
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals(JsonToken.NAME, reader.peek());
    }


    @Test
    public void testPeekCachedNumber() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        assertEquals(JsonToken.NUMBER, reader.peek());
    }


    @Test
    public void testNextIntUnquotedPrecisionLoss() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextIntDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"42\"]"));
        reader.beginArray();
        assertEquals(42, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextLongDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"99\"]"));
        reader.beginArray();
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testNextLongUnquotedPrecisionLoss() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testSkipValueSingleQuotedValue() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("['a',2]"));
        reader.setLenient(true);
        reader.beginArray();
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testSkipValueNestedArray() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[[1],2]"));
        reader.beginArray();
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextDoubleUnquotedNaNStrict() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[NaN]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        reader.setLenient(false);
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextDoubleNumberInfinityStrict() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1e999]"));
        reader.beginArray();
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextNameSingleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{'a':1}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testNextNameDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":1}"));
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testNextBooleanFalse() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[false]"));
        reader.beginArray();
        assertFalse(reader.nextBoolean());
        reader.endArray();
    }


    @Test
    public void testBeginObjectPeekedNone() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{}"));
        reader.beginObject();
        reader.endObject();
    }


    @Test
    public void testBeginObjectCached() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{}"));
        assertEquals(JsonToken.BEGIN_OBJECT, reader.peek());
        reader.beginObject();
        reader.endObject();
    }


    


    @Test
    public void testDoPeekEmptyArrayClosingBracket() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[]"));
        reader.beginArray();
        assertFalse(reader.hasNext());
        reader.endArray();
    }


    @Test
    public void testDoPeekNonEmptyArraySemicolonThenString() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1;\"a\"]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        assertEquals("a", reader.nextString());
        reader.endArray();
    }


    @Test
    public void testNextUnquotedValueLongerThanBufferAtEof() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2048; i++) {
            sb.append('a');
        }
        String literal = sb.toString();
        JsonReader reader = new JsonReader(new StringReader(literal));
        reader.setLenient(true);
        assertEquals(literal, reader.nextString());
    }


    @Test
    public void testPeekBufferedAfterFailedNextInt() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[2.5]"));
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        assertEquals(JsonToken.STRING, reader.peek());
    }


    @Test
    public void testPeekCachedEof() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[]"));
        reader.beginArray();
        reader.endArray();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testNextIntUnquotedFractionalPrecisionLoss2() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[2.5]"));
        reader.setLenient(true);
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextIntUnquotedSuccess() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[42]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(42, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextLongDoubleQuotedSuccess() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"99\"]"));
        reader.beginArray();
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testNextLongUnquotedSuccess() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[99]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedNull() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[null,1]"));
        reader.beginArray();
        assertEquals(JsonToken.NULL, reader.peek());
        reader.skipValue();
        assertEquals(1, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextDoubleDoubleQuotedNaNStrict() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"NaN\"]"));
        reader.beginArray();
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextBooleanCachedTrue() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        assertEquals(JsonToken.BOOLEAN, reader.peek());
        assertTrue(reader.nextBoolean());
        reader.endArray();
    }


    @Test
    public void testHasNextPeekedNone() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        assertTrue(reader.hasNext());
        assertEquals(1, reader.nextInt());
        assertFalse(reader.hasNext());
        reader.endArray();
    }


    @Test
    public void testCloseResetsState() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        reader.close();
        try {
            reader.peek();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testToString() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[]"));
        String s = reader.toString();
        assertTrue(s.startsWith("JsonReader"));
        assertTrue(s.contains("at line"));
    }


    @Test
    public void testDoPeekEmptyArrayCommaLenient() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[,]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.NULL, reader.peek());
        reader.nextNull();
        assertEquals(JsonToken.NULL, reader.peek());
        reader.nextNull();
        assertFalse(reader.hasNext());
        reader.endArray();
    }


    @Test
    public void testDoPeekDanglingNameEqualsGreaterThanDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\"=>\"b\"}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("b", reader.nextString());
        reader.endObject();
    }


    @Test
    public void testDoPeekNonEmptyObjectInvalidSeparator() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":1 2}"));
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        try {
            reader.peek();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
            assertTrue(expected.getMessage().contains("Unterminated object"));
        }
    }


    @Test
    public void testPeekCachedBufferedReturnsString() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        assertEquals(JsonToken.STRING, reader.peek());
    }


    @Test
    public void testPeekCachedFalseReturnsBoolean() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[false]"));
        reader.beginArray();
        assertEquals(JsonToken.BOOLEAN, reader.peek());
        assertEquals(JsonToken.BOOLEAN, reader.peek());
        assertFalse(reader.nextBoolean());
        reader.endArray();
    }


    @Test
    public void testNextIntUnquotedFractionalFallbackPrecisionLoss() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextIntUnquotedParsesSuccessfully() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[42]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(42, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextLongDoubleQuotedParsesSuccessfully() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"99\"]"));
        reader.beginArray();
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testNextLongPeekedNoneReturnsLong() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[123]"));
        reader.beginArray();
        assertEquals(123L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedNullNoBranch() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[null,1]"));
        reader.beginArray();
        assertEquals(JsonToken.NULL, reader.peek());
        reader.skipValue();
        assertEquals(1, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedUnquoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[bare,2]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextDoubleDoubleQuotedNaNStrictThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"NaN\"]"));
        reader.beginArray();
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextDoubleBooleanThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        try {
            reader.nextDouble();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testHasNextPeekedNoneInvokesDoPeek() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        assertTrue(reader.hasNext());
        assertEquals(1, reader.nextInt());
        assertFalse(reader.hasNext());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedEndObject() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":{\"b\":1}}"));
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(JsonToken.BEGIN_OBJECT, reader.peek());
        reader.skipValue();
        assertEquals(JsonToken.END_OBJECT, reader.peek());
        reader.endObject();
        assertEquals(JsonToken.END_DOCUMENT, reader.peek());
    }


    @Test
    public void testDoPeekDanglingNameEqualsWithoutGreaterThan() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\"= \"b\"}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("b", reader.nextString());
        reader.endObject();
    }


    @Test
    public void testDoPeekEmptyObjectUnquotedName() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{a:1}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testNextLongCachedDoubleQuotedParses() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"99\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testNextLongCachedLong() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[123]"));
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        assertEquals(123L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedSingleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("['a',2]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"a\",2]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextDoubleCachedDoubleQuotedNaNStrict() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"NaN\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextDoubleCachedBufferedNaNStrict() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"NaN\"]"));
        reader.beginArray();
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        assertEquals(JsonToken.STRING, reader.peek());
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testHasNextCachedNonEndToken() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        assertTrue(reader.hasNext());
        assertEquals(1, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testPeekCachedUnquotedName() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{a:1}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testNextIntCachedUnquotedFractionalPrecisionLoss() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        assertEquals(JsonToken.STRING, reader.peek());
    }


    @Test
    public void testDoPeekDanglingNameEqualsNoGreaterThenDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\"= \"b\"}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("b", reader.nextString());
        reader.endObject();
    }


    @Test
    public void testDoPeekNonEmptyObjectClosingBrace() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":1}"));
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        assertEquals(JsonToken.END_OBJECT, reader.peek());
        reader.endObject();
    }


    @Test
    public void testPeekCachedEndObject() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":1}"));
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        assertEquals(JsonToken.END_OBJECT, reader.peek());
        assertEquals(JsonToken.END_OBJECT, reader.peek());
        reader.endObject();
    }


    @Test
    public void testNextIntCachedNumberExact() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1e2]"));
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        assertEquals(100, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextLongCachedDoubleQuotedParsesLong() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"99\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedDoubleQuotedString() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"a\",2]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextDoubleCachedDoubleQuotedNaNStrictThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"NaN\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextDoubleCachedBooleanThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        assertEquals(JsonToken.BOOLEAN, reader.peek());
        try {
            reader.nextDouble();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextIntCachedUnquotedFractionalThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextLongCachedUnquotedFractionalThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testDoPeekDanglingNameEqualsNoGreaterThenDoubleQuotedValue() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\"= \"b\"}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("b", reader.nextString());
        reader.endObject();
    }


    @Test
    public void testDoPeekNonEmptyArrayClosingBracket() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        assertEquals(JsonToken.END_ARRAY, reader.peek());
        reader.endArray();
    }


    @Test
    public void testPeekCachedDoubleQuotedName() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\":1}"));
        reader.beginObject();
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testPeekInvokesDoPeekWhenNone() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        assertEquals(JsonToken.BEGIN_ARRAY, reader.peek());
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextIntFromDoubleQuotedCached() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"42\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals(42, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextLongFromDoubleQuotedCached() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"99\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedNumber() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1e10,2]"));
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextDoubleDoubleQuotedNaNStrictCached() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"NaN\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextDoubleUnquotedNaNStrictCached() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[NaN]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        reader.setLenient(false);
        try {
            reader.nextDouble();
            fail("Expected MalformedJsonException");
        } catch (MalformedJsonException expected) {
        }
    }


    @Test
    public void testNextIntUnquotedFractionalFallbackThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
        assertEquals(JsonToken.STRING, reader.peek());
    }


    @Test
    public void testNextLongUnquotedFractionalFallbackThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testDoPeekDanglingNameEqualsGreaterThanCachedDoubleQuoted() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{\"a\"=>\"b\"}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals("a", reader.nextName());
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals("b", reader.nextString());
        reader.endObject();
    }


    @Test
    public void testDoPeekClosedThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.close();
        try {
            reader.peek();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("closed"));
        }
    }


    @Test
    public void testPeekCachedUnquotedNameReturnsName() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("{a:1}"));
        reader.setLenient(true);
        reader.beginObject();
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals(JsonToken.NAME, reader.peek());
        assertEquals("a", reader.nextName());
        assertEquals(1, reader.nextInt());
        reader.endObject();
    }


    @Test
    public void testPeekCachedEndArrayReturnsEndArray() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1]"));
        reader.beginArray();
        assertEquals(1, reader.nextInt());
        assertEquals(JsonToken.END_ARRAY, reader.peek());
        assertEquals(JsonToken.END_ARRAY, reader.peek());
        reader.endArray();
    }


    @Test
    public void testNextIntCachedDoubleQuotedParses() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"42\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals(42, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextIntCachedUnquotedFractionalFallbackThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        try {
            reader.nextInt();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testNextLongCachedUnquotedFractionalFallbackThrows() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1.5]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        try {
            reader.nextLong();
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
        }
    }


    @Test
    public void testSkipValueCachedNumberAdvances() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[1e10,2]"));
        reader.beginArray();
        assertEquals(JsonToken.NUMBER, reader.peek());
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testSkipValueCachedUnquotedAdvances() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[bare,2]"));
        reader.setLenient(true);
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        reader.skipValue();
        assertEquals(2, reader.nextInt());
        reader.endArray();
    }


    @Test
    public void testNextDoubleCachedBooleanThrowsRenamed() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[true]"));
        reader.beginArray();
        assertEquals(JsonToken.BOOLEAN, reader.peek());
        try {
            reader.nextDouble();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }


    @Test
    public void testNextLongCachedDoubleQuotedParsesLongFixed() throws Exception {
        JsonReader reader = new JsonReader(new StringReader("[\"99\"]"));
        reader.beginArray();
        assertEquals(JsonToken.STRING, reader.peek());
        assertEquals(99L, reader.nextLong());
        reader.endArray();
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

