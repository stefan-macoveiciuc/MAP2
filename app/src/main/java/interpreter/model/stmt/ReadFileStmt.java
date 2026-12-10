package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName)
        implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        var symTable = state.getSymTable();
        var fileTable = state.getFileTable();

        if (!symTable.isDefined(varName)) {
            throw new StatementException(
                    "Variable not declared"
            );
        }

        if (!symTable.lookup(varName).getType()
                .equals(new IntType())) {
            throw new StatementException(
                    "Variable must be an integer"
            );
        }

        if (!(exp.eval(symTable, state.getHeap())
                instanceof StringValue fileName)) {
            throw new StatementException(
                    "File name must be a string"
            );
        }

        synchronized (fileTable) {

            if (!fileTable.isDefined(fileName)) {
                throw new StatementException(
                        "File is not open"
                );
            }

            try {
                String line = fileTable
                        .lookup(fileName).readLine();

                int number = line == null
                        ? 0
                        : Integer.parseInt(line.trim());

                symTable.put(varName, new IntValue(number));

            } catch (IOException | NumberFormatException e) {
                throw new StatementException(
                        "Read error: " + e.getMessage()
                );
            }
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}