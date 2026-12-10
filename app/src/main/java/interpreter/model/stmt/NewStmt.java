package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import java.util.Optional;

public record NewStmt(String varName, IExp exp)
        implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        var symTable = state.getSymTable();
        var heap = state.getHeap();

        if (!symTable.isDefined(varName)) {
            throw new StatementException(
                    "Variable not declared"
            );
        }

        IValue variable = symTable.lookup(varName);

        if (!(variable instanceof RefValue refValue)) {
            throw new StatementException(
                    "Variable must be a reference"
            );
        }

        IValue value = exp.eval(symTable, heap);

        if (!value.getType().equals(refValue.locationType())) {
            throw new StatementException("Type mismatch");
        }

        int address = heap.allocate(value);

        symTable.put(
                varName,
                new RefValue(address, value.getType())
        );

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + exp + ")";
    }
}