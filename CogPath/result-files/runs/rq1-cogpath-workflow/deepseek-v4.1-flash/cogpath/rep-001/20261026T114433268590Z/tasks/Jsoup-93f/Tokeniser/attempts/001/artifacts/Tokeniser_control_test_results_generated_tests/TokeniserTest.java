package org.jsoup.parser;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.jsoup.parser.CharacterReader;
import org.jsoup.parser.ParseErrorList;
import org.jsoup.parser.Token;
import org.jsoup.parser.CharacterReader;
import org.jsoup.parser.ParseErrorList;
import org.jsoup.parser.TokeniserState;

public class TokeniserTest {


    @Test
    public void testEmitStartTagAndAppropriateEndTag() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        Token.StartTag startTag = new Token.StartTag();
        startTag.name("div");
        tokeniser.emit(startTag);
        assertEquals("div", tokeniser.appropriateEndTagName());
    
        Token.EndTag endTag = new Token.EndTag();
        endTag.name("DIV");
        tokeniser.tagPending = endTag;
        assertTrue(tokeniser.isAppropriateEndTagToken());
    
        Token.EndTag otherEnd = new Token.EndTag();
        otherEnd.name("span");
        tokeniser.tagPending = otherEnd;
        assertFalse(tokeniser.isAppropriateEndTagToken());
    }


    @Test
    public void testIsAppropriateEndTagTokenNoStartTag() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        Token.EndTag endTag = new Token.EndTag();
        endTag.name("div");
        tokeniser.tagPending = endTag;
        assertFalse(tokeniser.isAppropriateEndTagToken());
        assertNull(tokeniser.appropriateEndTagName());
    }


    @Test
    public void testEmitEndTagWithAttributesAddsError() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        Token.EndTag endTag = new Token.EndTag();
        endTag.name("div");
        endTag.attributes = new org.jsoup.nodes.Attributes();
        tokeniser.emit(endTag);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("Attributes incorrectly present on end tag"));
    }


    @Test
    public void testConsumeCharacterReferenceEmptyReader() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertNull(tokeniser.consumeCharacterReference(null, false));
    }


    @Test
    public void testConsumeCharacterReferenceAdditionalAllowedChar() {
        CharacterReader reader = new CharacterReader("&amp;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertNull(tokeniser.consumeCharacterReference('&', false));
    }


    @Test
    public void testConsumeCharacterReferenceNotCharRefChar() {
        CharacterReader reader = new CharacterReader(" abc");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertNull(tokeniser.consumeCharacterReference(null, false));
    }


    @Test
    public void testConsumeCharacterReferenceInvalidNamedNoSemicolon() {
        CharacterReader reader = new CharacterReader("&notarealentity");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        assertNull(tokeniser.consumeCharacterReference(null, false));
        assertEquals(0, errors.size());
    }


    @Test
    public void testConsumeCharacterReferenceInAttributeFollowedByLetter() {
        CharacterReader reader = new CharacterReader("&ampx");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertNull(tokeniser.consumeCharacterReference(null, true));
    }


    @Test
    public void testConsumeCharacterReferenceInAttributeFollowedByEquals() {
        CharacterReader reader = new CharacterReader("&amp=");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertNull(tokeniser.consumeCharacterReference(null, true));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testEmitTwiceThrows() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        Token.StartTag startTag = new Token.StartTag();
        startTag.name("div");
        tokeniser.emit(startTag);
        Token.StartTag second = new Token.StartTag();
        second.name("span");
        tokeniser.emit(second);
    }


    @Test
    public void testConsumeCharacterReferenceDecimal() {
        CharacterReader reader = new CharacterReader("&#65;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('A', result[0]);
    }


    @Test
    public void testConsumeCharacterReferenceHex() {
        CharacterReader reader = new CharacterReader("&#x41;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('A', result[0]);
    }


    @Test
    public void testConsumeCharacterReferenceNoNumerals() {
        CharacterReader reader = new CharacterReader("&#;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        assertNull(tokeniser.consumeCharacterReference(null, false));
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("numeric reference with no numerals"));
    }


    @Test
    public void testConsumeCharacterReferenceMissingSemicolon() {
        CharacterReader reader = new CharacterReader("&#65");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('A', result[0]);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("missing semicolon"));
    }


    @Test
    public void testConsumeCharacterReferenceOutOfRange() {
        CharacterReader reader = new CharacterReader("&#x110000;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(Tokeniser.replacementChar, result[0]);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("character outside of valid range"));
    }


    @Test
    public void testConsumeCharacterReferenceSurrogate() {
        CharacterReader reader = new CharacterReader("&#xD800;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(Tokeniser.replacementChar, result[0]);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("character outside of valid range"));
    }


    @Test
    public void testConsumeCharacterReferenceWin1252() {
        CharacterReader reader = new CharacterReader("&#x80;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(0x20AC, result[0]);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("not a valid unicode code point"));
    }


    @Test
    public void testConsumeCharacterReferenceNamed() {
        CharacterReader reader = new CharacterReader("&amp;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        reader.consume(); // consume the leading '&' so the reader is positioned at 'a'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('&', result[0]);
    }


    @Test
    public void testConsumeCharacterReferenceInvalidNamed() {
        CharacterReader reader = new CharacterReader("&notarealentity;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at 'n'
        assertNull(tokeniser.consumeCharacterReference(null, false));
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("invalid named reference"));
    }


    @Test
    public void testEmitOverloads() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.emit(new char[]{'a', 'b'});
        tokeniser.emit(new int[]{'c'});
        tokeniser.emit('d');
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.Character, token.type);
        assertEquals("abcd", ((Token.Character) token).getData());
    }


    @Test
    public void testReadPlainText() {
        CharacterReader reader = new CharacterReader("Hello");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.Character, token.type);
        assertTrue(token instanceof Token.Character);
        assertEquals("Hello", ((Token.Character) token).getData());
    }


    @Test
    public void testEmitMultipleStringsBuffered() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.emit("abc");
        tokeniser.emit("def");
        tokeniser.emit("ghi");
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.Character, token.type);
        assertEquals("abcdefghi", ((Token.Character) token).getData());
    }


    @Test
    public void testConsumeCharacterReferenceNamedTwoCodepoints() {
        CharacterReader reader = new CharacterReader("&NotEqualTilde;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        reader.consume(); // consume '&'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(0x2242, result[0]);
        assertEquals(0x0338, result[1]);
    }


    @Test
    public void testConsumeCharacterReferenceNumericOutOfRange() {
        CharacterReader reader = new CharacterReader("&#x110000;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume '&'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(Tokeniser.replacementChar, result[0]);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("character outside of valid range"));
    }


    @Test
    public void testReadReturnsPendingToken() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        Token.StartTag startTag = new Token.StartTag();
        startTag.name("div");
        tokeniser.emit(startTag);
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.StartTag, token.type);
        assertEquals("div", ((Token.StartTag) token).tagName);
    }


    @Test
    public void testReadReturnsBufferedCharsString() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.emit("abc");
        Token.StartTag startTag = new Token.StartTag();
        startTag.name("div");
        tokeniser.emit(startTag);
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.Character, token.type);
        assertEquals("abc", ((Token.Character) token).getData());
    }


    @Test
    public void testEmitEndTagWithAttributes() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        Token.EndTag endTag = new Token.EndTag();
        endTag.name("div");
        endTag.attributes = new org.jsoup.nodes.Attributes();
        tokeniser.emit(endTag);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("Attributes incorrectly present on end tag"));
    }


    @Test
    public void testUnescapeEntitiesTwoCodepoints() {
        CharacterReader reader = new CharacterReader("&NotEqualTilde;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals(new String(new int[]{0x2242, 0x0338}, 0, 2), result);
    }


    @Test
    public void testErrorWithStateAddsError() {
        CharacterReader reader = new CharacterReader("x");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        tokeniser.error(TokeniserState.Data);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("Unexpected character"));
    }


    @Test
    public void testErrorWithStateNoTracking() {
        CharacterReader reader = new CharacterReader("x");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.error(TokeniserState.Data);
        // no exception and no tracking
        assertTrue(true);
    }


    @Test
    public void testEofErrorAddsError() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        tokeniser.eofError(TokeniserState.Data);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("Unexpectedly reached end of file"));
    }


    @Test
    public void testEofErrorNoTracking() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.eofError(TokeniserState.Data);
        assertTrue(true);
    }


    @Test
    public void testErrorStringAddsError() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        tokeniser.error("custom message");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("custom message"));
    }


    @Test
    public void testTransitionChangesState() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertEquals(TokeniserState.Data, tokeniser.getState());
        tokeniser.transition(TokeniserState.Rcdata);
        assertEquals(TokeniserState.Rcdata, tokeniser.getState());
    }


    @Test
    public void testAdvanceTransitionAdvancesReader() {
        CharacterReader reader = new CharacterReader("abc");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.advanceTransition(TokeniserState.Rcdata);
        assertEquals(TokeniserState.Rcdata, tokeniser.getState());
        assertEquals('b', reader.current());
    }


    @Test
    public void testCreateTagPending() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        Token.Tag start = tokeniser.createTagPending(true);
        assertNotNull(start);
        assertEquals(Token.TokenType.StartTag, start.type);
        Token.Tag end = tokeniser.createTagPending(false);
        assertNotNull(end);
        assertEquals(Token.TokenType.EndTag, end.type);
    }


    @Test
    public void testEmitTagPending() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        Token.Tag tag = tokeniser.createTagPending(true);
        tag.name("div");
        tokeniser.emitTagPending();
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.StartTag, token.type);
        assertEquals("div", ((Token.StartTag) token).tagName);
    }


    @Test
    public void testCreateAndEmitCommentPending() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.createCommentPending();
        tokeniser.emitCommentPending();
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.Comment, token.type);
    }


    @Test
    public void testCreateAndEmitDoctypePending() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.createDoctypePending();
        tokeniser.emitDoctypePending();
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.Doctype, token.type);
    }


    @Test
    public void testCreateTempBufferResets() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        tokeniser.dataBuffer.append("garbage");
        tokeniser.createTempBuffer();
        assertEquals(0, tokeniser.dataBuffer.length());
    }


    @Test
    public void testCurrentNodeInHtmlNS() {
        CharacterReader reader = new CharacterReader("");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertTrue(tokeniser.currentNodeInHtmlNS());
    }


    @Test
    public void testTransitionAndAdvanceTransition() {
        CharacterReader reader = new CharacterReader("abc");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertEquals(TokeniserState.Data, tokeniser.getState());
        tokeniser.transition(TokeniserState.Rcdata);
        assertEquals(TokeniserState.Rcdata, tokeniser.getState());
        tokeniser.advanceTransition(TokeniserState.Rcdata);
        assertEquals(TokeniserState.Rcdata, tokeniser.getState());
        assertEquals('b', reader.current());
    }


    @Test
    public void testConsumeCharacterReferenceNamedSingleCodepointMainline() {
        CharacterReader reader = new CharacterReader("&lt;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        reader.consume(); // consume '&'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('<', result[0]);
    }


    @Test
    public void testConsumeCharacterReferenceMatchesNotCharRefChar() {
        CharacterReader reader = new CharacterReader(" x");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        assertNull(tokeniser.consumeCharacterReference(null, false));
    }


    @Test
    public void testEmitEndTagWithoutAttributesNoError() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        Token.EndTag endTag = new Token.EndTag();
        endTag.name("div");
        tokeniser.emit(endTag);
        assertEquals(0, errors.size());
        Token token = tokeniser.read();
        assertNotNull(token);
        assertEquals(Token.TokenType.EndTag, token.type);
    }


    @Test
    public void testUnescapeEntitiesSingleCodepoint() {
        CharacterReader reader = new CharacterReader("&amp;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&", result);
    }


    @Test
    public void testUnescapeEntitiesInvalidReferenceAppendsAmpersand() {
        CharacterReader reader = new CharacterReader("&notreal;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&notreal;", result);
    }


    @Test
    public void testErrorStringCanAddErrorTrue() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        tokeniser.error("some error");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("some error"));
    }


    @Test
    public void testConsumeCharacterReferenceBaseNamedNoSemicolon() {
        CharacterReader reader = new CharacterReader("&amp");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at 'a'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('&', result[0]);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("missing semicolon"));
    }


    @Test
    public void testConsumeCharacterReferenceDecimalBelowWin1252() {
        CharacterReader reader = new CharacterReader("&#127;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(127, result[0]);
        assertEquals(0, errors.size());
    }


    @Test
    public void testUnescapeEntitiesInvalidReferenceAppendsAmpersandAndEnds() {
        CharacterReader reader = new CharacterReader("&notreal;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&notreal;", result);
    }


    @Test
    public void testErrorStringAddsErrorWhenTracking() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        tokeniser.error("tracked message");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("tracked message"));
    }


    @Test
    public void testConsumeCharacterReferenceUnknownNamedNoSemicolonNoError() {
        CharacterReader reader = new CharacterReader("&zzz");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at 'z'
        assertNull(tokeniser.consumeCharacterReference(null, false));
        assertEquals(0, errors.size());
    }


    @Test
    public void testUnescapeEntitiesTwoCodepointsAppendsBoth() {
        CharacterReader reader = new CharacterReader("&NotEqualTilde;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals(new String(new int[]{0x2242, 0x0338}, 0, 2), result);
        assertEquals(2, result.codePointCount(0, result.length()));
    }


    @Test
    public void testErrorStringNoTrackingDoesNotAdd() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.noTracking();
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        tokeniser.error("ignored message");
        assertEquals(0, errors.size());
    }


    @Test
    public void testErrorStringTrackingAddsError() {
        CharacterReader reader = new CharacterReader("");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        tokeniser.error("tracked message");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("tracked message"));
    }


    @Test
    public void testConsumeCharacterReferenceBaseNamedSingleCodepointPath() {
        CharacterReader reader = new CharacterReader("&amp");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at 'a'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('&', result[0]);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("missing semicolon"));
    }


    @Test
    public void testConsumeCharacterReferenceNamedTwoCodepointsReturnsHolder() {
        CharacterReader reader = new CharacterReader("&NotEqualTilde;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(0x2242, result[0]);
        assertEquals(0x0338, result[1]);
        assertEquals(0, errors.size());
    }


    @Test
    public void testUnescapeEntitiesInvalidReferenceReappendsAmpersand() {
        CharacterReader reader = new CharacterReader("&notreal;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&notreal;", result);
    }


    @Test
    public void testUnescapeEntitiesSingleCodepointAppendsOne() {
        CharacterReader reader = new CharacterReader("&amp;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&", result);
        assertEquals(1, result.codePointCount(0, result.length()));
    }


    @Test
    public void testConsumeCharacterReferenceNumberedBranch() {
        CharacterReader reader = new CharacterReader("&#65;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        reader.consume(); // consume the leading '&' so the reader is positioned at '#'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('A', result[0]);
    }


    @Test
    public void testUnescapeEntitiesInvalidReferenceAppendsAmpersandPath() {
        CharacterReader reader = new CharacterReader("&notreal;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&notreal;", result);
    }


    @Test
    public void testUnescapeEntitiesTwoCodepointsAppendsBothPath() {
        CharacterReader reader = new CharacterReader("&NotEqualTilde;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals(new String(new int[]{0x2242, 0x0338}, 0, 2), result);
        assertEquals(2, result.codePointCount(0, result.length()));
    }


    @Test
    public void testConsumeCharacterReferenceNamedSingleCodepoint() {
        CharacterReader reader = new CharacterReader("&amp;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        reader.consume(); // consume the leading '&' so the reader is positioned at 'a'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('&', result[0]);
    }


    @Test
    public void testConsumeCharacterReferenceNamedSingleCodepointFullPath() {
        CharacterReader reader = new CharacterReader("&amp;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        reader.consume(); // consume the leading '&' so the reader is positioned at 'a'
        int[] result = tokeniser.consumeCharacterReference(null, false);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals('&', result[0]);
        assertEquals(0, errors.size());
    }


    @Test
    public void testConsumeCharacterReferenceNumericNoNumeralsRewinds() {
        CharacterReader reader = new CharacterReader("#;");
        ParseErrorList errors = ParseErrorList.tracking(10);
        Tokeniser tokeniser = new Tokeniser(reader, errors);
        assertNull(tokeniser.consumeCharacterReference(null, false));
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getErrorMessage().contains("numeric reference with no numerals"));
        // reader was rewound to the mark, so current char is still '#'
        assertEquals('#', reader.current());
    }


    @Test
    public void testUnescapeEntitiesInvalidReferenceAppendsAmpersandThenEnds() {
        CharacterReader reader = new CharacterReader("&notreal;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&notreal;", result);
        assertTrue(reader.isEmpty());
    }


    @Test
    public void testUnescapeEntitiesSingleCodepointAppendsOneThenEnds() {
        CharacterReader reader = new CharacterReader("&amp;");
        Tokeniser tokeniser = new Tokeniser(reader, ParseErrorList.noTracking());
        String result = tokeniser.unescapeEntities(false);
        assertEquals("&", result);
        assertEquals(1, result.codePointCount(0, result.length()));
        assertTrue(reader.isEmpty());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

