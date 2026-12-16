package interpreter;

import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;

public class Examples {

    private static IStmt sequence(IStmt... statements) {

        if (statements.length == 0) {
            return new NopStmt();
        }

        IStmt result = statements[statements.length - 1];

        for (int i = statements.length - 2; i >= 0; i--) {
            result = new CompStmt(statements[i], result);
        }

        return result;
    }

    public static final IStmt EX1 = sequence(
            new VarDeclStmt("v", new IntType()),
            new AssignStmt("v", new ValueExp(new IntValue(2))),
            new PrintStmt(new VarExp("v"))
    );

    public static final IStmt EX2 = sequence(
            new VarDeclStmt("a", new IntType()),
            new VarDeclStmt("b", new IntType()),
            new AssignStmt("a", new ValueExp(new IntValue(2))),
            new AssignStmt("b", new ValueExp(new IntValue(3))),
            new PrintStmt(
                    new ArithExp(
                            ArithOp.ADD,
                            new VarExp("a"),
                            new VarExp("b")
                    )
            )
    );

    public static final IStmt EX3 = sequence(
            new VarDeclStmt("a", new BoolType()),
            new VarDeclStmt("v", new IntType()),
            new AssignStmt(
                    "a", new ValueExp(new BoolValue(true))
            ),
            new IfStmt(
                    new VarExp("a"),
                    new AssignStmt(
                            "v", new ValueExp(new IntValue(2))
                    ),
                    new AssignStmt(
                            "v", new ValueExp(new IntValue(3))
                    )
            ),
            new PrintStmt(new VarExp("v"))
    );

    public static final IStmt EX4 = sequence(
            new VarDeclStmt("varf", new StringType()),
            new AssignStmt(
                    "varf",
                    new ValueExp(new StringValue("test.in"))
            ),
            new OpenRFileStmt(new VarExp("varf")),
            new VarDeclStmt("varc", new IntType()),
            new ReadFileStmt(new VarExp("varf"), "varc"),
            new PrintStmt(new VarExp("varc")),
            new ReadFileStmt(new VarExp("varf"), "varc"),
            new PrintStmt(new VarExp("varc")),
            new CloseRFileStmt(new VarExp("varf"))
    );

    public static final IStmt EX5 = sequence(
            new VarDeclStmt("a", new IntType()),
            new VarDeclStmt("b", new IntType()),
            new AssignStmt("a", new ValueExp(new IntValue(5))),
            new AssignStmt("b", new ValueExp(new IntValue(7))),
            new IfStmt(
                    new RelationalExp(
                            RelOp.LT,
                            new VarExp("a"),
                            new VarExp("b")
                    ),
                    new PrintStmt(new VarExp("a")),
                    new PrintStmt(new VarExp("b"))
            )
    );

    public static final IStmt EX6 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),
            new NewStmt("v", new ValueExp(new IntValue(20))),
            new VarDeclStmt(
                    "a",
                    new RefType(new RefType(new IntType()))
            ),
            new NewStmt("a", new VarExp("v")),
            new PrintStmt(new VarExp("v")),
            new PrintStmt(new VarExp("a"))
    );

    public static final IStmt EX7 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),
            new NewStmt("v", new ValueExp(new IntValue(20))),
            new VarDeclStmt(
                    "a",
                    new RefType(new RefType(new IntType()))
            ),
            new NewStmt("a", new VarExp("v")),
            new PrintStmt(
                    new ReadHeapExp(new VarExp("v"))
            ),
            new PrintStmt(
                    new ArithExp(
                            ArithOp.ADD,
                            new ReadHeapExp(
                                    new ReadHeapExp(
                                            new VarExp("a")
                                    )
                            ),
                            new ValueExp(new IntValue(5))
                    )
            )
    );

    public static final IStmt EX8 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),
            new NewStmt("v", new ValueExp(new IntValue(20))),
            new PrintStmt(
                    new ReadHeapExp(new VarExp("v"))
            ),
            new WriteHeapStmt(
                    "v", new ValueExp(new IntValue(30))
            ),
            new PrintStmt(
                    new ArithExp(
                            ArithOp.ADD,
                            new ReadHeapExp(new VarExp("v")),
                            new ValueExp(new IntValue(5))
                    )
            )
    );

    public static final IStmt EX9 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),
            new NewStmt("v", new ValueExp(new IntValue(20))),
            new VarDeclStmt(
                    "a",
                    new RefType(new RefType(new IntType()))
            ),
            new NewStmt("a", new VarExp("v")),
            new NewStmt("v", new ValueExp(new IntValue(30))),
            new PrintStmt(
                    new ReadHeapExp(
                            new ReadHeapExp(new VarExp("a"))
                    )
            )
    );

    public static final IStmt EX10 = sequence(
            new VarDeclStmt("v", new IntType()),
            new AssignStmt("v", new ValueExp(new IntValue(4))),
            new WhileStmt(
                    new RelationalExp(
                            RelOp.GT,
                            new VarExp("v"),
                            new ValueExp(new IntValue(0))
                    ),
                    sequence(
                            new PrintStmt(new VarExp("v")),
                            new AssignStmt(
                                    "v",
                                    new ArithExp(
                                            ArithOp.SUB,
                                            new VarExp("v"),
                                            new ValueExp(new IntValue(1))
                                    )
                            )
                    )
            ),
            new PrintStmt(new VarExp("v"))
    );

    public static final IStmt EX11 = sequence(
            new VarDeclStmt("v", new IntType()),
            new VarDeclStmt("a", new RefType(new IntType())),

            new AssignStmt(
                    "v", new ValueExp(new IntValue(10))
            ),

            new NewStmt(
                    "a", new ValueExp(new IntValue(22))
            ),

            new ForkStmt(
                    sequence(
                            new WriteHeapStmt(
                                    "a",
                                    new ValueExp(new IntValue(30))
                            ),
                            new AssignStmt(
                                    "v",
                                    new ValueExp(new IntValue(32))
                            ),
                            new PrintStmt(new VarExp("v")),
                            new PrintStmt(
                                    new ReadHeapExp(new VarExp("a"))
                            )
                    )
            ),

            new PrintStmt(new VarExp("v")),

            new PrintStmt(
                    new ReadHeapExp(new VarExp("a"))
            )
    );
}