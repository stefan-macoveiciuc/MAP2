package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Optional;

public record OpenRFileStmt(IExp exp)
        implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        if (!(exp.eval(
                state.getSymTable(),
                state.getHeap()
        ) instanceof StringValue fileName)) {
            throw new StatementException(
                    "File name must be a string"
            );
        }

        var fileTable = state.getFileTable();

        synchronized (fileTable) {

            if (fileTable.isDefined(fileName)) {
                throw new StatementException(
                        "File already open"
                );
            }

            try {
                var reader = new BufferedReader(
                        new FileReader(fileName.val())
                );

                fileTable.put(fileName, reader);

            } catch (IOException e) {
                throw new StatementException(
                        "Cannot open file: " + e.getMessage()
                );
            }
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "openRFile(" + exp + ")";
    }
}