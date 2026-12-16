package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

public class Main {

    private static void addExample(
            TextMenu menu,
            String key,
            IStmt example
    ) {

        PrgState state = PrgState.of(example);

        IRepository repository = new Repository(
                state,
                "log" + key + ".txt"
        );

        Controller controller = new Controller(
                repository,
                false
        );

        menu.addCommand(
                new RunExampleCommand(
                        key,
                        example.toString(),
                        controller
                )
        );
    }

    public static void main(String[] args) {

        TextMenu menu = new TextMenu();

        menu.addCommand(new ExitCommand("0", "Exit"));

        addExample(menu, "1", Examples.EX1);
        addExample(menu, "2", Examples.EX2);
        addExample(menu, "3", Examples.EX3);
        addExample(menu, "4", Examples.EX4);
        addExample(menu, "5", Examples.EX5);
        addExample(menu, "6", Examples.EX6);
        addExample(menu, "7", Examples.EX7);
        addExample(menu, "8", Examples.EX8);
        addExample(menu, "9", Examples.EX9);
        addExample(menu, "10", Examples.EX10);
        addExample(menu, "11", Examples.EX11);

        menu.show();
    }
}