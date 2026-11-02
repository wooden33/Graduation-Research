package org.yaml.snakeyaml.scanner;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.tokens.Token;

public class ScannerImplABWSTest {


    @Test(expected = NullPointerException.class)
    public void testConstructorNullOptions() {
        new ScannerImpl(new StreamReader("a"), null);
    }


    @Test
    public void testCheckTokenVarargs() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        assertTrue(scanner.checkToken());
        assertTrue(scanner.checkToken(Token.ID.StreamStart, Token.ID.StreamEnd));
        assertFalse(scanner.checkToken(Token.ID.Scalar));
    }


    @Test
    public void testPeekAndGetToken() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        Token first = scanner.peekToken();
        assertEquals(Token.ID.StreamStart, first.getTokenId());
        Token taken = scanner.getToken();
        assertEquals(Token.ID.StreamStart, taken.getTokenId());
        Token next = scanner.peekToken();
        assertEquals(Token.ID.Scalar, next.getTokenId());
    }


    @Test
    public void testResetDocumentIndex() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        scanner.resetDocumentIndex();
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
    }


    


    @Test
    public void testSimpleBlockMapping() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("key: value"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockMappingStart));
        assertEquals(Token.ID.BlockMappingStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Key));
        assertEquals(Token.ID.Key, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Value));
        assertEquals(Token.ID.Value, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockEnd));
        assertEquals(Token.ID.BlockEnd, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testBlockSequence() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("- a\n- b"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockSequenceStart));
        assertEquals(Token.ID.BlockSequenceStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockEntry));
        assertEquals(Token.ID.BlockEntry, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockEntry));
        assertEquals(Token.ID.BlockEntry, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockEnd));
        assertEquals(Token.ID.BlockEnd, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testDocumentIndicators() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("---\na\n...\n"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.DocumentStart));
        assertEquals(Token.ID.DocumentStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.DocumentEnd));
        assertEquals(Token.ID.DocumentEnd, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testAnchorAndAlias() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("&anchor value"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Anchor));
        assertEquals(Token.ID.Anchor, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    
        ScannerImpl scanner2 = new ScannerImpl(new StreamReader("*alias"), new LoaderOptions());
        assertTrue(scanner2.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.Alias));
        assertEquals(Token.ID.Alias, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner2.getToken().getTokenId());
    }


    @Test
    public void testTag() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("!tag value"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Tag));
        assertEquals(Token.ID.Tag, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testQuotedScalars() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("'single'"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    
        ScannerImpl scanner2 = new ScannerImpl(new StreamReader("\"double\""), new LoaderOptions());
        assertTrue(scanner2.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner2.getToken().getTokenId());
    }


    @Test
    public void testYamlDirective() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("%YAML 1.1\n---\na\n"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Directive));
        assertEquals(Token.ID.Directive, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.DocumentStart));
        assertEquals(Token.ID.DocumentStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testTagDirective() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("%TAG !e! tag:example.com,2000:app/\n---\na\n"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Directive));
        assertEquals(Token.ID.Directive, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.DocumentStart));
        assertEquals(Token.ID.DocumentStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testUnknownDirective() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("%FOO bar\n---\na\n"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Directive));
        assertEquals(Token.ID.Directive, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.DocumentStart));
        assertEquals(Token.ID.DocumentStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testCommentsParsed() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        ScannerImpl scanner = new ScannerImpl(new StreamReader("# comment\na: b\n"), options);
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Comment));
        assertEquals(Token.ID.Comment, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockMappingStart));
        assertEquals(Token.ID.BlockMappingStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Key));
        assertEquals(Token.ID.Key, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Value));
        assertEquals(Token.ID.Value, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockEnd));
        assertEquals(Token.ID.BlockEnd, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testCommentsNotParsed() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(false);
        ScannerImpl scanner = new ScannerImpl(new StreamReader("# comment\na: b\n"), options);
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockMappingStart));
        assertEquals(Token.ID.BlockMappingStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Key));
        assertEquals(Token.ID.Key, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Value));
        assertEquals(Token.ID.Value, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.BlockEnd));
        assertEquals(Token.ID.BlockEnd, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test
    public void testBlockScalars() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("|\n  text\n"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    
        ScannerImpl scanner2 = new ScannerImpl(new StreamReader(">\n  text\n"), new LoaderOptions());
        assertTrue(scanner2.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner2.getToken().getTokenId());
    }


    @Test
    public void testFlowCollections() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("[a, b]"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.FlowSequenceStart));
        assertEquals(Token.ID.FlowSequenceStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.FlowEntry));
        assertEquals(Token.ID.FlowEntry, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.FlowSequenceEnd));
        assertEquals(Token.ID.FlowSequenceEnd, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    
        ScannerImpl scanner2 = new ScannerImpl(new StreamReader("{a: b}"), new LoaderOptions());
        assertTrue(scanner2.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.FlowMappingStart));
        assertEquals(Token.ID.FlowMappingStart, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.Key));
        assertEquals(Token.ID.Key, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.Value));
        assertEquals(Token.ID.Value, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.FlowMappingEnd));
        assertEquals(Token.ID.FlowMappingEnd, scanner2.getToken().getTokenId());
        assertTrue(scanner2.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner2.getToken().getTokenId());
    }


    @Test
    public void testCheckTokenVarargsNoMatch() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        // tokens already contains StreamStart; needMoreTokens() is false
        assertFalse(scanner.checkToken(Token.ID.Scalar, Token.ID.StreamEnd));
        assertFalse(scanner.checkToken(Token.ID.DocumentStart, Token.ID.DocumentEnd));
    }


    @Test
    public void testCheckTokenSingleNonEmpty() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertFalse(scanner.checkToken(Token.ID.StreamEnd));
    }


    @Test
    public void testUnknownDirectiveNoExtraChars() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("%FOO\n---\na\n"), new LoaderOptions());
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Directive));
        assertEquals(Token.ID.Directive, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.DocumentStart));
        assertEquals(Token.ID.DocumentStart, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.Scalar));
        assertEquals(Token.ID.Scalar, scanner.getToken().getTokenId());
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
    }


    @Test(expected = ScannerException.class)
    public void testInvalidHexEscape() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("\"\\xZZ\""), new LoaderOptions());
        // Consume STREAM-START, then force scanning of the double-quoted scalar,
        // which contains an invalid \x escape sequence and must throw ScannerException.
        scanner.getToken();
        while (scanner.checkToken(Token.ID.Scalar)) {
            scanner.getToken();
        }
    }


    @Test(expected = ScannerException.class)
    public void testTabIndentationThrows() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("\t@"), new LoaderOptions());
        // Force scanning of the next token; the '@' character cannot start any token
        // and must raise a ScannerException.
        scanner.getToken();
        scanner.checkToken(Token.ID.Scalar);
    }


    @Test(expected = ScannerException.class)
    public void testUnknownEscape() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("\"\\q\""), new LoaderOptions());
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId()); // STREAM-START
        // Force scanning of the double-quoted scalar; the unknown escape \q must throw ScannerException.
        scanner.checkToken(Token.ID.Scalar);
    }


    @Test
    public void testCheckTokenVarargsMatch() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        // StreamStart is already queued; needMoreTokens() is false.
        assertTrue(scanner.checkToken(Token.ID.StreamStart, Token.ID.Scalar));
        assertTrue(scanner.checkToken(Token.ID.StreamEnd, Token.ID.StreamStart));
    }


    @Test
    public void testCheckTokenSingleMatchAndMismatch() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        // StreamStart is already queued; needMoreTokens() is false.
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertFalse(scanner.checkToken(Token.ID.StreamEnd));
    }


    @Test
    public void testCheckTokenVarargsEmptyAfterDoneFixed() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Force fetchMoreTokens() so StreamEnd is queued and done becomes true.
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // Force the scanner to fetch the next token (STREAM-END) before consuming it.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // done == true, tokens empty -> needMoreTokens() false, tokens empty -> false
        assertFalse(scanner.checkToken(Token.ID.Scalar, Token.ID.StreamEnd));
    }


    @Test
    public void testCheckTokenSingleEmptyAfterDoneFixed() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Force fetchMoreTokens() so StreamEnd is queued and done becomes true.
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // Force the scanner to fetch the next token (STREAM-END) before consuming it.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // done == true, tokens empty -> needMoreTokens() false, tokens empty -> false
        assertFalse(scanner.checkToken(Token.ID.Scalar));
    }


    @Test
    public void testCheckTokenVarargsEmptyAfterDone() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Force fetchMoreTokens() so StreamEnd is queued and done becomes true.
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // Force the scanner to fetch the next token (STREAM-END) before consuming it.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // done == true, tokens empty -> needMoreTokens() false, tokens empty -> false
        assertFalse(scanner.checkToken(Token.ID.Scalar, Token.ID.StreamEnd));
    }


    @Test
    public void testCheckTokenSingleEmptyAfterDone() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Force fetchMoreTokens() so StreamEnd is queued and done becomes true.
        assertTrue(scanner.checkToken(Token.ID.StreamStart));
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // Force the scanner to fetch the next token (STREAM-END) before consuming it.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // done == true, tokens empty -> needMoreTokens() false, tokens empty -> false
        assertFalse(scanner.checkToken(Token.ID.Scalar));
    }


    @Test
    public void testCheckTokenVarargsEmptyTokensAfterDone() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Consume STREAM-START.
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // Force fetching STREAM-END, which sets done=true and empties tokens after removal.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // Now done==true, tokens empty: needMoreTokens() false, tokens.isEmpty() true -> return false.
        assertFalse(scanner.checkToken(Token.ID.Scalar, Token.ID.StreamEnd));
    }


    @Test
    public void testCheckTokenVarargsEmptyChoicesReturnsTrue() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        // StreamStart is queued by the constructor, so needMoreTokens() is false.
        // tokens is non-empty and choices.length == 0 -> must return true.
        assertTrue(scanner.checkToken());
    }


    @Test
    public void testCheckTokenVarargsEmptyTokensAfterDoneReturnsFalse() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Consume STREAM-START.
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // Force fetching STREAM-END (sets done=true), then consume it so tokens becomes empty.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // done==true and tokens empty: needMoreTokens() false, tokens.isEmpty() true -> return false.
        assertFalse(scanner.checkToken(Token.ID.Scalar, Token.ID.StreamEnd));
    }


    @Test
    public void testCheckTokenSingleEmptyTokensAfterDoneReturnsFalse() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Consume STREAM-START.
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // Force fetching STREAM-END (sets done=true), then consume it so tokens becomes empty.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // done==true and tokens empty: needMoreTokens() false, tokens.isEmpty() true -> return false.
        assertFalse(scanner.checkToken(Token.ID.Scalar));
    }


    @Test
    public void testCheckTokenVarargsEmptyTokensAfterFetchReturnsFalse() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader(""), new LoaderOptions());
        // Consume STREAM-START so tokens becomes empty while done is still false.
        assertEquals(Token.ID.StreamStart, scanner.getToken().getTokenId());
        // checkToken triggers needMoreTokens()==true -> fetchMoreTokens() fetches STREAM-END
        // and sets done=true; loop then re-checks needMoreTokens()==false; tokens non-empty.
        assertTrue(scanner.checkToken(Token.ID.StreamEnd));
        // Consume STREAM-END so tokens is empty and done==true.
        assertEquals(Token.ID.StreamEnd, scanner.getToken().getTokenId());
        // needMoreTokens()==false (done), tokens.isEmpty()==true -> return false.
        assertFalse(scanner.checkToken(Token.ID.Scalar, Token.ID.StreamEnd));
    }


    @Test
    public void testCheckTokenVarargsNoMatchReturnsFalse() {
        ScannerImpl scanner = new ScannerImpl(new StreamReader("a"), new LoaderOptions());
        // STREAM-START is queued by the constructor, so needMoreTokens() is false.
        // tokens is non-empty; choices.length != 0; no choice matches STREAM-START.
        assertFalse(scanner.checkToken(Token.ID.Scalar, Token.ID.StreamEnd));
        // Verify the queued token is still STREAM-START (checkToken does not consume).
        assertEquals(Token.ID.StreamStart, scanner.peekToken().getTokenId());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

