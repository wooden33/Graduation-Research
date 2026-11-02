package org.apache.commons.compress.archivers.zip;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class BinaryTreeTest {


    @Test
    public void testAddLeafDuplicateThrows() {
        final BinaryTree tree = new BinaryTree(1);
        tree.addLeaf(0, 0, 0, 5);
        try {
            tree.addLeaf(0, 0, 0, 6);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already been assigned"));
        }
    }


    @Test
    public void testReadUndefinedChildThrows() throws Exception {
        final BinaryTree tree = new BinaryTree(2);
        final BitStream stream = new BitStream(new java.io.ByteArrayInputStream(new byte[] {0}));
        try {
            tree.read(stream);
            fail("Expected IOException");
        } catch (final IOException expected) {
            assertTrue(expected.getMessage().contains("is not defined"));
        }
    }


    @Test
    public void testDecodeEmptyStreamThrows() {
        try {
            BinaryTree.decode(new ByteArrayInputStream(new byte[0]), 1);
            fail("Expected IOException");
        } catch (final IOException expected) {
            assertTrue(expected.getMessage().contains("unexpected end of stream"));
        }
    }


    @Test
    public void testDecodeSingleValue() throws Exception {
        // size byte = 0 (size 1), encoded byte = 0x00 -> numberOfValues=1, bitLength=1
        final byte[] data = new byte[] {0, 0};
        final BinaryTree tree = BinaryTree.decode(new ByteArrayInputStream(data), 1);
        final BitStream stream = new BitStream(new ByteArrayInputStream(new byte[] {0}));
        assertEquals(0, tree.read(stream));
    }


    @Test
    public void testReadEndOfStreamReturnsMinusOne() throws Exception {
        final BinaryTree tree = new BinaryTree(1);
        final BitStream stream = new BitStream(new ByteArrayInputStream(new byte[0]));
        assertEquals(-1, tree.read(stream));
    }


    @Test
    public void testDecodeSingleValueAddsLeaf() throws Exception {
        // size byte = 0 -> size 1; encoded byte 0x00 -> 1 value of bitLength 1
        final byte[] data = new byte[] {0, 0};
        final BinaryTree tree = BinaryTree.decode(new ByteArrayInputStream(data), 1);
        // value 0 has code 0 -> single bit 0
        final BitStream stream = new BitStream(new ByteArrayInputStream(new byte[] {0}));
        assertEquals(0, tree.read(stream));
    }


    @Test
    public void testDecodeTrailingZeroBitLengths() throws Exception {
        // size byte = 0 -> size 1; encoded byte 0x00 -> 1 value of bitLength 1
        // totalNumberOfValues = 2 -> originalBitLengths = [1, 0]
        final byte[] data = new byte[] {0, 0};
        final BinaryTree tree = BinaryTree.decode(new ByteArrayInputStream(data), 2);
        // value 0 has bitLength 1 -> code 0 -> single bit 0
        final BitStream stream = new BitStream(new ByteArrayInputStream(new byte[] {0}));
        assertEquals(0, tree.read(stream));
    }


    @Test
    public void testReadTraversesInternalNode() throws Exception {
        final BinaryTree tree = new BinaryTree(2);
        // path 0b01: bit0=1 -> right child (index 2), bit1=0 -> left child (index 5)
        tree.addLeaf(0, 0b01, 2, 7);
        // BitStream reads LSB-first: 0x01 -> first bit 1 (right child = NODE),
        // second bit 0 (left child of index 2 = index 5 = value 7)
        final BitStream stream = new BitStream(
            new ByteArrayInputStream(new byte[] {0x01, 0x00}));
        assertEquals(7, tree.read(stream));
    }


    @Test
    public void testReadReturnsLeafValue() throws Exception {
        final BinaryTree tree = new BinaryTree(1);
        // depth 1: root becomes NODE, left child (index 1) gets value 42
        tree.addLeaf(0, 0, 1, 42);
        // BitStream reads LSB-first: 0x00 -> first bit 0 -> childIndex 1 -> value 42
        final BitStream stream = new BitStream(new ByteArrayInputStream(new byte[] {0}));
        assertEquals(42, tree.read(stream));
    }


    @Test
    public void testReadMultiBitPath() throws Exception {
        final BinaryTree tree = new BinaryTree(2);
        // path bits parsed right-to-left: bit0=1 (right), bit1=0 (left)
        tree.addLeaf(0, 0b01, 2, 7);
        // BitStream reads LSB-first: 0x01 -> first bit 1 (right child = NODE),
        // second bit 0 (left child of index 2 = index 5 = value 7)
        final BitStream stream = new BitStream(
            new java.io.ByteArrayInputStream(new byte[] {0x01, 0x00}));
        assertEquals(7, tree.read(stream));
    }


    @Test
    public void testAddLeafAndReadSingleValue() throws Exception {
        final BinaryTree tree = new BinaryTree(1);
        tree.addLeaf(0, 0, 1, 42);
        final BitStream stream = new BitStream(new ByteArrayInputStream(new byte[] {0}));
        assertEquals(42, tree.read(stream));
    }


    @Test
    public void testReadTraversesInternalNodePath() throws Exception {
        final BinaryTree tree = new BinaryTree(2);
        // path 0b01: bit0=1 -> right child (index 2), bit1=0 -> left child (index 5)
        tree.addLeaf(0, 0b01, 2, 7);
        // BitStream reads LSB-first: 0x01 -> first bit 1 (right child = NODE),
        // second bit 0 (left child of index 2 = index 5 = value 7)
        final BitStream stream = new BitStream(
            new ByteArrayInputStream(new byte[] {0x01, 0x00}));
        assertEquals(7, tree.read(stream));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

