package org.yaml.snakeyaml.parser;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.events.DocumentEndEvent;
import org.yaml.snakeyaml.events.DocumentStartEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.ScalarEvent;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.events.DocumentStartEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.ScalarEvent;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.events.DocumentStartEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.ScalarEvent;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.events.AliasEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.ScalarEvent;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.events.CommentEvent;

public class ParserImplABWSTest {


    @Test
    public void testSimpleImplicitDocument() {
        ParserImpl parser = new ParserImpl(new StreamReader("hello"), new LoaderOptions());
        assertTrue(parser.checkEvent(Event.ID.StreamStart));
        Event streamStart = parser.getEvent();
        assertTrue(streamStart.is(Event.ID.StreamStart));
        assertTrue(parser.checkEvent(Event.ID.DocumentStart));
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        assertFalse(((DocumentStartEvent) docStart).getExplicit());
        assertTrue(parser.checkEvent(Event.ID.Scalar));
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("hello", ((ScalarEvent) scalar).getValue());
        assertTrue(parser.checkEvent(Event.ID.DocumentEnd));
        Event docEnd = parser.getEvent();
        assertTrue(docEnd.is(Event.ID.DocumentEnd));
        assertFalse(((DocumentEndEvent) docEnd).getExplicit());
        assertTrue(parser.checkEvent(Event.ID.StreamEnd));
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
        assertNull(parser.peekEvent());
    }


