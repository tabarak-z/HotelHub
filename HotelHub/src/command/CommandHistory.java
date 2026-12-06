package command;

import error.InvalidBookingException;
import java.util.*;
import java.util.function.Consumer;

public final class CommandHistory {
    private final Deque<Command> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    private final Consumer<String> audit;
    public CommandHistory(Consumer<String> audit) { this.audit = Objects.requireNonNull(audit); }
    public void execute(Command c) {
        c.execute();
        undo.push(c); redo.clear();
        audit.accept("EXECUTE " + c.getClass().getSimpleName());
    }
    public void undo() {
        if (undo.isEmpty()) throw new InvalidBookingException("Nothing to undo");
        Command c = undo.peek();
        c.undo(); undo.pop(); redo.push(c);
        audit.accept("UNDO " + c.getClass().getSimpleName());
    }
    public void redo() {
        if (redo.isEmpty()) throw new InvalidBookingException("Nothing to redo");
        Command c = redo.peek();
        c.execute(); redo.pop(); undo.push(c);
        audit.accept("REDO " + c.getClass().getSimpleName());
    }
}