package interpreter;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import interpreter.controller.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class ControllerTest {

    @TempDir
    Path tempDir;

    private Controller createController(PrgState state) {

        IRepository repo = new Repository(
                state,
                tempDir.resolve("log.txt").toString()
        );

        return new Controller(repo, false);
    }

    @Test
    void testOneStep() throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.isNotCompleted());

        assertTrue(state.oneStep().isEmpty());

        assertFalse(state.isNotCompleted());
    }

    @Test
    void testOneStepEmptyStack() throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        state.oneStep();

        assertThrows(
                StatementException.class,
                state::oneStep
        );
    }

    @Test
    void testAllStep() throws Exception {

        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt(
                                "v",
                                new ValueExp(new IntValue(10))
                        ),
                        new PrintStmt(new VarExp("v"))
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = createController(state);

        controller.allStep();

        assertFalse(state.isNotCompleted());

        assertEquals(
                new IntValue(10),
                state.getSymTable().lookup("v")
        );

        assertEquals(
                List.of(new IntValue(10)),
                state.getOut().toList()
        );
    }

    @Test
    void testRemoveCompletedPrg() throws Exception {

        PrgState active = PrgState.of(new NopStmt());

        PrgState completed = PrgState.of(new NopStmt());

        completed.oneStep();

        Controller controller = createController(active);

        List<PrgState> result =
                controller.removeCompletedPrg(
                        List.of(active, completed)
                );

        assertEquals(1, result.size());

        assertSame(active, result.get(0));
    }

    @Test
    void testRemoveAllCompletedPrograms()
            throws Exception {

        PrgState first = PrgState.of(new NopStmt());

        PrgState second = PrgState.of(new NopStmt());

        first.oneStep();
        second.oneStep();

        Controller controller = createController(first);

        List<PrgState> result =
                controller.removeCompletedPrg(
                        List.of(first, second)
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testGarbageCollection() throws Exception {

        /*
         * Ref int a;
         * new(a, 20);
         * new(a, 30);
         * print(rH(a));
         */

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "a",
                        new RefType(new IntType())
                ),
                new CompStmt(
                        new NewStmt(
                                "a",
                                new ValueExp(new IntValue(20))
                        ),
                        new CompStmt(
                                new NewStmt(
                                        "a",
                                        new ValueExp(
                                                new IntValue(30)
                                        )
                                ),
                                new PrintStmt(
                                        new ReadHeapExp(
                                                new VarExp("a")
                                        )
                                )
                        )
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = createController(state);

        controller.allStep();

        assertEquals(
                1,
                state.getHeap().getContent().size()
        );

        assertFalse(
                state.getHeap().getContent()
                        .containsValue(new IntValue(20))
        );

        assertTrue(
                state.getHeap().getContent()
                        .containsValue(new IntValue(30))
        );

        assertEquals(
                List.of(new IntValue(30)),
                state.getOut().toList()
        );
    }

    @Test
    void testSafeGarbageCollection() throws Exception {

        /*
         * Ref int v;
         * new(v, 20);
         * Ref Ref int a;
         * new(a, v);
         * new(v, 30);
         * print(rH(rH(a)));
         */

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "v",
                        new RefType(new IntType())
                ),
                new CompStmt(
                        new NewStmt(
                                "v",
                                new ValueExp(new IntValue(20))
                        ),
                        new CompStmt(
                                new VarDeclStmt(
                                        "a",
                                        new RefType(
                                                new RefType(
                                                        new IntType()
                                                )
                                        )
                                ),
                                new CompStmt(
                                        new NewStmt(
                                                "a",
                                                new VarExp("v")
                                        ),
                                        new CompStmt(
                                                new NewStmt(
                                                        "v",
                                                        new ValueExp(
                                                                new IntValue(30)
                                                        )
                                                ),
                                                new PrintStmt(
                                                        new ReadHeapExp(
                                                                new ReadHeapExp(
                                                                        new VarExp("a")
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = createController(state);

        controller.allStep();

        assertEquals(
                3,
                state.getHeap().getContent().size()
        );

        assertEquals(
                List.of(new IntValue(20)),
                state.getOut().toList()
        );
    }

    @Test
    void testRepositoryEmptyAfterExecution()
            throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        IRepository repo = new Repository(
                state,
                tempDir.resolve("log.txt").toString()
        );

        Controller controller = new Controller(repo, false);

        assertEquals(1, repo.getPrgList().size());

        controller.allStep();

        assertTrue(repo.getPrgList().isEmpty());
    }

    @Test
    void testControllerPropagatesStatementException() {

        IStmt program = new AssignStmt(
                "undeclaredVariable",
                new ValueExp(new IntValue(10))
        );

        PrgState state = PrgState.of(program);

        Controller controller = createController(state);

        assertThrows(
                StatementException.class,
                controller::allStep
        );
    }
}