package com.github.difflib.patch;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import com.github.difflib.algorithm.Change;
import java.util.List;
import com.github.difflib.algorithm.Change;
import com.github.difflib.algorithm.Change;
import com.github.difflib.patch.DeltaType;
import java.util.List;
import com.github.difflib.algorithm.Change;
import com.github.difflib.patch.DeltaType;
import java.util.List;
import com.github.difflib.patch.DeltaType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import java.util.List;
import com.github.difflib.algorithm.Change;
import com.github.difflib.patch.DeltaType;

public class PatchABWSTest {


    @Test
    void testDefaultConstructorAndToString() {
        Patch<String> patch = new Patch<>();
        assertNotNull(patch.getDeltas());
        assertTrue(patch.getDeltas().isEmpty());
        assertEquals("Patch{deltas=[]}", patch.toString());
    }


    @Test
    void testEstimatedSizeConstructorAndAddDelta() {
        Patch<String> patch = new Patch<>(5);
        assertTrue(patch.getDeltas().isEmpty());
    
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        assertEquals(1, patch.getDeltas().size());
    }


    @Test
    void testApplyToSimpleChange() throws PatchFailedException {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("a"));
        List<String> result = patch.applyTo(target);
    
        assertEquals(List.of("b"), result);
        assertEquals(List.of("a"), target);
    }


    @Test
    void testApplyToExistingSimpleChange() throws PatchFailedException {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("a"));
        patch.applyToExisting(target);
    
        assertEquals(List.of("b"), target);
    }


    @Test
    void testApplyToConflictThrows() {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("x"));
        assertThrows(PatchFailedException.class, () -> patch.applyTo(target));
    }


    @Test
    void testWithConflictOutputReturnsSameInstance() throws PatchFailedException {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> captured = new ArrayList<>();
        ConflictOutput<String> custom = (verifyChunk, delta, result) -> captured.add(verifyChunk.name());
    
        Patch<String> returned = patch.withConflictOutput(custom);
        assertSame(patch, returned);
    
        List<String> target = new ArrayList<>(List.of("x"));
        patch.applyToExisting(target);
        assertEquals(1, captured.size());
    }


    @Test
    void testRestoreSimpleChange() {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("b"));
        List<String> restored = patch.restore(target);
    
        assertEquals(List.of("a"), restored);
        assertEquals(List.of("b"), target);
    }


    @Test
    void testRestoreToExistingSimpleChange() {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("b"));
        patch.restoreToExisting(target);
    
        assertEquals(List.of("a"), target);
    }


    @Test
    void testGetDeltasSortsByPosition() {
        Patch<String> patch = new Patch<>();
        patch.addDelta(new ChangeDelta<>(new Chunk<>(2, List.of("c")), new Chunk<>(2, List.of("C"))));
        patch.addDelta(new ChangeDelta<>(new Chunk<>(0, List.of("a")), new Chunk<>(0, List.of("A"))));
        patch.addDelta(new ChangeDelta<>(new Chunk<>(1, List.of("b")), new Chunk<>(1, List.of("B"))));
    
        List<AbstractDelta<String>> deltas = patch.getDeltas();
        assertEquals(0, deltas.get(0).getSource().getPosition());
        assertEquals(1, deltas.get(1).getSource().getPosition());
        assertEquals(2, deltas.get(2).getSource().getPosition());
    }


    @Test
    void testApplyFuzzyExactMatch() throws PatchFailedException {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("a"));
        List<String> result = patch.applyFuzzy(target, 0);
    
        assertEquals(List.of("b"), result);
    }


    @Test
    void testApplyFuzzyNoMatchThrows() {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("x"));
        assertThrows(PatchFailedException.class, () -> patch.applyFuzzy(target, 0));
    }


    @Test
    void testApplyFuzzyShiftedPosition() throws PatchFailedException {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(1, List.of("b"));
        Chunk<String> rev = new Chunk<>(1, List.of("B"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("x", "b"));
        List<String> result = patch.applyFuzzy(target, 1);
    
        assertEquals(List.of("x", "B"), result);
    }


    @Test
    void testConflictProducesMergeConflict() throws PatchFailedException {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
        patch.withConflictOutput(Patch.CONFLICT_PRODUCES_MERGE_CONFLICT);
    
        List<String> target = new ArrayList<>(List.of("x"));
        patch.applyToExisting(target);
    
        assertTrue(target.contains("<<<<<< HEAD"));
        assertTrue(target.contains("======"));
        assertTrue(target.contains(">>>>>>> PATCH"));
    }


    @Test
    void testConflictProducesMergeConflictOutOfRange() {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(5, List.of("a"));
        Chunk<String> rev = new Chunk<>(5, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
        patch.withConflictOutput(Patch.CONFLICT_PRODUCES_MERGE_CONFLICT);
    
        List<String> target = new ArrayList<>(List.of("x"));
        assertThrows(UnsupportedOperationException.class, () -> patch.applyToExisting(target));
    }


    @Test
    void testConflictProducesException() {
        Patch<String> patch = new Patch<>();
        Chunk<String> org = new Chunk<>(0, List.of("a"));
        Chunk<String> rev = new Chunk<>(0, List.of("b"));
        patch.addDelta(new ChangeDelta<>(org, rev));
    
        List<String> target = new ArrayList<>(List.of("x"));
        PatchFailedException ex = assertThrows(PatchFailedException.class, () -> patch.applyToExisting(target));
        assertTrue(ex.getMessage().contains("could not apply patch due to"));
    }


    @Test
    void testApplyToExistingMultipleDeltas() throws PatchFailedException {
        Patch<String> patch = new Patch<>();
        patch.addDelta(new ChangeDelta<>(new Chunk<>(0, List.of("a")), new Chunk<>(0, List.of("A"))));
        patch.addDelta(new ChangeDelta<>(new Chunk<>(1, List.of("b")), new Chunk<>(1, List.of("B"))));
    
        List<String> target = new ArrayList<>(List.of("a", "b"));
        patch.applyToExisting(target);
    
        assertEquals(List.of("A", "B"), target);
    }


    @Test
    void testRestoreMultipleDeltas() {
        Patch<String> patch = new Patch<>();
        patch.addDelta(new ChangeDelta<>(new Chunk<>(0, List.of("a")), new Chunk<>(0, List.of("A"))));
        patch.addDelta(new ChangeDelta<>(new Chunk<>(1, List.of("b")), new Chunk<>(1, List.of("B"))));
    
        List<String> target = new ArrayList<>(List.of("A", "B"));
        List<String> restored = patch.restore(target);
    
        assertEquals(List.of("a", "b"), restored);
    }


    @Test
    void testGenerateWithoutEqualsEmptyChanges() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        List<Change> changes = List.of();
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithEqualsEmptyChangesEmptyOriginal() {
        List<String> original = List.of();
        List<String> revised = List.of();
        List<Change> changes = List.of();
    
        Patch<String> patch = Patch.generate(original, revised, changes, true);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsEmptyChangesNonEmptyInput() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        List<Change> changes = List.of();
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithEqualsEmptyChangesAddsTrailingEqual() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        List<Change> changes = List.of();
    
        Patch<String> patch = Patch.generate(original, revised, changes, true);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof EqualDelta);
        assertEquals(0, deltas.get(0).getSource().getPosition());
        assertEquals(2, deltas.get(0).getSource().last());
        assertEquals(List.of("a", "b", "c"), deltas.get(0).getSource().getLines());
    }


    @Test
    void testGenerateWithEqualsEmptyChangesEmptyOriginalPath() {
        List<String> original = List.of();
        List<String> revised = List.of();
        List<Change> changes = List.of();
    
        Patch<String> patch = Patch.generate(original, revised, changes, true);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsDeleteDeltaPath() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "c");
    
        Change change = new Change(DeltaType.DELETE, 1, 2, 1, 1);
        List<Change> changes = List.of(change);
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof DeleteDelta);
        assertEquals(1, deltas.get(0).getSource().getPosition());
        assertEquals(List.of("b"), deltas.get(0).getSource().getLines());
    }


    @Test
    void testGenerateWithoutEquals() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "B", "c");
        Change change = new Change(DeltaType.CHANGE, 1, 2, 1, 2);
        List<Change> changes = List.of(change);
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        assertEquals(1, patch.getDeltas().size());
        assertTrue(patch.getDeltas().get(0) instanceof ChangeDelta);
    }


    @Test
    void testGenerateWithEquals() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "B", "c");
        List<Change> changes = List.of(new Change(DeltaType.CHANGE, 1, 2, 1, 2));
    
        Patch<String> patch = Patch.generate(original, revised, changes, true);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
        assertEquals(3, deltas.size());
        assertTrue(deltas.get(0) instanceof EqualDelta);
        assertTrue(deltas.get(1) instanceof ChangeDelta);
        assertTrue(deltas.get(2) instanceof EqualDelta);
    }


    @Test
    void testGenerateAllDeltaTypes() {
        List<String> original = List.of("a", "b", "c", "d");
        List<String> revised = List.of("a", "X", "d");
        List<Change> changes = List.of(
                new Change(DeltaType.DELETE, 1, 2, 1, 1),
                new Change(DeltaType.INSERT, 2, 2, 1, 2),
                new Change(DeltaType.CHANGE, 3, 4, 2, 3));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
        assertEquals(3, deltas.size());
        assertTrue(deltas.get(0) instanceof DeleteDelta);
        assertTrue(deltas.get(1) instanceof InsertDelta);
        assertTrue(deltas.get(2) instanceof ChangeDelta);
    }


    @Test
    void testGenerateWithoutEqualsDefaultBranch() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        List<Change> changes = List.of(new Change(DeltaType.EQUAL, 1, 2, 1, 2));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsInsertDelta() {
        List<String> original = List.of("a", "b");
        List<String> revised = List.of("a", "X", "b");
        List<Change> changes = List.of(new Change(DeltaType.INSERT, 1, 1, 1, 2));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof InsertDelta);
        assertEquals(1, deltas.get(0).getSource().getPosition());
        assertEquals(List.of("X"), deltas.get(0).getTarget().getLines());
    }


    @Test
    void testGenerateWithoutEqualsEqualDeltaDefaultBranch() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        List<Change> changes = List.of(new Change(DeltaType.EQUAL, 1, 2, 1, 2));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsDefaultSwitchBranch() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        Change change = new Change(DeltaType.EQUAL, 1, 2, 1, 2);
        List<Change> changes = List.of(change);
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsChangeDelta() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "B", "c");
        Change change = new Change(DeltaType.CHANGE, 1, 2, 1, 2);
        List<Change> changes = List.of(change);
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof ChangeDelta);
        assertEquals(1, deltas.get(0).getSource().getPosition());
        assertEquals(List.of("b"), deltas.get(0).getSource().getLines());
        assertEquals(List.of("B"), deltas.get(0).getTarget().getLines());
    }


    @Test
    void testGenerateWithoutEqualsDefaultBranchEqualType() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        List<Change> changes = List.of(new Change(DeltaType.EQUAL, 0, 1, 0, 1));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsEqualDeltaDefaultSwitchBranch() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        Change change = new Change(DeltaType.EQUAL, 1, 2, 1, 2);
        List<Change> changes = List.of(change);
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsDeleteDelta() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "c");
    
        Change change = new Change(DeltaType.DELETE, 1, 2, 1, 1);
        List<Change> changes = List.of(change);
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof DeleteDelta);
        assertEquals(1, deltas.get(0).getSource().getPosition());
        assertEquals(List.of("b"), deltas.get(0).getSource().getLines());
    }


    @Test
    void testGenerateWithEqualsTrailingEqual() {
        List<String> original = List.of("a", "b", "c", "d");
        List<String> revised = List.of("a", "B", "c", "d");
        List<Change> changes = List.of(new Change(DeltaType.CHANGE, 1, 2, 1, 2));
    
        Patch<String> patch = Patch.generate(original, revised, changes, true);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
        assertEquals(3, deltas.size());
        assertTrue(deltas.get(2) instanceof EqualDelta);
        assertEquals(2, deltas.get(2).getSource().getPosition());
        assertEquals(3, deltas.get(2).getSource().last());
        assertEquals(List.of("c", "d"), deltas.get(2).getSource().getLines());
    }


    @Test
    void testGenerateWithoutEqualsDefaultBranchStartZero() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "b", "c");
        List<Change> changes = List.of(new Change(DeltaType.EQUAL, 0, 1, 0, 1));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
    
        assertNotNull(patch);
        assertTrue(patch.getDeltas().isEmpty());
    }


    @Test
    void testGenerateWithoutEqualsDeleteOnlyPath() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "c");
        List<Change> changes = List.of(new Change(DeltaType.DELETE, 1, 2, 1, 1));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof DeleteDelta);
        assertEquals(1, deltas.get(0).getSource().getPosition());
        assertEquals(List.of("b"), deltas.get(0).getSource().getLines());
        assertEquals(List.of(), deltas.get(0).getTarget().getLines());
    }


    @Test
    void testGenerateDeleteOnlyPathFullBranchCoverage() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "c");
        List<Change> changes = List.of(new Change(DeltaType.DELETE, 1, 2, 1, 1));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof DeleteDelta);
        assertEquals(1, deltas.get(0).getSource().getPosition());
        assertEquals(1, deltas.get(0).getSource().last());
        assertEquals(List.of("b"), deltas.get(0).getSource().getLines());
        assertEquals(List.of(), deltas.get(0).getTarget().getLines());
    }


    @Test
    void testGenerateWithoutEqualsSingleDeleteSkipsTrailingEqual() {
        List<String> original = List.of("a", "b", "c");
        List<String> revised = List.of("a", "c");
        List<Change> changes = List.of(new Change(DeltaType.DELETE, 1, 2, 1, 1));
    
        Patch<String> patch = Patch.generate(original, revised, changes);
        List<AbstractDelta<String>> deltas = patch.getDeltas();
    
        assertEquals(1, deltas.size());
        assertTrue(deltas.get(0) instanceof DeleteDelta);
        assertEquals(1, deltas.get(0).getSource().getPosition());
        assertEquals(1, deltas.get(0).getSource().last());
        assertEquals(List.of("b"), deltas.get(0).getSource().getLines());
        assertEquals(List.of(), deltas.get(0).getTarget().getLines());
    }

    @Test
    void testPlaceHolder() {
        assertTrue(true);
    }
}
