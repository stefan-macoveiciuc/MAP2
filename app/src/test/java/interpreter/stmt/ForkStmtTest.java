package interpreter.stmt;

import interpreter.model.PrgState;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void testForkCreatesChild()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        ForkStmt fork = new ForkStmt(new NopStmt());

        Optional<PrgState> result =
                fork.execute(parent);

        assertTrue(result.isPresent());
    }

    @Test
    void testChildHasDifferentId()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child =
                new ForkStmt(new NopStmt())
                        .execute(parent)
                        .orElseThrow();

        assertNotEquals(
                parent.getId(),
                child.getId()
        );
    }

    @Test
    void testChildHasIndependentStack()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child =
                new ForkStmt(new NopStmt())
                        .execute(parent)
                        .orElseThrow();

        assertNotSame(
                parent.getExeStack(),
                child.getExeStack()
        );

        child.oneStep();

        assertFalse(child.isNotCompleted());
        assertTrue(parent.isNotCompleted());
    }

    @Test
    void testChildHasIndependentSymbolTable()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        parent.getSymTable().put(
                "v",
                new IntValue(10)
        );

        PrgState child =
                new ForkStmt(new NopStmt())
                        .execute(parent)
                        .orElseThrow();

        assertNotSame(
                parent.getSymTable(),
                child.getSymTable()
        );

        assertEquals(
                new IntValue(10),
                child.getSymTable().lookup("v")
        );

        child.getSymTable().update(
                "v",
                new IntValue(32)
        );

        assertEquals(
                new IntValue(10),
                parent.getSymTable().lookup("v")
        );

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v")
        );
    }

    @Test
    void testChildSharesHeap()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child =
                new ForkStmt(new NopStmt())
                        .execute(parent)
                        .orElseThrow();

        assertSame(
                parent.getHeap(),
                child.getHeap()
        );

        int address = child.getHeap().allocate(
                new IntValue(30)
        );

        assertEquals(
                new IntValue(30),
                parent.getHeap().get(address)
        );
    }

    @Test
    void testChildSharesOutput()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child =
                new ForkStmt(new NopStmt())
                        .execute(parent)
                        .orElseThrow();

        assertSame(
                parent.getOut(),
                child.getOut()
        );

        child.getOut().add(new IntValue(32));

        assertTrue(
                parent.getOut().toList()
                        .contains(new IntValue(32))
        );
    }

    @Test
    void testChildSharesFileTable()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child =
                new ForkStmt(new NopStmt())
                        .execute(parent)
                        .orElseThrow();

        assertSame(
                parent.getFileTable(),
                child.getFileTable()
        );
    }
}