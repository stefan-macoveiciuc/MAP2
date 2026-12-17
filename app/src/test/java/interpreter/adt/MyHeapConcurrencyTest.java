package interpreter.adt;

import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyHeap;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapConcurrencyTest {

    @Test
    void testConcurrentAllocations()
            throws Exception {

        IHeap heap = new MyHeap();

        ExecutorService executor =
                Executors.newFixedThreadPool(8);

        int numberOfAllocations = 1000;

        try {

            List<Callable<Integer>> tasks =
                    new ArrayList<>();

            for (int i = 0; i < numberOfAllocations; i++) {

                final int value = i;

                tasks.add(
                        () -> heap.allocate(
                                new IntValue(value)
                        )
                );
            }

            List<Future<Integer>> futures =
                    executor.invokeAll(tasks);

            Set<Integer> addresses = new HashSet<>();

            for (int i = 0; i < futures.size(); i++) {

                int address = futures.get(i).get();

                assertTrue(addresses.add(address));

                assertEquals(
                        new IntValue(i),
                        heap.get(address)
                );
            }

            assertEquals(
                    numberOfAllocations,
                    addresses.size()
            );

            assertEquals(
                    numberOfAllocations,
                    heap.getContent().size()
            );

        } finally {

            executor.shutdownNow();
        }
    }

    @Test
    void testHeapContentIsDefensiveCopy()
            throws Exception {

        IHeap heap = new MyHeap();

        int address = heap.allocate(new IntValue(20));

        assertThrows(
                UnsupportedOperationException.class,
                () -> heap.getContent().clear()
        );

        assertEquals(
                new IntValue(20),
                heap.get(address)
        );

        assertEquals(
                1,
                heap.getContent().size()
        );
    }
}