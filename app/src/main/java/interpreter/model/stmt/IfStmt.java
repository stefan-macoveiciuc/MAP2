package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import java.util.Optional;

public record IfStmt(
        IExp exp,
        IStmt thenStmt,
        IStmt elseStmt
) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        IValue value = exp.eval(
                state.getSymTable(),
                state.getHeap()
        );

        if (!(value instanceof BoolValue boolValue)) {
            throw new StatementException(
                    "Condition must be boolean"
            );
        }

        if (boolValue.val()) {
            state.getExeStack().push(thenStmt);
        } else {
            state.getExeStack().push(elseStmt);
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "if (" + exp + ") then ("
                + thenStmt + ") else (" + elseStmt + ")";
    }
}