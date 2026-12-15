package interpreter.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void forkCreatesIndependentChild()
            throws Exception {

        PrgState parent =
                PrgState.of(new NopStmt());

        new VarDeclStmt(
                "v", new IntType()
        ).execute(parent);

        IStmt body = new AssignStmt(
                "v",
                new ValueExp(new IntValue(32))
        );

        PrgState child =
                new ForkStmt(body)
                        .execute(parent)
                        .orElseThrow();

        assertNotEquals(parent.getId(), child.getId());

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());

        assertNotSame(
                parent.getSymTable(),
                child.getSymTable()
        );

        assertNotSame(
                parent.getExeStack(),
                child.getExeStack()
        );

        child.oneStep();

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v")
        );

        assertEquals(
                new IntValue(0),
                parent.getSymTable().lookup("v")
        );
    }
}