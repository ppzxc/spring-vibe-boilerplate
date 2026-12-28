package io.github.ppzxc.boilerplate.application.service;

import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoCommand;
import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoResult;
import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.TodoNotFoundException;
import io.github.ppzxc.boilerplate.application.port.output.LoadTodoPort;
import io.github.ppzxc.boilerplate.application.port.output.SaveTodoPort;
import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;

/// Completes a stored to-do.
public final class CompleteTodoService implements CompleteTodoUseCase {

    private final LoadTodoPort loadTodo;
    private final SaveTodoPort saveTodo;

    /// Creates the service.
    ///
    /// @param loadTodo loads the to-do
    /// @param saveTodo stores the completed to-do
    public CompleteTodoService(final LoadTodoPort loadTodo, final SaveTodoPort saveTodo) {
        this.loadTodo = loadTodo;
        this.saveTodo = saveTodo;
    }

    @Override
    public CompleteTodoResult complete(final CompleteTodoCommand command) {
        final Todo completed = loadTodo.load(new TodoId(command.id()))
                .orElseThrow(() -> new TodoNotFoundException(command.id()))
                .complete();
        saveTodo.save(completed);
        return new CompleteTodoResult(completed.id().value());
    }
}
