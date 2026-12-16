package interpreter.controller;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.*;

public class GarbageCollector {

    public static Set<Integer> getAddrFromSymTable(
            Collection<IValue> symTableValues
    ) {
        Set<Integer> addresses = new HashSet<>();

        for (IValue value : symTableValues) {
            if (value instanceof RefValue refValue) {
                addresses.add(refValue.address());
            }
        }

        return addresses;
    }

    public static Map<Integer, IValue> safeGarbageCollector(
            Collection<Integer> roots,
            Map<Integer, IValue> heap
    ) {
        Set<Integer> reachable = new HashSet<>();

        Deque<Integer> workList =
                new ArrayDeque<>(roots);

        while (!workList.isEmpty()) {

            int address = workList.pop();

            if (!heap.containsKey(address)) {
                continue;
            }

            if (!reachable.add(address)) {
                continue;
            }

            IValue value = heap.get(address);

            if (value instanceof RefValue refValue) {
                workList.push(refValue.address());
            }
        }

        Map<Integer, IValue> result = new HashMap<>();

        for (var entry : heap.entrySet()) {
            if (reachable.contains(entry.getKey())) {
                result.put(
                        entry.getKey(),
                        entry.getValue()
                );
            }
        }

        return result;
    }
}