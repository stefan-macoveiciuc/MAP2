package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;

public class PrgState {

    private final IStack<IStmt> exeStack;
    private final IDictionary<String, IValue> symTable;
    private final IList<IValue> out;

    private final IDictionary<StringValue, BufferedReader>
            fileTable;

    private final IHeap heap;
    private final IStmt originalProgram;

    private final int id;
    private static int nextId = 1;

    private static synchronized int newId() {
        return nextId++;
    }

    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IDictionary<StringValue, BufferedReader> fileTable,
            IHeap heap,
            IStmt program
    ) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        this.originalProgram = program;
        this.id = newId();

        exeStack.push(program);
    }

    public static PrgState of(IStmt program) {

        return new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new MyDictionary<>(),
                new MyHeap(),
                program
        );
    }

    public int getId() {
        return id;
    }

    public IStack<IStmt> getExeStack() {
        return exeStack;
    }

    public IDictionary<String, IValue> getSymTable() {
        return symTable;
    }

    public IList<IValue> getOut() {
        return out;
    }

    public IDictionary<StringValue, BufferedReader>
    getFileTable() {
        return fileTable;
    }

    public IHeap getHeap() {
        return heap;
    }

    public IStmt getOriginalProgram() {
        return originalProgram;
    }

    public boolean isNotCompleted() {
        return !exeStack.isEmpty();
    }

    public Optional<PrgState> oneStep()
            throws MyException {

        if (exeStack.isEmpty()) {
            throw new StatementException(
                    "Program state stack is empty"
            );
        }

        IStmt crtStmt = exeStack.pop();

        return crtStmt.execute(this);
    }

    public String toLogString() {

        StringBuilder sb = new StringBuilder();

        sb.append("Id: ").append(id).append("\n");

        sb.append("ExeStack:\n");

        for (IStmt stmt : exeStack.toList()) {
            sb.append(stmt).append("\n");
        }

        sb.append("SymTable:\n");

        symTable.toMap().forEach((key, value) ->
                sb.append(key)
                        .append(" --> ")
                        .append(value)
                        .append("\n")
        );

        sb.append("Out:\n");

        for (IValue value : out.toList()) {
            sb.append(value).append("\n");
        }

        sb.append("FileTable:\n");

        fileTable.toMap().keySet().forEach(key ->
                sb.append(key).append("\n")
        );

        sb.append("Heap:\n");

        heap.getContent().forEach((address, value) ->
                sb.append(address)
                        .append(" --> ")
                        .append(value)
                        .append("\n")
        );

        return sb.toString();
    }

    @Override
    public String toString() {
        return toLogString();
    }
}