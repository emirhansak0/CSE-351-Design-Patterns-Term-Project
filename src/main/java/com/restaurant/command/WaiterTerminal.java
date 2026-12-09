package com.restaurant.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Invoker in the Command pattern: executes waiter commands and keeps a history
 * so the most recent one can be undone.
 */
public class WaiterTerminal {

    private final Deque<Command> history = new ArrayDeque<>();

    /** Executes the command and records it; a command that fails is not recorded. */
    public void executeCommand(Command command) {
        Objects.requireNonNull(command, "Command must not be null");
        command.execute();
        history.push(command);
    }

    /**
     * Undoes the most recent command. If the undo is rejected the command stays in the
     * history, because an action that cannot be reverted must not be silently skipped.
     *
     * @return the command that was undone
     * @throws IllegalStateException if there is nothing to undo or the undo is not allowed
     * @throws UnsupportedOperationException if the last command cannot be undone at all
     */
    public Command undoLast() {
        Command last = history.peek();
        if (last == null) {
            throw new IllegalStateException("Nothing to undo.");
        }
        last.undo();
        history.pop();
        return last;
    }

    /** @return snapshot of executed commands, most recent first */
    public List<Command> getHistory() {
        return List.copyOf(history);
    }
}
