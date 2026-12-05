package model;

import error.InvalidStateTransitionException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public final class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLogObserver auditLog;
    public CommandHistory(AuditLogObserver auditLog) { this.auditLog = Objects.requireNonNull(auditLog); }

    public void execute(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        auditLog.recordCommandAction("EXECUTE " + command.description());
    }
    public void undo() {
        if (undoStack.isEmpty()) throw new InvalidStateTransitionException("there is no command to undo");
        Command command = undoStack.pop();
        try {
            command.undo();
            redoStack.push(command);
            auditLog.recordCommandAction("UNDO " + command.description());
        } catch (RuntimeException ex) {
            undoStack.push(command);
            auditLog.recordCommandAction("UNDO_FAILED " + command.description() + " | " + ex.getMessage());
            throw ex;
        }
    }
    public void redo() {
        if (redoStack.isEmpty()) throw new InvalidStateTransitionException("there is no command to redo");
        Command command = redoStack.pop();
        try {
            command.redo();
            undoStack.push(command);
            auditLog.recordCommandAction("REDO " + command.description());
        } catch (RuntimeException ex) {
            redoStack.push(command);
            auditLog.recordCommandAction("REDO_FAILED " + command.description() + " | " + ex.getMessage());
            throw ex;
        }
    }
}
