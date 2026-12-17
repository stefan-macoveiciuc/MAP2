package interpreter;

import interpreter.model.PrgState;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.controller.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GarbageCollectorTest {

    @Test
    void testExtractAddressesFromSymbolTable() {

        List<IValue> values = List.of(
                new IntValue(10),
                new RefValue(1, new IntType()),
                new RefValue(2, new IntType()),
                new RefValue(1, new IntType())
        );

        Set<Integer> addresses =
                GarbageCollector.getAddrFromSymTable(
                        values
                );

        assertEquals(
                Set.of(1, 2),
                addresses
        );
    }

    @Test
    void testDirectReferencesArePreserved() {

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(10),
                2, new IntValue(20),
                3, new IntValue(30)
        );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        Set.of(1, 2),
                        heap
                );

        assertEquals(
                Set.of(1, 2),
                result.keySet()
        );

        assertFalse(result.containsKey(3));
    }

    @Test
    void testIndirectReferencesArePreserved() {

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(20),
                2, new RefValue(1, new IntType()),
                3, new IntValue(30),
                4, new IntValue(100)
        );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        Set.of(2, 3),
                        heap
                );

        assertEquals(
                Set.of(1, 2, 3),
                result.keySet()
        );

        assertFalse(result.containsKey(4));
    }

    @Test
    void testMultipleLevelsOfReferences() {

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(20),
                2, new RefValue(1, new IntType()),
                3, new RefValue(
                        2,
                        new RefType(new IntType())
                ),
                4, new IntValue(100)
        );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        Set.of(3),
                        heap
                );

        assertEquals(
                Set.of(1, 2, 3),
                result.keySet()
        );
    }

    @Test
    void testNoRootsRemovesEverything() {

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(10),
                2, new IntValue(20)
        );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        Set.of(),
                        heap
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testInvalidAddressIsIgnored() {

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(10)
        );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        Set.of(0, 100),
                        heap
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testGarbageCollectorDoesNotModifyOriginalHeap() {

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(10),
                2, new IntValue(20)
        );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        Set.of(1),
                        heap
                );

        assertEquals(2, heap.size());
        assertEquals(1, result.size());
    }

    @Test
    void testReferencesFromMultipleProgramStates()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        int firstAddress = parent.getHeap().allocate(
                new IntValue(20)
        );

        int secondAddress = parent.getHeap().allocate(
                new IntValue(30)
        );

        int unusedAddress = parent.getHeap().allocate(
                new IntValue(100)
        );

        parent.getSymTable().put(
                "a",
                new RefValue(firstAddress, new IntType())
        );

        PrgState child =
                new ForkStmt(new NopStmt())
                        .execute(parent)
                        .orElseThrow();

        child.getSymTable().update(
                "a",
                new RefValue(secondAddress, new IntType())
        );

        List<PrgState> programs =
                List.of(parent, child);

        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(
                        programs.stream()
                                .flatMap(p ->
                                        p.getSymTable()
                                                .toMap()
                                                .values()
                                                .stream()
                                )
                                .toList()
                );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        roots,
                        parent.getHeap().getContent()
                );

        assertTrue(result.containsKey(firstAddress));
        assertTrue(result.containsKey(secondAddress));
        assertFalse(result.containsKey(unusedAddress));
    }
}