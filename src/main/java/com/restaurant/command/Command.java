package com.restaurant.command;

/** Command in the Command pattern: a waiter action packaged as an object. */
public interface Command {

    void execute();

    /** Reverts the effect of {@link #execute()}, or throws if it cannot be reverted. */
    void undo();
}
