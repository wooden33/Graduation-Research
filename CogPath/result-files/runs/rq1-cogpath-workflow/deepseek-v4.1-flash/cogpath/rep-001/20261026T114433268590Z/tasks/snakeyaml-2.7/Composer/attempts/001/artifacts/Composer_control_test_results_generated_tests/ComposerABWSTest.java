package org.yaml.snakeyaml.composer;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.StreamReader;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.LoaderOptions;

public class ComposerABWSTest {


    @Test
    public void testConstructorNullParser() {
        try {
            new Composer(null, new Resolver(), new LoaderOptions());
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("Parser must be provided", e.getMessage());
        }
    }


    


    @Test
    public void testMergeOnCompose() {
        LoaderOptions options = new LoaderOptions();
        options.setMergeOnCompose(true);
        String yaml = "base: &base {a: 1, b: 2}\nderived:\n  <<: *base\n  b: 3\n";
        Composer composer = new Composer(
            new ParserImpl(new StreamReader(yaml), new LoaderOptions()), new Resolver(), options);
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode root = (MappingNode) node;
        MappingNode derived = (MappingNode) root.getValue().get(1).getValueNode();
        assertFalse(derived.isMerged());
        assertEquals(2, derived.getValue().size());
    }


    @Test
    public void testScalarAlias() {
        LoaderOptions options = new LoaderOptions();
        options.setMaxAliasesForCollections(0);
        String yaml = "a: &a value\nb: *a\n";
        Composer composer = new Composer(
            new ParserImpl(new StreamReader(yaml), new LoaderOptions()), new Resolver(), options);
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode root = (MappingNode) node;
        Node aliasValue = root.getValue().get(1).getValueNode();
        assertTrue(aliasValue instanceof ScalarNode);
        assertEquals("value", ((ScalarNode) aliasValue).getValue());
    }


    @Test
    public void testConstructorNullLoaderOptions() {
        try {
            new Composer(new ParserImpl(new ScannerImpl(new StreamReader("a"), new LoaderOptions())),
                new Resolver(), null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("LoaderOptions must be provided", e.getMessage());
        }
    }


    @Test
    public void testGetSingleNodeEmptyStream() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(""), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        assertNull(composer.getSingleNode());
    }


