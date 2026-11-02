package org.jsoup.parser;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenQueueTest {


    @Test
    public void testConstructorAndEmptyPeek() {
        try {
            new TokenQueue(null);
            fail("Expected IllegalArgumentException for null data");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    
        TokenQueue q = new TokenQueue("");
        assertTrue(q.isEmpty());
        assertEquals(0, q.peek());
    
        TokenQueue q2 = new TokenQueue("abc");
        assertFalse(q2.isEmpty());
        assertEquals('a', q2.peek());
        assertEquals("abc", q2.toString());
    }


    @Test
    public void testAddFirst() {
        TokenQueue q = new TokenQueue("world");
        q.addFirst(' ');
        assertEquals(" world", q.toString());
        assertEquals(' ', q.peek());
    
        q.consume();
        q.addFirst("hello");
        assertEquals("helloworld", q.toString());
        assertEquals('h', q.peek());
    
        TokenQueue q2 = new TokenQueue("abc");
        q2.consume();
        q2.addFirst("X");
        assertEquals("Xbc", q2.toString());
    }


    @Test
    public void testMatchesVariants() {
        TokenQueue q = new TokenQueue("HelloWorld");
        assertTrue(q.matches("hello"));
        assertFalse(q.matches("world"));
        assertTrue(q.matchesCS("Hello"));
        assertFalse(q.matchesCS("hello"));
    
        assertTrue(q.matchesAny("foo", "HEL"));
        assertFalse(q.matchesAny("foo", "bar"));
    
        assertTrue(q.matchesAny('H', 'x'));
        assertFalse(q.matchesAny('x', 'y'));
    
        TokenQueue empty = new TokenQueue("");
        assertFalse(empty.matchesAny('a', 'b'));
    }


    @Test
    public void testMatchesStartTag() {
        assertTrue(new TokenQueue("<a").matchesStartTag());
        assertTrue(new TokenQueue("<div>").matchesStartTag());
        assertFalse(new TokenQueue("<").matchesStartTag());
        assertFalse(new TokenQueue("<1").matchesStartTag());
        assertFalse(new TokenQueue("a<b").matchesStartTag());
        assertFalse(new TokenQueue("").matchesStartTag());
    }


    @Test
    public void testMatchChomp() {
        TokenQueue q = new TokenQueue("HelloWorld");
        assertTrue(q.matchChomp("hello"));
        assertEquals("World", q.toString());
        assertFalse(q.matchChomp("xyz"));
        assertEquals("World", q.toString());
    }


    @Test
    public void testMatchesWhitespaceAndWord() {
        TokenQueue q = new TokenQueue(" a1");
        assertTrue(q.matchesWhitespace());
        assertFalse(q.matchesWord());
        q.advance();
        assertFalse(q.matchesWhitespace());
        assertTrue(q.matchesWord());
        q.advance();
        assertTrue(q.matchesWord());
    
        TokenQueue empty = new TokenQueue("");
        assertFalse(empty.matchesWhitespace());
        assertFalse(empty.matchesWord());
    }


    @Test
    public void testAdvanceAndConsume() {
        TokenQueue empty = new TokenQueue("");
        empty.advance();
        assertTrue(empty.isEmpty());
    
        TokenQueue q = new TokenQueue("abc");
        q.advance();
        assertEquals("bc", q.toString());
        assertEquals('b', q.consume());
        assertEquals("c", q.toString());
    }


    @Test
    public void testConsumeString() {
        TokenQueue q = new TokenQueue("HelloWorld");
        q.consume("hello");
        assertEquals("World", q.toString());
    
        try {
            q.consume("xyz");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }
    }


    @Test
    public void testConsumeTo() {
        TokenQueue q = new TokenQueue("one two three");
        assertEquals("one ", q.consumeTo("two"));
        assertEquals("two three", q.toString());
    
        TokenQueue q2 = new TokenQueue("abc");
        assertEquals("abc", q2.consumeTo("z"));
        assertTrue(q2.isEmpty());
    }


    @Test
    public void testConsumeToIgnoreCase() {
        TokenQueue q = new TokenQueue("HelloWorld");
        assertEquals("Hello", q.consumeToIgnoreCase("world"));
        assertEquals("World", q.toString());
    
        // non-cased first char (digit) exercises canScan branch
        TokenQueue q2 = new TokenQueue("abc123def");
        assertEquals("abc", q2.consumeToIgnoreCase("123"));
        assertEquals("123def", q2.toString());
    
        // skip == 0 case: first char is skip char but not a match
        TokenQueue q3 = new TokenQueue("aXaY");
        assertEquals("aX", q3.consumeToIgnoreCase("aY"));
        assertEquals("aY", q3.toString());
    
        // no chance of finding: grab to end
        TokenQueue q4 = new TokenQueue("abc");
        assertEquals("abc", q4.consumeToIgnoreCase("1"));
        assertTrue(q4.isEmpty());
    }


    @Test
    public void testConsumeToAny() {
        TokenQueue q = new TokenQueue("one two three");
        assertEquals("one ", q.consumeToAny("TWO", "three"));
        assertEquals("two three", q.toString());
    
        TokenQueue q2 = new TokenQueue("abc");
        assertEquals("abc", q2.consumeToAny("x", "y"));
        assertTrue(q2.isEmpty());
    }


    @Test
    public void testChompTo() {
        TokenQueue q = new TokenQueue("one two three");
        assertEquals("one ", q.chompTo("two"));
        assertEquals(" three", q.toString());
    
        TokenQueue q2 = new TokenQueue("HelloWorld");
        assertEquals("Hello", q2.chompToIgnoreCase("world"));
        assertEquals("", q2.toString());
    }


    @Test
    public void testUnescape() {
        assertEquals("abc", TokenQueue.unescape("abc"));
        assertEquals("a)b", TokenQueue.unescape("a\\)b"));
        assertEquals("a\\b", TokenQueue.unescape("a\\\\b"));
        assertEquals("", TokenQueue.unescape(""));
    }


    @Test
    public void testConsumeWhitespace() {
        TokenQueue q = new TokenQueue("   abc");
        assertTrue(q.consumeWhitespace());
        assertEquals("abc", q.toString());
        assertFalse(q.consumeWhitespace());
    
        TokenQueue empty = new TokenQueue("");
        assertFalse(empty.consumeWhitespace());
    }


    @Test
    public void testConsumeWord() {
        TokenQueue q = new TokenQueue("abc123 def");
        assertEquals("abc123", q.consumeWord());
        assertEquals(" def", q.toString());
    
        TokenQueue q2 = new TokenQueue("!abc");
        assertEquals("", q2.consumeWord());
    }


    @Test
    public void testConsumeTagName() {
        TokenQueue q = new TokenQueue("my-tag:name_1 rest");
        assertEquals("my-tag:name_1", q.consumeTagName());
        assertEquals(" rest", q.toString());
    
        TokenQueue empty = new TokenQueue("");
        assertEquals("", empty.consumeTagName());
    }


    @Test
    public void testConsumeElementSelector() {
        TokenQueue q = new TokenQueue("*|ns-tag_1 rest");
        assertEquals("*|ns-tag_1", q.consumeElementSelector());
        assertEquals(" rest", q.toString());
    
        TokenQueue q2 = new TokenQueue("|tag");
        assertEquals("|tag", q2.consumeElementSelector());
    
        TokenQueue empty = new TokenQueue("");
        assertEquals("", empty.consumeElementSelector());
    }


    @Test
    public void testConsumeCssIdentifier() {
        TokenQueue q = new TokenQueue("my-id_1 rest");
        assertEquals("my-id_1", q.consumeCssIdentifier());
        assertEquals(" rest", q.toString());
    
        TokenQueue empty = new TokenQueue("");
        assertEquals("", empty.consumeCssIdentifier());
    }


    @Test
    public void testConsumeAttributeKey() {
        TokenQueue q = new TokenQueue("data-x:y_1 rest");
        assertEquals("data-x:y_1", q.consumeAttributeKey());
        assertEquals(" rest", q.toString());
    
        TokenQueue empty = new TokenQueue("");
        assertEquals("", empty.consumeAttributeKey());
    }


    @Test
    public void testRemainderAndToString() {
        TokenQueue q = new TokenQueue("abcdef");
        q.consume("abc");
        assertEquals("def", q.toString());
        assertEquals("def", q.remainder());
        assertTrue(q.isEmpty());
        assertEquals("", q.toString());
        assertEquals("", q.remainder());
    }


    @Test
    public void testChompBalancedOpenFirst() {
        TokenQueue q = new TokenQueue("(a)");
        assertEquals("a", q.chompBalanced('(', ')'));
        assertEquals("", q.toString());
    }


    @Test
    public void testChompBalancedNestedStartAlreadySet() {
        TokenQueue q = new TokenQueue("((a))");
        assertEquals("(a)", q.chompBalanced('(', ')'));
        assertEquals("", q.toString());
    }


    @Test
    public void testUnescapeNoEscapes() {
        assertEquals("abc", TokenQueue.unescape("abc"));
        assertEquals("hello world", TokenQueue.unescape("hello world"));
    }


    @Test
    public void testUnescapeSingleLeadingBackslash() {
        assertEquals("a", TokenQueue.unescape("\\a"));
        assertEquals("x", TokenQueue.unescape("\\x"));
    }


    @Test
    public void testConsumeToAnyImmediateMatch() {
        TokenQueue q = new TokenQueue("two three");
        assertEquals("", q.consumeToAny("two", "three"));
        assertEquals("two three", q.toString());
    
        TokenQueue q2 = new TokenQueue("abc");
        assertEquals("", q2.consumeToAny("ABC"));
        assertEquals("abc", q2.toString());
    }


    @Test
    public void testChompBalancedEscapedCloser() {
        TokenQueue q = new TokenQueue("(a \\) b)");
        assertEquals("a \\) b", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testUnescapeEmptyLoop() {
        assertEquals("", TokenQueue.unescape(""));
    }


    @Test
    public void testConsumeToAnyImmediateTerminator() {
        TokenQueue q = new TokenQueue("two three");
        assertEquals("", q.consumeToAny("two"));
        assertEquals("two three", q.toString());
    }


    @Test
    public void testConsumeToAnyOneAdvance() {
        TokenQueue q = new TokenQueue("aXb");
        assertEquals("a", q.consumeToAny("X"));
        assertEquals("Xb", q.toString());
    }


    @Test
    public void testChompBalancedSingleQuoteToggleOff() {
        TokenQueue q = new TokenQueue("''");
        assertEquals("", q.chompBalanced('(', ')'));
        assertFalse(q.isEmpty());
        assertEquals("'", q.toString());
    }


    @Test
    public void testChompBalancedEmptyPair() {
        TokenQueue q = new TokenQueue("()");
        assertEquals("", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testChompBalancedQuoteThenEmpty() {
        TokenQueue q = new TokenQueue("'");
        assertEquals("", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testUnescapeEmptyInput() {
        assertEquals("", TokenQueue.unescape(""));
    }


    @Test
    public void testUnescapeDoubleBackslash() {
        assertEquals("\\", TokenQueue.unescape("\\\\"));
    }


    @Test
    public void testConsumeToAnyAdvancesThenStops() {
        TokenQueue q = new TokenQueue("abXc");
        assertEquals("ab", q.consumeToAny("X"));
        assertEquals("Xc", q.toString());
    }


    @Test
    public void testChompBalancedQuoteBeforeOpen() {
        TokenQueue q = new TokenQueue("'(a)'");
        assertEquals("", q.chompBalanced('(', ')'));
        assertEquals("(a)'", q.toString());
    }


    @Test
    public void testChompBalancedQuotedNoMarker() {
        TokenQueue q = new TokenQueue("'(a)'");
        assertEquals("", q.chompBalanced('(', ')'));
        assertFalse(q.isEmpty());
        assertEquals("(a)'", q.toString());
    }


    @Test
    public void testChompBalancedQuoteAsOpen() {
        TokenQueue q = new TokenQueue("'a)");
        assertEquals("a", q.chompBalanced('\'', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testChompBalancedQuoteAsOpenImmediateClose() {
        TokenQueue q = new TokenQueue("')");
        assertEquals("", q.chompBalanced('\'', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testUnescapeDoubledBackslash() {
        assertEquals("\\", TokenQueue.unescape("\\\\"));
    }


    @Test
    public void testConsumeToAnyAdvanceThenStop() {
        TokenQueue q = new TokenQueue("abXc");
        assertEquals("ab", q.consumeToAny("X"));
        assertEquals("Xc", q.toString());
    }


    @Test
    public void testUnescapeDoubledBackslashAppends() {
        assertEquals("a\\b", TokenQueue.unescape("a\\\\b"));
    }


    @Test
    public void testUnescapeBackslashNotDoubledDropped() {
        assertEquals("xy", TokenQueue.unescape("\\x\\y"));
    }


    @Test
    public void testConsumeToAnyAdvancesThenStopsAtTerminator() {
        TokenQueue q = new TokenQueue("helloWORLD");
        assertEquals("hello", q.consumeToAny("WORLD"));
        assertEquals("WORLD", q.toString());
    }


    @Test
    public void testConsumeToAnyImmediateTerminatorNoAdvance() {
        TokenQueue q = new TokenQueue("Xabc");
        assertEquals("", q.consumeToAny("X"));
        assertEquals("Xabc", q.toString());
    }


    @Test
    public void testChompBalancedSingleQuoteThenEmpty() {
        TokenQueue q = new TokenQueue("'");
        assertEquals("", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testUnescapeDoubledBackslashAppendsOne() {
        assertEquals("\\", TokenQueue.unescape("\\\\"));
    }


    @Test
    public void testUnescapePlainCharacters() {
        assertEquals("abc", TokenQueue.unescape("abc"));
    }


    @Test
    public void testConsumeToAnyImmediateMatchNoAdvance() {
        TokenQueue q = new TokenQueue("Xabc");
        assertEquals("", q.consumeToAny("X"));
        assertEquals("Xabc", q.toString());
    }


    @Test
    public void testChompBalancedQuoteToggleThenNestedOpen() {
        TokenQueue q = new TokenQueue("('a'())");
        assertEquals("'a'()", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testChompBalancedDoubleQuoteThenEmpty() {
        TokenQueue q = new TokenQueue("\"");
        assertEquals("", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testUnescapeSingleLeadingBackslashOnly() {
        assertEquals("", TokenQueue.unescape("\\"));
    }


    @Test
    public void testConsumeToAnyAdvancesThenMatches() {
        TokenQueue q = new TokenQueue("abX");
        assertEquals("ab", q.consumeToAny("X"));
        assertEquals("X", q.toString());
    }


    @Test
    public void testConsumeToAnyImmediateMatchEmpty() {
        TokenQueue q = new TokenQueue("Xab");
        assertEquals("", q.consumeToAny("X"));
        assertEquals("Xab", q.toString());
    }


    @Test
    public void testChompBalancedOpenThenCloseEmptyInner() {
        TokenQueue q = new TokenQueue("()");
        assertEquals("", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testChompBalancedUnbalancedOpenerThrows() {
        TokenQueue q = new TokenQueue("(");
        try {
            q.chompBalanced('(', ')');
            fail("Expected IllegalArgumentException for unbalanced marker");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        assertTrue(q.isEmpty());
    }


    @Test
    public void testUnescapePlainStringReturnsSame() {
        assertEquals("xyz", TokenQueue.unescape("xyz"));
        assertEquals("a b c", TokenQueue.unescape("a b c"));
    }


    @Test
    public void testConsumeToAnyFirstCharMatchesTerminator() {
        TokenQueue q = new TokenQueue("two three");
        assertEquals("", q.consumeToAny("two"));
        assertEquals("two three", q.toString());
    }


    @Test
    public void testChompBalancedSingleQuoteToggleOffNoMarker() {
        TokenQueue q = new TokenQueue("a''");
        assertEquals("", q.chompBalanced('(', ')'));
        assertFalse(q.isEmpty());
        assertEquals("''", q.toString());
    }


    @Test
    public void testConsumeToAnyAdvanceThenStopAtTerminator() {
        TokenQueue q = new TokenQueue("abXc");
        assertEquals("ab", q.consumeToAny("X"));
        assertEquals("Xc", q.toString());
    }


    @Test
    public void testChompBalancedEscapedCloserAfterContent() {
        TokenQueue q = new TokenQueue("(a\\)");
        try {
            q.chompBalanced('(', ')');
            fail("Expected IllegalArgumentException for unbalanced marker");
        } catch (IllegalArgumentException expected) {
            // expected: escaped closer does not balance the opener
        }
        assertTrue(q.isEmpty());
    }


    @Test
    public void testChompBalancedEmptyQueueReturnsEmpty() {
        TokenQueue q = new TokenQueue("");
        assertEquals("", q.chompBalanced('(', ')'));
        assertTrue(q.isEmpty());
    }


    @Test
    public void testConsumeToAnyImmediateMatchReturnsEmpty() {
        TokenQueue q = new TokenQueue("Xabc");
        assertEquals("", q.consumeToAny("X"));
        assertEquals("Xabc", q.toString());
    }


    @Test
    public void testConsumeToAnyAdvancesThenStopsAtTerminatorUnique() {
        TokenQueue q = new TokenQueue("abXc");
        assertEquals("ab", q.consumeToAny("X"));
        assertEquals("Xc", q.toString());
    }


    @Test
    public void testConsumeToAnyAdvancesThenStopsAtTerminatorFixed() {
        TokenQueue q = new TokenQueue("helloWORLD");
        assertEquals("hello", q.consumeToAny("WORLD"));
        assertEquals("WORLD", q.toString());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