    @Test
    public void testExplicitDocumentWithYamlDirective() {
        String yaml = "%YAML 1.1\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        DocumentStartEvent dse = (DocumentStartEvent) docStart;
        assertTrue(dse.getExplicit());
        assertEquals(DumperOptions.Version.V1_1, dse.getVersion());
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testExplicitDocumentWithYaml10Directive() {
        String yaml = "%YAML 1.0\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        assertEquals(DumperOptions.Version.V1_0, ((DocumentStartEvent) docStart).getVersion());
    }


    @Test
    public void testExplicitDocumentWithTagDirective() {
        String yaml = "%TAG !e! tag:example.com,2000:app/\n---\n!e!foo bar\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        DocumentStartEvent dse = (DocumentStartEvent) docStart;
        assertNotNull(dse.getTags());
        assertEquals("tag:example.com,2000:app/", dse.getTags().get("!e!"));
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("tag:example.com,2000:app/foo", ((ScalarEvent) scalar).getTag());
    }


    @Test(expected = ParserException.class)
    public void testDuplicateYamlDirectiveThrows() {
        String yaml = "%YAML 1.1\n%YAML 1.1\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // triggers processDirectives -> duplicate
    }


    @Test(expected = ParserException.class)
    public void testIncompatibleYamlVersionThrows() {
        String yaml = "%YAML 2.0\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // triggers processDirectives -> incompatible
    }


    @Test(expected = ParserException.class)
    public void testDuplicateTagHandleThrows() {
        String yaml = "%TAG !e! tag:a\n%TAG !e! tag:b\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // triggers processDirectives -> duplicate tag handle
    }


    @Test(expected = ParserException.class)
    public void testUndefinedTagHandleThrows() {
        String yaml = "!e!foo bar\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // triggers parseNode -> undefined tag handle
    }


    @Test
    public void testBlockSequence() {
        String yaml = "- a\n- b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event e2 = parser.getEvent();
        assertTrue(e2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e2).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockMapping() {
        String yaml = "a: 1\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event k1 = parser.getEvent();
        assertTrue(k1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) k1).getValue());
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("1", ((ScalarEvent) v1).getValue());
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowSequence() {
        String yaml = "[a, b]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event e2 = parser.getEvent();
        assertTrue(e2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e2).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowMapping() {
        String yaml = "{a: 1, b: 2}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event k1 = parser.getEvent();
        assertTrue(k1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) k1).getValue());
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("1", ((ScalarEvent) v1).getValue());
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testAliasAndAnchor() {
        String yaml = "a: &anchor value\nb: *anchor\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // MappingStart
        parser.getEvent(); // key a
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("anchor", ((ScalarEvent) v1).getAnchor());
        parser.getEvent(); // key b
        Event alias = parser.getEvent();
        assertTrue(alias.is(Event.ID.Alias));
        assertEquals("anchor", ((AliasEvent) alias).getAnchor());
    }


    @Test
    public void testEmptyDocument() {
        ParserImpl parser = new ParserImpl(new StreamReader(""), new LoaderOptions());
        Event streamStart = parser.getEvent(); // StreamStart
        assertTrue(streamStart.is(Event.ID.StreamStart));
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
        assertNull(parser.peekEvent());
    }


    @Test
    public void testProcessDirectivesSecondDocumentNoDirectives() {
        String yaml = "---\nfoo\n---\nbar\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart1 = parser.getEvent();
        assertTrue(docStart1.is(Event.ID.DocumentStart));
        assertTrue(((DocumentStartEvent) docStart1).getExplicit());
        Event scalar1 = parser.getEvent();
        assertTrue(scalar1.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar1).getValue());
        parser.getEvent(); // DocumentEnd
        // Second explicit document: processDirectives runs with empty tag handles
        Event docStart2 = parser.getEvent();
        assertTrue(docStart2.is(Event.ID.DocumentStart));
        DocumentStartEvent dse2 = (DocumentStartEvent) docStart2;
        assertTrue(dse2.getExplicit());
        assertNull(dse2.getVersion());
        assertNotNull(dse2.getTags());
        assertTrue(dse2.getTags().isEmpty());
        Event scalar2 = parser.getEvent();
        assertTrue(scalar2.is(Event.ID.Scalar));
        assertEquals("bar", ((ScalarEvent) scalar2).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testCheckEventReturnsFalseAfterStreamEnd() {
        ParserImpl parser = new ParserImpl(new StreamReader(""), new LoaderOptions());
        assertTrue(parser.checkEvent(Event.ID.StreamStart));
        parser.getEvent(); // StreamStart
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
        // state is now null; peekEvent returns null -> checkEvent must be false
        assertFalse(parser.checkEvent(Event.ID.StreamStart));
        assertFalse(parser.checkEvent(Event.ID.StreamEnd));
        assertFalse(parser.checkEvent(Event.ID.Scalar));
        assertNull(parser.peekEvent());
    }


    @Test
    public void testProcessDirectivesTagDirectiveRegistersHandle() {
        String yaml = "%TAG !e! tag:example.com,2000:app/\n---\n!e!foo bar\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        DocumentStartEvent dse = (DocumentStartEvent) docStart;
        assertTrue(dse.getExplicit());
        assertNotNull(dse.getTags());
        assertEquals("tag:example.com,2000:app/", dse.getTags().get("!e!"));
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("tag:example.com,2000:app/foo", ((ScalarEvent) scalar).getTag());
    }


    @Test(expected = ParserException.class)
    public void testProcessDirectivesTagThenDuplicateYamlThrows() {
        String yaml = "%YAML 1.1\n%TAG !e! tag:x\n%YAML 1.1\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // triggers processDirectives -> duplicate YAML after TAG
    }


    @Test
    public void testCheckEventAfterStreamEndReturnsFalse() {
        ParserImpl parser = new ParserImpl(new StreamReader(""), new LoaderOptions());
        assertTrue(parser.checkEvent(Event.ID.StreamStart));
        parser.getEvent(); // StreamStart
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
        // state is null and currentEvent is null -> line 153 short-circuits to false
        assertFalse(parser.checkEvent(Event.ID.StreamStart));
        assertFalse(parser.checkEvent(Event.ID.DocumentStart));
        assertFalse(parser.checkEvent(Event.ID.Scalar));
        assertNull(parser.peekEvent());
    }


    @Test(expected = ParserException.class)
    public void testProcessDirectivesNonYamlNonTagThenDuplicateYamlThrows() {
        String yaml = "%YAML 1.1\n%FOO bar\n%YAML 1.1\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // triggers processDirectives -> duplicate YAML after FOO
    }


    @Test
    public void testCheckEventReturnsFalseWhenCurrentEventNullAfterStreamEnd() {
        ParserImpl parser = new ParserImpl(new StreamReader(""), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
        // state is null and currentEvent is null -> line 153 short-circuits to false
        assertFalse(parser.checkEvent(Event.ID.StreamStart));
        assertFalse(parser.checkEvent(Event.ID.DocumentStart));
        assertFalse(parser.checkEvent(Event.ID.Scalar));
        assertNull(parser.peekEvent());
    }


    @Test
    public void testProcessDirectivesNoDirectivesEmptyTagHandles() {
        String yaml = "---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        DocumentStartEvent dse = (DocumentStartEvent) docStart;
        assertTrue(dse.getExplicit());
        assertNull(dse.getVersion());
        assertNotNull(dse.getTags());
        assertTrue(dse.getTags().isEmpty());
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testProcessDirectivesRedefinedDefaultTagHandle() {
        String yaml = "%TAG !! tag:custom/\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        DocumentStartEvent dse = (DocumentStartEvent) docStart;
        assertTrue(dse.getExplicit());
        assertNotNull(dse.getTags());
        assertEquals("tag:custom/", dse.getTags().get("!!"));
        assertFalse(dse.getTags().containsKey("!"));
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testCheckEventShortCircuitWhenStateNull() {
        ParserImpl parser = new ParserImpl(new StreamReader(""), new LoaderOptions());
        Event streamStart = parser.getEvent();
        assertTrue(streamStart.is(Event.ID.StreamStart));
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
        // state == null and currentEvent == null -> line 153 short-circuits to false
        assertFalse(parser.checkEvent(Event.ID.StreamStart));
        assertFalse(parser.checkEvent(Event.ID.DocumentStart));
        assertFalse(parser.checkEvent(Event.ID.Scalar));
        assertNull(parser.peekEvent());
    }


    @Test
    public void testCheckEventShortCircuitAfterStreamEnd() {
        ParserImpl parser = new ParserImpl(new StreamReader(""), new LoaderOptions());
        Event streamStart = parser.getEvent();
        assertTrue(streamStart.is(Event.ID.StreamStart));
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
        // state == null and currentEvent == null -> peekEvent() returns null,
        // so line 153 short-circuits on currentEvent != null being false
        assertFalse(parser.checkEvent(Event.ID.StreamStart));
        assertFalse(parser.checkEvent(Event.ID.DocumentStart));
        assertFalse(parser.checkEvent(Event.ID.DocumentEnd));
        assertFalse(parser.checkEvent(Event.ID.Scalar));
        assertFalse(parser.checkEvent(Event.ID.SequenceStart));
        assertFalse(parser.checkEvent(Event.ID.MappingStart));
        assertNull(parser.peekEvent());
    }


    @Test
    public void testCheckEventMismatchedIdReturnsFalse() {
        ParserImpl parser = new ParserImpl(new StreamReader("hello"), new LoaderOptions());
        // currentEvent is null; peekEvent() produces StreamStartEvent (non-null),
        // but it is not a Scalar -> line 153 second operand is false.
        assertFalse(parser.checkEvent(Event.ID.Scalar));
        assertFalse(parser.checkEvent(Event.ID.DocumentStart));
        assertFalse(parser.checkEvent(Event.ID.StreamEnd));
        // The event was cached, not consumed: matching check now returns true.
        assertTrue(parser.checkEvent(Event.ID.StreamStart));
        Event streamStart = parser.getEvent();
        assertTrue(streamStart.is(Event.ID.StreamStart));
    }


    @Test
    public void testCheckEventMatchingAndNonMatchingOnCachedEvent() {
        ParserImpl parser = new ParserImpl(new StreamReader("hello"), new LoaderOptions());
        // First call produces and caches StreamStartEvent.
        assertTrue(parser.checkEvent(Event.ID.StreamStart));
        // Same cached event, non-matching ID -> false branch of line 153.
        assertFalse(parser.checkEvent(Event.ID.Scalar));
        assertFalse(parser.checkEvent(Event.ID.DocumentEnd));
        // Still cached and matching -> true branch.
        assertTrue(parser.checkEvent(Event.ID.StreamStart));
        Event streamStart = parser.getEvent();
        assertTrue(streamStart.is(Event.ID.StreamStart));
    }


    @Test
    public void testFlowSequenceWithKeyEntry() {
        String yaml = "[? a : b]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowMappingEmptyValue() {
        String yaml = "{a: }\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowMappingBareKey() {
        String yaml = "{a}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowMappingTrailingComment() {
        String yaml = "{a: b} # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testLeadingCommentProducesCommentEvent() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "# leading comment\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        Event streamStart = parser.getEvent();
        assertTrue(streamStart.is(Event.ID.StreamStart));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar).getValue());
        Event docEnd = parser.getEvent();
        assertTrue(docEnd.is(Event.ID.DocumentEnd));
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockMappingValueWithComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: 1\n# comment\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // MappingStart
        parser.getEvent(); // key a
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("1", ((ScalarEvent) v1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowSequenceTrailingComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a] # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowSequenceCommentAfterComma() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a, # c\n b]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event e2 = parser.getEvent();
        assertTrue(e2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e2).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowMappingCommentAfterComma() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "{a: b, # c\n d: e}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event k1 = parser.getEvent();
        assertTrue(k1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) k1).getValue());
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) v1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("d", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("e", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowMappingTrailingCommentWithCommentsEnabled() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "{a: b} # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockSequenceCommentBetweenEntries() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "- a\n# c\n- b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event e2 = parser.getEvent();
        assertTrue(e2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e2).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testBlockMappingValueCommentBeforeNode() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\n  b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testCommentsProduceCommentEvents() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "# leading comment\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        Event streamStart = parser.getEvent();
        assertTrue(streamStart.is(Event.ID.StreamStart));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar).getValue());
    }


    @Test
    public void testBlockMappingValueCommentThenKey() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: 1\n# comment\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // MappingStart
        parser.getEvent(); // key a
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("1", ((ScalarEvent) v1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowSequenceTrailingCommentEvent() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a] # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockSequenceEntryValueComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "- # c\n  a\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowSequenceKeyEmptyValue() {
        String yaml = "[? a]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowSequenceKeyExplicitEmptyValue() {
        String yaml = "[? a : ]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowMappingEmptyValueThenEntry() {
        String yaml = "{a: , b: c}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event k1 = parser.getEvent();
        assertTrue(k1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) k1).getValue());
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) v1).getValue());
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("c", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testCommentAfterDirectiveBeforeDocumentStart() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "%YAML 1.1\n# c\n---\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        assertTrue(((DocumentStartEvent) docStart).getExplicit());
        assertEquals(DumperOptions.Version.V1_1, ((DocumentStartEvent) docStart).getVersion());
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testCommentInDocumentContent() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "---\n# c\nfoo\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        Event docStart = parser.getEvent();
        assertTrue(docStart.is(Event.ID.DocumentStart));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event scalar = parser.getEvent();
        assertTrue(scalar.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockSequenceEntryKeyComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "- a\n# c\n- b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event e2 = parser.getEvent();
        assertTrue(e2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e2).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowSequenceCommentAfterCommaBranch() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a, # c\n b]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event e2 = parser.getEvent();
        assertTrue(e2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e2).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowMappingCommentAfterCommaBranch() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "{a: b, # c\n d: e}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event k1 = parser.getEvent();
        assertTrue(k1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) k1).getValue());
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) v1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("d", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("e", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testBlockMappingValueCommentThenNode() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\n  b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowSequenceMultipleTrailingComments() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a] # c1\n# c2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event c1 = parser.getEvent();
        assertTrue(c1.is(Event.ID.Comment));
        Event c2 = parser.getEvent();
        assertTrue(c2.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowSequenceKeyNoValue() {
        String yaml = "[? a]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowMappingBareKeyNoValue() {
        String yaml = "{a}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test(expected = ParserException.class)
    public void testFlowMappingMissingCommaThrows() {
        String yaml = "{a: b c: d}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // MappingStart
        parser.getEvent(); // key a
        parser.getEvent(); // value b
        parser.getEvent(); // triggers missing comma error
    }


    @Test(expected = ParserException.class)
    public void testBlockSequenceUnexpectedKeyThrows() {
        String yaml = "- a\nb: c\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // SequenceStart
        parser.getEvent(); // scalar a
        parser.getEvent(); // triggers expected <block end> error
    }


    @Test(expected = ParserException.class)
    public void testBlockMappingUnexpectedBlockEntryThrows() {
        String yaml = "a: b\n- c\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // MappingStart
        parser.getEvent(); // key a
        parser.getEvent(); // value b
        parser.getEvent(); // triggers expected <block end> error
    }


    @Test
    public void testIndentlessSequenceEmptyEntry() {
        String yaml = "a:\n- b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowSequenceKeyImmediateValue() {
        String yaml = "[? : b]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testBlockMappingScalarValueBranch() {
        String yaml = "a: b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowMappingTrailingCommentEndComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "{a: b} # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockMappingValueWithCommentUnique() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: 1\n# comment\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // MappingStart
        parser.getEvent(); // key a
        Event v1 = parser.getEvent();
        assertTrue(v1.is(Event.ID.Scalar));
        assertEquals("1", ((ScalarEvent) v1).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowSequenceTrailingCommentEventUnique() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a] # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockMappingValueCommentEmptyValueOrder() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        // Empty scalar for key "a" is emitted before the comment
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        // Then the comment from ParseBlockMappingValueCommentList
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testBlockMappingValueCommentListEmitsCommentOrder() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        // Empty scalar value for key "a" comes first
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        // Then the comment from ParseBlockMappingValueCommentList
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test(expected = ParserException.class)
    public void testFlowSequenceMissingCommaThrowsRealTrigger() {
        String yaml = "[a {b: c}]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // SequenceStart
        parser.getEvent(); // scalar a
        parser.getEvent(); // triggers missing comma error (expected ',' or ']', but got FlowMappingStart)
    }


    @Test
    public void testBlockMappingValueCommentEmptyValue() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        // Empty scalar for key "a" is emitted before the comment
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        // Then the comment from ParseBlockMappingValueCommentList
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testBlockMappingValueCommentListEmitsComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        // Empty scalar value for key "a" is emitted first
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        // Then the comment from ParseBlockMappingValueCommentList
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test(expected = ParserException.class)
    public void testFlowSequenceMissingCommaThrows() {
        String yaml = "[a {b: c}]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        parser.getEvent(); // SequenceStart
        parser.getEvent(); // scalar a
        parser.getEvent(); // triggers missing comma error (expected ',' or ']', but got FlowMappingStart)
    }


    @Test
    public void testBlockMappingValueCommentListEmitsCommentBeforeNextKey() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        // Empty scalar value for key "a" is emitted before the comment
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        // Then the comment from ParseBlockMappingValueCommentList
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowSequenceTrailingCommentViaFlowEndComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a] # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowMappingTrailingCommentViaFlowEndComment() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "{a: b} # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockMappingValueCommentThenNestedNode() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\n  b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowSequenceTrailingCommentEventUniqueFixed() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a] # trailing\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testBlockMappingValueCommentThenNestedNodeEmitsCommentFirst() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\n  b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowSequenceKeyExplicitEmptyValueBranch() {
        String yaml = "[? a : ]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testFlowMappingBareKeyEmptyValueBranch() {
        String yaml = "{a}\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testIndentlessSequenceEmptyEntryBranch() {
        String yaml = "a:\n- b\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testFlowSequenceKeyEntryInlineMapping() {
        String yaml = "[? a : b]\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) value).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
    }


    @Test
    public void testBlockMappingValueCommentListDrainsThenNextKey() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "a: # c\nb: 2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event mapStart = parser.getEvent();
        assertTrue(mapStart.is(Event.ID.MappingStart));
        Event key = parser.getEvent();
        assertTrue(key.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) key).getValue());
        Event value = parser.getEvent();
        assertTrue(value.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) value).getValue());
        Event comment = parser.getEvent();
        assertTrue(comment.is(Event.ID.Comment));
        Event k2 = parser.getEvent();
        assertTrue(k2.is(Event.ID.Scalar));
        assertEquals("b", ((ScalarEvent) k2).getValue());
        Event v2 = parser.getEvent();
        assertTrue(v2.is(Event.ID.Scalar));
        assertEquals("2", ((ScalarEvent) v2).getValue());
        Event mapEnd = parser.getEvent();
        assertTrue(mapEnd.is(Event.ID.MappingEnd));
    }


    @Test
    public void testDocumentEndTokenBeforeSecondDocument() {
        String yaml = "---\nfoo\n...\n---\nbar\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart1 = parser.getEvent();
        assertTrue(docStart1.is(Event.ID.DocumentStart));
        Event scalar1 = parser.getEvent();
        assertTrue(scalar1.is(Event.ID.Scalar));
        assertEquals("foo", ((ScalarEvent) scalar1).getValue());
        Event docEnd1 = parser.getEvent();
        assertTrue(docEnd1.is(Event.ID.DocumentEnd));
        assertTrue(((DocumentEndEvent) docEnd1).getExplicit());
        Event docStart2 = parser.getEvent();
        assertTrue(docStart2.is(Event.ID.DocumentStart));
        assertTrue(((DocumentStartEvent) docStart2).getExplicit());
        Event scalar2 = parser.getEvent();
        assertTrue(scalar2.is(Event.ID.Scalar));
        assertEquals("bar", ((ScalarEvent) scalar2).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testExplicitDocumentEmptyContent() {
        String yaml = "---\n---\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), new LoaderOptions());
        parser.getEvent(); // StreamStart
        Event docStart1 = parser.getEvent();
        assertTrue(docStart1.is(Event.ID.DocumentStart));
        assertTrue(((DocumentStartEvent) docStart1).getExplicit());
        Event empty1 = parser.getEvent();
        assertTrue(empty1.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) empty1).getValue());
        Event docEnd1 = parser.getEvent();
        assertTrue(docEnd1.is(Event.ID.DocumentEnd));
        Event docStart2 = parser.getEvent();
        assertTrue(docStart2.is(Event.ID.DocumentStart));
        Event empty2 = parser.getEvent();
        assertTrue(empty2.is(Event.ID.Scalar));
        assertEquals("", ((ScalarEvent) empty2).getValue());
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }


    @Test
    public void testFlowSequenceMultipleTrailingCommentsFixed() {
        LoaderOptions options = new LoaderOptions();
        options.setProcessComments(true);
        String yaml = "[a] # c1\n# c2\n";
        ParserImpl parser = new ParserImpl(new StreamReader(yaml), options);
        parser.getEvent(); // StreamStart
        parser.getEvent(); // DocumentStart
        Event seqStart = parser.getEvent();
        assertTrue(seqStart.is(Event.ID.SequenceStart));
        Event e1 = parser.getEvent();
        assertTrue(e1.is(Event.ID.Scalar));
        assertEquals("a", ((ScalarEvent) e1).getValue());
        Event seqEnd = parser.getEvent();
        assertTrue(seqEnd.is(Event.ID.SequenceEnd));
        Event c1 = parser.getEvent();
        assertTrue(c1.is(Event.ID.Comment));
        Event c2 = parser.getEvent();
        assertTrue(c2.is(Event.ID.Comment));
        parser.getEvent(); // DocumentEnd
        Event streamEnd = parser.getEvent();
        assertTrue(streamEnd.is(Event.ID.StreamEnd));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

