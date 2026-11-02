package com.github.difflib.algorithm.myers;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import com.github.difflib.algorithm.Change;
import java.util.function.BiPredicate;
import java.util.Collections;
import java.util.List;
import com.github.difflib.algorithm.Change;
import java.util.Arrays;
import com.github.difflib.algorithm.DiffAlgorithmListener;
import java.util.Arrays;
import java.util.List;
import com.github.difflib.algorithm.Change;
import com.github.difflib.algorithm.DiffAlgorithmI;
import java.util.Arrays;
import java.util.List;
import com.github.difflib.algorithm.Change;
import com.github.difflib.patch.DeltaType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import com.github.difflib.algorithm.Change;
import com.github.difflib.patch.DeltaType;

public class MyersDiffABWSTest {


    @Test
    void testDefaultConstructorIdenticalLists() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<String> source = Arrays.asList("a", "b", "c");
        List<String> target = Arrays.asList("a", "b", "c");
        List<Change> changes = diff.computeDiff(source, target, null);
        assertNotNull(changes);
        assertTrue(changes.isEmpty());
    }


    @Test
    void testCustomEqualizerNullThrows() {
        assertThrows(NullPointerException.class, () -> new MyersDiff<String>(null));
    }


    @Test
    void testComputeDiffNullSourceThrows() {
        MyersDiff<String> diff = new MyersDiff<>();
        assertThrows(NullPointerException.class, () -> diff.computeDiff(null, Arrays.asList("a"), null));
    }


    @Test
    void testComputeDiffNullTargetThrows() {
        MyersDiff<String> diff = new MyersDiff<>();
        assertThrows(NullPointerException.class, () -> diff.computeDiff(Arrays.asList("a"), null, null));
    }


    @Test
    void testBothEmptyLists() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Collections.emptyList(), Collections.emptyList(), null);
        assertNotNull(changes);
        assertTrue(changes.isEmpty());
    }


    @Test
    void testCustomEqualizerCaseInsensitive() {
        MyersDiff<String> diff = new MyersDiff<>(String::equalsIgnoreCase);
        List<Change> changes = diff.computeDiff(Arrays.asList("A", "B"), Arrays.asList("a", "b"), null);
        assertNotNull(changes);
        assertTrue(changes.isEmpty());
    }


    @Test
    void testProgressListenerInvoked() {
        MyersDiff<String> diff = new MyersDiff<>();
        final boolean[] started = {false};
        final boolean[] ended = {false};
        final int[] steps = {0};
        DiffAlgorithmListener listener = new DiffAlgorithmListener() {
            @Override
            public void diffStart() {
                started[0] = true;
            }
    
            @Override
            public void diffStep(int value, int max) {
                steps[0]++;
            }
    
            @Override
            public void diffEnd() {
                ended[0] = true;
            }
        };
        diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("a", "c"), listener);
        assertTrue(started[0]);
        assertTrue(ended[0]);
        assertTrue(steps[0] > 0);
    }


    @Test
    void testFactoryCreate() {
        DiffAlgorithmI<String> diff = MyersDiff.factory().create();
        assertNotNull(diff);
        List<Change> changes = diff.computeDiff(Arrays.asList("a"), Arrays.asList("a"), null);
        assertNotNull(changes);
        assertTrue(changes.isEmpty());
    }


    @Test
    void testFactoryCreateWithEqualizer() {
        DiffAlgorithmI<String> diff = MyersDiff.factory().create(String::equalsIgnoreCase);
        assertNotNull(diff);
        List<Change> changes = diff.computeDiff(Arrays.asList("A"), Arrays.asList("a"), null);
        assertNotNull(changes);
        assertTrue(changes.isEmpty());
    }


    @Test
    void testCustomEqualizerAlwaysEqual() {
        MyersDiff<String> diff = new MyersDiff<>((a, b) -> true);
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("x", "y"), null);
        assertNotNull(changes);
        assertTrue(changes.isEmpty());
    }


    @Test
    void testMultipleChanges() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "b", "c", "d", "e"),
                Arrays.asList("a", "x", "c", "y", "e"),
                null);
        assertEquals(2, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
        assertEquals(DeltaType.CHANGE, changes.get(1).deltaType);
    }


    @Test
    void testInsertAtBeginning() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("b", "c"), Arrays.asList("a", "b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testDeleteAtBeginning() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testInsertIntoEmptySourceFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Collections.emptyList(), Arrays.asList("a", "b"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testDeleteToEmptyTargetFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Collections.emptyList(), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testChangeInMiddleFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "x", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
    }


    @Test
    void testCompletelyDifferentListsFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("x", "y"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
    }


    @Test
    void testAppendProducesInsertFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("a", "b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testRemoveFromEndProducesDeleteFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testMultipleChangesFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "b", "c", "d", "e"),
                Arrays.asList("a", "x", "c", "y", "e"),
                null);
        assertEquals(2, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
        assertEquals(DeltaType.CHANGE, changes.get(1).deltaType);
    }


    @Test
    void testInsertAtBeginningFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("b", "c"), Arrays.asList("a", "b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testDeleteAtBeginningFixed() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testInsertIntoEmptySourceUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Collections.emptyList(), Arrays.asList("a", "b"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testDeleteToEmptyTargetUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Collections.emptyList(), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testChangeInMiddleUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "x", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
    }


    @Test
    void testCompletelyDifferentListsUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("x", "y"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
    }


    @Test
    void testAppendProducesInsertUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("a", "b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testRemoveFromEndProducesDeleteUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testInsertAtBeginningUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("b", "c"), Arrays.asList("a", "b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testDeleteAtBeginningUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testMultipleChangesUsesDeltaTypeField() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "b", "c", "d", "e"),
                Arrays.asList("a", "x", "c", "y", "e"),
                null);
        assertEquals(2, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
        assertEquals(DeltaType.CHANGE, changes.get(1).deltaType);
    }


    @Test
    void testIdenticalListsWithProgressListener() {
        MyersDiff<String> diff = new MyersDiff<>();
        final int[] steps = {0};
        DiffAlgorithmListener listener = new DiffAlgorithmListener() {
            @Override
            public void diffStart() {
            }
    
            @Override
            public void diffStep(int value, int max) {
                steps[0]++;
            }
    
            @Override
            public void diffEnd() {
            }
        };
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b", "c"), listener);
        assertNotNull(changes);
        assertTrue(changes.isEmpty());
        assertTrue(steps[0] > 0);
    }


    @Test
    void testDeleteWithProgressListener() {
        MyersDiff<String> diff = new MyersDiff<>();
        final int[] steps = {0};
        DiffAlgorithmListener listener = new DiffAlgorithmListener() {
            @Override
            public void diffStart() {
            }
    
            @Override
            public void diffStep(int value, int max) {
                steps[0]++;
            }
    
            @Override
            public void diffEnd() {
            }
        };
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "c"), listener);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
        assertTrue(steps[0] > 0);
    }


    @Test
    void testInsertIntoEmptySource() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Collections.emptyList(), Arrays.asList("a", "b"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testDeleteToEmptyTarget() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Collections.emptyList(), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testChangeInMiddle() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "x", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
    }


    @Test
    void testCompletelyDifferentLists() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("x", "y"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
    }


    @Test
    void testAppendProducesInsert() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b"), Arrays.asList("a", "b", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testRemoveFromEndProducesDelete() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testDeleteInMiddleForcesKminusBranch() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(Arrays.asList("a", "b", "c"), Arrays.asList("a", "c"), null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testCommonSuffixTriggersInitialSnakeSkip() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "x", "c", "d"),
                Arrays.asList("a", "y", "c", "d"),
                null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
    }


    @Test
    void testSnakeBetweenChangesAdvancesPath() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "b", "c", "d", "e"),
                Arrays.asList("a", "x", "c", "y", "e"),
                null);
        assertEquals(2, changes.size());
        assertEquals(DeltaType.CHANGE, changes.get(0).deltaType);
        assertEquals(DeltaType.CHANGE, changes.get(1).deltaType);
    }


    @Test
    void testDeleteAfterCommonPrefixTakesKminus() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "b", "c", "d"),
                Arrays.asList("a", "c", "d"),
                null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.DELETE, changes.get(0).deltaType);
    }


    @Test
    void testInsertInMiddleTakesKplusBranch() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "c"),
                Arrays.asList("a", "b", "c"),
                null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }


    @Test
    void testInsertMiddlePrefersKplusByIndexComparison() {
        MyersDiff<String> diff = new MyersDiff<>();
        List<Change> changes = diff.computeDiff(
                Arrays.asList("a", "b", "c", "d"),
                Arrays.asList("a", "b", "x", "c", "d"),
                null);
        assertEquals(1, changes.size());
        assertEquals(DeltaType.INSERT, changes.get(0).deltaType);
    }

    @Test
    void testPlaceHolder() {
        assertTrue(true);
    }
}
