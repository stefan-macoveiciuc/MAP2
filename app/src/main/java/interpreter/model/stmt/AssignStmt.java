package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import java.util.Optional;

public record AssignStmt(String name, IExp expression)
        implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        var symTable = state.getSymTable();

        if (!symTable.isDefined(name)) {
            throw new StatementException(
                    "Variable " + name + " was not declared"
            );
        }

        IValue newValue = expression.eval(
                symTable, state.getHeap()
        );

        IValue oldValue = symTable.lookup(name);

        if (!newValue.getType().equals(oldValue.getType())) {
            throw new StatementException("Type mismatch");
        }

        symTable.put(name, newValue);

        return Optional.empty();
    }

    @Override
    public String toString() {
        return name + " = " + expression;
    }
}