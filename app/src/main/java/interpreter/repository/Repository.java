package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {

    private List<PrgState> prgList;
    private final String logFilePath;

    public Repository(
            PrgState initialProgram,
            String logFilePath
    ) {
        this.prgList = new ArrayList<>();
        this.prgList.add(initialProgram);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(prgList);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        this.prgList = new ArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state)
            throws MyException {

        try (PrintWriter logFile = new PrintWriter(
                new BufferedWriter(
                        new FileWriter(logFilePath, true)
                )
        )) {

            logFile.println(state.toLogString());
            logFile.println("--------------------");

            if (logFile.checkError()) {
                throw new IOException("Log write failed");
            }

        } catch (IOException e) {

            throw new MyException(
                    "Logging error: " + e.getMessage()
            );
        }
    }
}