package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import java.util.stream.Collectors;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;

    private ExecutorService executor;

    public Controller(
            IRepository repo,
            boolean displayFlag
    ) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public List<PrgState> removeCompletedPrg(
            List<PrgState> inPrgList
    ) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    public void oneStepForAllPrg(
            List<PrgState> prgList
    ) throws MyException, InterruptedException {

        // Log all program states before execution
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
        }

        // Create one task for each program state
        List<Callable<Optional<PrgState>>> callList =
                prgList.stream()
                        .map(p ->
                                (Callable<Optional<PrgState>>)
                                        p::oneStep
                        )
                        .toList();

        // Store newly created program states
        List<PrgState> newPrgList = new ArrayList<>();

        // Execute all tasks concurrently
        for (Future<Optional<PrgState>> future :
                executor.invokeAll(callList)) {

            try {
                future.get().ifPresent(newPrgList::add);

            } catch (ExecutionException e) {

                if (e.getCause() instanceof MyException me) {
                    throw me;
                }

                throw new MyException(
                        "Unexpected error: " + e.getCause()
                );
            }
        }

        // Add the children created by ForkStmt
        prgList.addAll(newPrgList);

        // Log all program states after execution
        for (PrgState prg : prgList) {

            repo.logPrgStateExec(prg);

            if (displayFlag) {
                System.out.println(prg);
            }
        }

        // Update the repository
        repo.setPrgList(prgList);
    }

    private void collectGarbage(
            List<PrgState> prgList
    ) {
        // Collect addresses from all Symbol Tables
        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(
                        prgList.stream()
                                .flatMap(p ->
                                        p.getSymTable()
                                                .toMap()
                                                .values()
                                                .stream()
                                )
                                .toList()
                );

        // All program states share the same heap
        IHeap heap = prgList.get(0).getHeap();

        // Remove unreachable heap entries
        heap.setContent(
                GarbageCollector.safeGarbageCollector(
                        roots,
                        heap.getContent()
                )
        );
    }

    public void allStep()
            throws MyException, InterruptedException {

        executor = Executors.newFixedThreadPool(2);

        try {

            List<PrgState> prgList =
                    removeCompletedPrg(repo.getPrgList());

            while (!prgList.isEmpty()) {

                collectGarbage(prgList);

                oneStepForAllPrg(prgList);

                prgList = removeCompletedPrg(
                        repo.getPrgList()
                );
            }

            // Repository contains no active programs
            repo.setPrgList(prgList);

        } finally {

            executor.shutdownNow();
        }
    }
}