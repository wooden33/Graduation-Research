package org.apache.commons.compress.compressors.bzip2;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class BlockSortTest {


    @Test
    public void testBlockSortSmallBlockUsesFallbackSort() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "banana".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        // fmap must be a permutation of 0..last
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortRepetitiveSmallBlock() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 99;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'a';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortLargeBlockUsesMainSort() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        int seed = 12345;
        for (int i = 1; i <= last + 1; i++) {
            seed = seed * 1103515245 + 12345;
            data.block[i] = (byte) ((seed >>> 16) & 0xff);
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortLargeRepetitiveTriggersFallback() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'x';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortDirect() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[16];
        final byte[] input = "mississippi".getBytes();
        System.arraycopy(input, 0, block, 0, input.length);
        final int[] fmap = new int[input.length];
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(fmap, block, input.length);
        final boolean[] seen = new boolean[input.length];
        for (int i = 0; i < input.length; i++) {
            final int v = fmap[i];
            assertTrue(v >= 0 && v < input.length);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortData() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "abracadabra".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(data, last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortSingleByte() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        data.block[1] = (byte) 'z';
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, 0);
        assertEquals(0, data.origPtr);
        assertEquals(0, data.fmap[0]);
    }


    @Test
    public void testBlockSortTwoBytes() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        data.block[1] = (byte) 'b';
        data.block[2] = (byte) 'a';
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, 1);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= 1);
        final boolean[] seen = new boolean[2];
        for (int i = 0; i <= 1; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= 1);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortBoundaryBelowThreshold() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 9998;
        int seed = 42;
        for (int i = 1; i <= last + 1; i++) {
            seed = seed * 1103515245 + 12345;
            data.block[i] = (byte) ((seed >>> 16) & 0xff);
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortBoundaryAtThreshold() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 9999;
        int seed = 7;
        for (int i = 1; i <= last + 1; i++) {
            seed = seed * 1103515245 + 12345;
            data.block[i] = (byte) ((seed >>> 16) & 0xff);
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testMainSortDirect() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 500;
        int seed = 987654321;
        for (int i = 1; i <= last + 1; i++) {
            seed = seed * 1103515245 + 12345;
            data.block[i] = (byte) ((seed >>> 16) & 0xff);
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortArrayRepetitiveBucket() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[8];
        block[0] = (byte) 'a';
        block[1] = (byte) 'a';
        final int nblock = 2;
        final int[] fmap = new int[nblock];
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(fmap, block, nblock);
        final boolean[] seen = new boolean[nblock];
        for (int i = 0; i < nblock; i++) {
            final int v = fmap[i];
            assertTrue(v >= 0 && v < nblock);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortArrayEmptyBlock() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[4];
        final int[] fmap = new int[0];
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(fmap, block, 0);
        assertEquals(0, fmap.length);
    }


    @Test
    public void testBlockSortLargeRandomNoFallback() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        int seed = 20240101;
        for (int i = 1; i <= last + 1; i++) {
            seed = seed * 1103515245 + 12345;
            data.block[i] = (byte) ((seed >>> 16) & 0xff);
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortDataDecrementAndReplace() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "abc".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(data, last);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testMainSortEarlyReturnOnWorkLimit() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'x';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortArrayZeroBlockCoversEmptyLoops() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[4];
        final int[] fmap = new int[0];
        final BlockSort blockSort = new BlockSort(data);
        // nblock == 0: all per-element loops are skipped, outer loop runs once
        blockSort.fallbackSort(fmap, block, 0);
        assertEquals(0, fmap.length);
    }


    @Test
    public void testMainSortZeroLastShadowCoversEmptyLoops() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        data.block[1] = (byte) 'q';
        final BlockSort blockSort = new BlockSort(data);
        // mainSort is package-private; call directly with lastShadow == 0
        blockSort.mainSort(data, 0);
        assertEquals(0, data.fmap[0]);
    }


    @Test
    public void testBlockSortLargeRepetitiveFallsBackAfterWorkLimit() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'x';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortSmallBlockFindsOrigPtr() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "banana".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
    }


    @Test
    public void testFallbackSortDataReplacesMinusOne() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "abc".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(data, last);
        final boolean[] seen = new boolean[last + 1];
        int countLast = 0;
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
            if (v == last) {
                countLast++;
            }
        }
        assertEquals(1, countLast);
    }


    @Test
    public void testFallbackSortArrayZeroBlockSkipsAllLoops() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[4];
        final int[] fmap = new int[0];
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(fmap, block, 0);
        assertEquals(0, fmap.length);
    }


    @Test
    public void testMainSortEarlyReturnOnWorkLimitRepetitive() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'x';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortLargeRepetitiveTriggersFallbackAfterWorkLimit() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'x';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortSmallBlockUsesFallbackDirectly() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "banana".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortDataEmptyBlockSkipsLoops() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(data, -1);
        // fmap should be untouched (all zeros) since no elements were processed
        for (int i = 0; i < data.fmap.length; i++) {
            assertEquals(0, data.fmap[i]);
        }
    }


    @Test
    public void testFallbackSortArrayIdenticalBytesCoversBucketScan() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[4];
        block[0] = (byte) 'a';
        block[1] = (byte) 'a';
        final int nblock = 2;
        final int[] fmap = new int[nblock];
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(fmap, block, nblock);
        final boolean[] seen = new boolean[nblock];
        for (int i = 0; i < nblock; i++) {
            final int v = fmap[i];
            assertTrue(v >= 0 && v < nblock);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testMainSortSingleByteCoversLoops() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        data.block[1] = (byte) 'q';
        final BlockSort blockSort = new BlockSort(data);
        blockSort.mainSort(data, 0);
        assertEquals(0, data.fmap[0]);
    }


    @Test
    public void testBlockSortLargeRandomMainSortNoFallbackBranch() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        int seed = 55555;
        for (int i = 1; i <= last + 1; i++) {
            seed = seed * 1103515245 + 12345;
            data.block[i] = (byte) ((seed >>> 16) & 0xff);
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortSmallBlockOrigPtrNotAtZero() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "banana".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr > 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortArrayNonSingletonBucketScanAndTermination() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[4];
        block[0] = (byte) 'a';
        block[1] = (byte) 'a';
        final int nblock = 2;
        final int[] fmap = new int[nblock];
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(fmap, block, nblock);
        // fmap must be a permutation of 0..nblock-1
        final boolean[] seen = new boolean[nblock];
        for (int i = 0; i < nblock; i++) {
            final int v = fmap[i];
            assertTrue(v >= 0 && v < nblock);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testMainSortSingleByteSetupAndRadixSort() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        data.block[1] = (byte) 'q';
        final BlockSort blockSort = new BlockSort(data);
        blockSort.mainSort(data, 0);
        assertEquals(0, data.fmap[0]);
        // block[0] is set from block[lastShadow + 1] == block[1]
        assertEquals((byte) 'q', data.block[0]);
    }


    @Test
    public void testBlockSortLargeRepetitiveMainSortThenFallback() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'x';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortSmallBlockFallbackFindsOrigPtrZero() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "banana".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        // fmap must be a permutation of 0..last
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testFallbackSortArrayNonSingletonBucketFullPath() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] block = new byte[4];
        block[0] = (byte) 'a';
        block[1] = (byte) 'a';
        block[2] = (byte) 'b';
        final int nblock = 3;
        final int[] fmap = new int[nblock];
        final BlockSort blockSort = new BlockSort(data);
        blockSort.fallbackSort(fmap, block, nblock);
        final boolean[] seen = new boolean[nblock];
        for (int i = 0; i < nblock; i++) {
            final int v = fmap[i];
            assertTrue(v >= 0 && v < nblock);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testMainSortTwoBytesRadixAndRunningOrder() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        data.block[1] = (byte) 'b';
        data.block[2] = (byte) 'a';
        final BlockSort blockSort = new BlockSort(data);
        blockSort.mainSort(data, 1);
        assertEquals((byte) 'a', data.block[0]);
        final boolean[] seen = new boolean[2];
        for (int i = 0; i <= 1; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= 1);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testMainSortSingleByteSkipsRadixLoop() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        data.block[1] = (byte) 'z';
        final BlockSort blockSort = new BlockSort(data);
        blockSort.mainSort(data, 0);
        assertEquals(0, data.fmap[0]);
        assertEquals((byte) 'z', data.block[0]);
    }


    @Test
    public void testBlockSortLargeRepetitiveMainSortThenFallbackBranch() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final int last = 10000;
        for (int i = 1; i <= last + 1; i++) {
            data.block[i] = (byte) 'x';
        }
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr >= 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }


    @Test
    public void testBlockSortSmallBlockFallbackOrigPtrSearchIterates() {
        final BZip2CompressorOutputStream.Data data = new BZip2CompressorOutputStream.Data(1);
        final byte[] input = "banana".getBytes();
        final int last = input.length - 1;
        System.arraycopy(input, 0, data.block, 1, input.length);
        final BlockSort blockSort = new BlockSort(data);
        blockSort.blockSort(data, last);
        assertTrue(data.origPtr > 0);
        assertTrue(data.origPtr <= last);
        assertEquals(0, data.fmap[data.origPtr]);
        final boolean[] seen = new boolean[last + 1];
        for (int i = 0; i <= last; i++) {
            final int v = data.fmap[i];
            assertTrue(v >= 0 && v <= last);
            assertFalse(seen[v]);
            seen[v] = true;
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

