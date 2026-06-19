package com.idcardmaker.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.function.Function;

public final class HistoryManager<T> {

    private final int capacity;
    private final Function<T, T> copier;
    private final Deque<T> undoStack = new ArrayDeque<>();
    private final Deque<T> redoStack = new ArrayDeque<>();

    public HistoryManager(int capacity, Function<T, T> copier) {
        this.capacity = Math.max(1, capacity);
        this.copier = copier;
    }

    public HistoryManager(int capacity) {
        this(capacity, Function.identity());
    }

    public void push(T state) {
        if (state == null) return;
        undoStack.push(copier.apply(state));
        redoStack.clear();
        while (undoStack.size() > capacity) {
            undoStack.removeLast();
        }
    }

    public Optional<T> undo() {
        if (undoStack.size() <= 1) return Optional.empty();
        T current = undoStack.pop();
        redoStack.push(copier.apply(current));
        return Optional.ofNullable(copier.apply(undoStack.peek()));
    }

    public Optional<T> redo() {
        if (redoStack.isEmpty()) return Optional.empty();
        T state = redoStack.pop();
        undoStack.push(copier.apply(state));
        return Optional.of(copier.apply(state));
    }
}
