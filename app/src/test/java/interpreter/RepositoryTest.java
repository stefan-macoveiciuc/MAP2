package interpreter;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.repository.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @TempDir
    Path dir;

    @Test
    void returnsInitialProgram() {

        PrgState state = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                state,
                dir.resolve("log.txt").toString()
        );

        assertEquals(1, repo.getPrgList().size());

        assertSame(state, repo.getPrgList().get(0));
    }

    @Test
    void storesMultiplePrograms() {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                first,
                dir.resolve("log.txt").toString()
        );

        repo.setPrgList(List.of(first, second));

        assertEquals(2, repo.getPrgList().size());

        assertSame(first, repo.getPrgList().get(0));
        assertSame(second, repo.getPrgList().get(1));
    }

    @Test
    void canStoreEmptyProgramList() {

        PrgState state = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                state,
                dir.resolve("log.txt").toString()
        );

        repo.setPrgList(List.of());

        assertTrue(repo.getPrgList().isEmpty());
    }

    @Test
    void writesAllSectionsInOrder() throws Exception {

        Path logFile = dir.resolve("log.txt");

        PrgState state = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                state,
                logFile.toString()
        );

        repo.logPrgStateExec(state);

        String log = Files.readString(logFile);

        int id = log.indexOf("Id:");
        int stack = log.indexOf("ExeStack:");
        int symTable = log.indexOf("SymTable:");
        int out = log.indexOf("Out:");
        int fileTable = log.indexOf("FileTable:");
        int heap = log.indexOf("Heap:");

        assertTrue(id >= 0);
        assertTrue(stack > id);
        assertTrue(symTable > stack);
        assertTrue(out > symTable);
        assertTrue(fileTable > out);
        assertTrue(heap > fileTable);
    }

    @Test
    void createsLogFile() throws Exception {

        Path logFile = dir.resolve("log.txt");

        PrgState state = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                state,
                logFile.toString()
        );

        repo.logPrgStateExec(state);

        assertTrue(Files.exists(logFile));

        assertFalse(Files.readString(logFile).isEmpty());
    }

    @Test
    void appendsInsteadOfOverwriting() throws Exception {

        Path logFile = dir.resolve("log.txt");

        PrgState state = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                state,
                logFile.toString()
        );

        repo.logPrgStateExec(state);

        String firstLog = Files.readString(logFile);

        repo.logPrgStateExec(state);

        String secondLog = Files.readString(logFile);

        assertTrue(secondLog.startsWith(firstLog));

        assertTrue(secondLog.length() > firstLog.length());
    }

    @Test
    void logsDifferentProgramStates() throws Exception {

        Path logFile = dir.resolve("log.txt");

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                first,
                logFile.toString()
        );

        repo.setPrgList(List.of(first, second));

        repo.logPrgStateExec(first);
        repo.logPrgStateExec(second);

        String log = Files.readString(logFile);

        assertTrue(log.contains("Id: " + first.getId()));

        assertTrue(log.contains("Id: " + second.getId()));
    }

    @Test
    void getPrgListReturnsDefensiveCopy() {

        PrgState state = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                state,
                dir.resolve("log.txt").toString()
        );

        List<PrgState> copy = repo.getPrgList();

        copy.clear();

        assertEquals(1, repo.getPrgList().size());

        assertSame(state, repo.getPrgList().get(0));
    }

    @Test
    void setPrgListCreatesDefensiveCopy() {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        Repository repo = new Repository(
                first,
                dir.resolve("log.txt").toString()
        );

        List<PrgState> programs =
                new java.util.ArrayList<>();

        programs.add(first);
        programs.add(second);

        repo.setPrgList(programs);

        programs.clear();

        assertEquals(2, repo.getPrgList().size());
    }
}