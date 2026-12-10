package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(
            IRepository repo,
            boolean displayFlag
    ) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state)
            throws MyException {

        state.oneStep();

        return state;
    }

    public void allStep() throws MyException {

        if (repo.getPrgList().isEmpty()) {
            return;
        }

        PrgState state = repo.getPrgList().get(0);

        repo.logPrgStateExec(state);

        while (state.isNotCompleted()) {

            state.getHeap().setContent(
                    GarbageCollector.safeGarbageCollector(
                            GarbageCollector.getAddrFromSymTable(
                                    state.getSymTable()
                                            .toMap().values()
                            ),
                            state.getHeap().getContent()
                    )
            );

            state.oneStep();

            repo.logPrgStateExec(state);

            if (displayFlag) {
                System.out.println(state);
            }
        }
    }
}