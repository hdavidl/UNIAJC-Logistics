package co.edu.uniajc.logistics.command;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CommandInvoker {
    private final Deque<OrderCommand> history = new ArrayDeque<>();
    public void execute(OrderCommand command) { command.execute(); history.push(command); }
    public void undoLast() {
        if (history.isEmpty()) throw new IllegalStateException("No hay operaciones para deshacer");
        history.pop().undo();
    }
}
