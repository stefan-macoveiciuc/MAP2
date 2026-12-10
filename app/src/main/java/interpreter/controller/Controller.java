package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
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

        if (state.getExeStack().isEmpty()) {
            throw new StatementException(
                    "Execution stack is empty"
            );
        }

        var stmt = state.getExeStack().pop();

        stmt.execute(state);

        return state;
    }

    public void allStep() throws MyException {

        PrgState state = repo.getCrtPrg();

        repo.logPrgStateExec();

        while (!state.getExeStack().isEmpty()) {

            state.getHeap().setContent(
                    GarbageCollector.safeGarbageCollector(
                            GarbageCollector.getAddrFromSymTable(
                                    state.getSymTable()
                                            .toMap().values()
                            ),
                            state.getHeap().getContent()
                    )
            );

            oneStep(state);

            repo.logPrgStateExec();

            if (displayFlag) {
                System.out.println(state);
            }
        }
    }
}