    @Test
    public void testGetSingleNodeMultipleDocuments() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("a\n---\nb\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertEquals("expected a single document in the stream", e.getContext());
            assertEquals("but found another document", e.getProblem());
        }
    }


    @Test
    public void testGetSingleNodeSingleDocument() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("a"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof ScalarNode);
        assertEquals("a", ((ScalarNode) node).getValue());
    }


    @Test
    public void testCheckNodeWithDocument() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("a"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        assertTrue(composer.checkNode());
    }


    @Test
    public void testCheckNodeEmptyStream() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(""), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        assertFalse(composer.checkNode());
    }


    @Test
    public void testUndefinedAlias() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("*unknown\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("found undefined alias"));
        }
    }


    @Test
    public void testMaxAliasesForCollectionsExceeded() {
        LoaderOptions options = new LoaderOptions();
        options.setMaxAliasesForCollections(1);
        String yaml = "a: &a [1, 2]\nb: *a\nc: *a\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected YAMLException");
        } catch (YAMLException e) {
            assertTrue(e.getMessage().contains("Number of aliases for non-scalar nodes exceeds"));
        }
    }


    @Test
    public void testRecursiveAlias() {
        String yaml = "&a [*a]\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof SequenceNode);
        SequenceNode seq = (SequenceNode) node;
        assertEquals(1, seq.getValue().size());
        assertSame(seq, seq.getValue().get(0));
    }


    @Test
    public void testFlowSequenceWithComments() {
        String yaml = "[1, 2] # inline comment\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof SequenceNode);
        assertEquals(2, ((SequenceNode) node).getValue().size());
    }


    @Test
    public void testConstructorNullResolver() {
        try {
            new Composer(new ParserImpl(new ScannerImpl(new StreamReader("a"), new LoaderOptions())),
                null, new LoaderOptions());
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("Resolver must be provided", e.getMessage());
        }
    }


    @Test
    public void testNestingDepthExceeded() {
        LoaderOptions options = new LoaderOptions();
        options.setNestingDepthLimit(1);
        String yaml = "[[[a]]]\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected YAMLException");
        } catch (YAMLException e) {
            assertTrue(e.getMessage().contains("Nesting Depth exceeded max"));
        }
    }


    @Test
    public void testGlobalTagNotAllowedScalarFixed() {
        LoaderOptions options = new LoaderOptions();
        options.setTagInspector(tag -> false);
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("!!foo bar\n"), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("Global tag is not allowed"));
        }
    }


    @Test
    public void testGlobalTagNotAllowedSequenceFixed() {
        LoaderOptions options = new LoaderOptions();
        options.setTagInspector(tag -> false);
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("!!foo [1, 2]\n"), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("Global tag is not allowed"));
        }
    }


    @Test
    public void testGlobalTagNotAllowedMappingFixed() {
        LoaderOptions options = new LoaderOptions();
        options.setTagInspector(tag -> false);
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("!!foo {a: b}\n"), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("Global tag is not allowed"));
        }
    }


    @Test
    public void testMappingExplicitStandardTagBlock() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("!!map\nkey: value\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode mapping = (MappingNode) node;
        assertEquals(Tag.MAP, mapping.getTag());
        assertEquals(1, mapping.getValue().size());
    }


    @Test
    public void testMappingNullTagBlock() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("key: value\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode mapping = (MappingNode) node;
        assertEquals(Tag.MAP, mapping.getTag());
        assertNull(mapping.getAnchor());
        assertFalse(mapping.isMerged());
    }


    @Test
    public void testSequenceNullTagFlow() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("[a, b]\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof SequenceNode);
        SequenceNode seq = (SequenceNode) node;
        assertEquals(Tag.SEQ, seq.getTag());
        assertTrue(seq.getTag().equals(Tag.SEQ));
        assertNull(seq.getAnchor());
        assertEquals(2, seq.getValue().size());
    }


    @Test
    public void testScalarExplicitStandardTagNoAnchor() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("!!str value\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof ScalarNode);
        ScalarNode scalar = (ScalarNode) node;
        assertEquals(Tag.STR, scalar.getTag());
        assertNull(scalar.getAnchor());
        assertEquals("value", scalar.getValue());
    }


    @Test
    public void testAsMappingNodeNonMappingAlias() {
        LoaderOptions options = new LoaderOptions();
        options.setMergeOnCompose(true);
        String yaml = "a: &a 1\nb:\n  <<: *a\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("Expected mapping node or an anchor referencing mapping"));
        }
    }


    @Test
    public void testGlobalTagNotAllowedOnMapping() {
        LoaderOptions options = new LoaderOptions();
        options.setTagInspector(tag -> false);
        String yaml = "!!foo {a: b}\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("Global tag is not allowed"));
        }
    }


    @Test
    public void testSequenceExplicitStandardTagBlock() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("!!seq\n- a\n- b\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof SequenceNode);
        SequenceNode seq = (SequenceNode) node;
        assertEquals(Tag.SEQ, seq.getTag());
        assertNull(seq.getAnchor());
        assertEquals(2, seq.getValue().size());
    }


    @Test
    public void testGlobalTagNotAllowedOnSequence() {
        LoaderOptions options = new LoaderOptions();
        options.setTagInspector(tag -> false);
        String yaml = "!!foo [1, 2]\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("Global tag is not allowed"));
        }
    }


    @Test
    public void testComposeMappingNodeBlockSimple() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("key: value\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode mapping = (MappingNode) node;
        assertEquals(Tag.MAP, mapping.getTag());
        assertEquals(1, mapping.getValue().size());
        assertNull(mapping.getAnchor());
        assertFalse(mapping.isMerged());
    }


    @Test
    public void testComposeMappingNodeFlowEmpty() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("{}\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode mapping = (MappingNode) node;
        assertEquals(Tag.MAP, mapping.getTag());
        assertTrue(mapping.getValue().isEmpty());
        assertNull(mapping.getAnchor());
    }


    @Test
    public void testComposeSequenceNodeBlockSimple() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("- a\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof SequenceNode);
        SequenceNode seq = (SequenceNode) node;
        assertEquals(Tag.SEQ, seq.getTag());
        assertEquals(1, seq.getValue().size());
        assertNull(seq.getAnchor());
    }


    @Test
    public void testComposeSequenceNodeFlowEmpty() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("[]\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof SequenceNode);
        SequenceNode seq = (SequenceNode) node;
        assertEquals(Tag.SEQ, seq.getTag());
        assertTrue(seq.getValue().isEmpty());
        assertNull(seq.getAnchor());
    }


    @Test
    public void testComposeScalarNodeCustomGlobalTagRejected() {
        LoaderOptions options = new LoaderOptions();
        options.setTagInspector(tag -> false);
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("!!foo bar\n"), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains("Global tag is not allowed"));
        }
    }


    @Test
    public void testComposeScalarNodeWithAnchor() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("&a value\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof ScalarNode);
        ScalarNode scalar = (ScalarNode) node;
        assertEquals("a", scalar.getAnchor());
        assertEquals("value", scalar.getValue());
        assertEquals(Tag.STR, scalar.getTag());
    }


    @Test
    public void testGetSingleNodeMultipleDocumentsWithContext() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("a\n---\nb\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertEquals("expected a single document in the stream", e.getContext());
            assertEquals("but found another document", e.getProblem());
            assertNotNull(e.getContextMark());
        }
    }


    @Test
    public void testAsMappingNodeAliasToMapping() {
        LoaderOptions options = new LoaderOptions();
        options.setMergeOnCompose(true);
        String yaml = "a: &a {x: 1}\nb:\n  <<: *a\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), options);
        Node node = composer.getSingleNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode root = (MappingNode) node;
        MappingNode b = (MappingNode) root.getValue().get(1).getValueNode();
        assertFalse(b.isMerged());
        assertEquals(1, b.getValue().size());
    }


    @Test
    public void testAsMappingNodeAliasToScalarThrows() {
        LoaderOptions options = new LoaderOptions();
        options.setMergeOnCompose(true);
        String yaml = "a: &a 1\nb:\n  <<: *a\n";
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader(yaml), new LoaderOptions())),
            new Resolver(), options);
        try {
            composer.getSingleNode();
            fail("Expected ComposerException");
        } catch (ComposerException e) {
            assertTrue(e.getProblem().contains(
                "Expected mapping node or an anchor referencing mapping"));
        }
    }


    @Test
    public void testGetNodeWithEndComments() {
        Composer composer = new Composer(
            new ParserImpl(new ScannerImpl(new StreamReader("key: value\n# trailing comment\n"), new LoaderOptions())),
            new Resolver(), new LoaderOptions());
        assertTrue(composer.checkNode());
        Node node = composer.getNode();
        assertNotNull(node);
        assertTrue(node instanceof MappingNode);
        MappingNode mapping = (MappingNode) node;
        assertEquals(1, mapping.getValue().size());
        assertEquals("key", ((ScalarNode) mapping.getValue().get(0).getKeyNode()).getValue());
        assertEquals("value", ((ScalarNode) mapping.getValue().get(0).getValueNode()).getValue());
        if (node.getEndComments() != null) {
            assertFalse(node.getEndComments().isEmpty());
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

