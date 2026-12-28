package io.github.ppzxc.boilerplate.application.service;

import io.github.ppzxc.boilerplate.application.port.input.InvalidTodoException;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoCommand;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoResult;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.output.SaveTodoPort;
import io.github.ppzxc.boilerplate.domain.todo.Title;
import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;
import java.util.UUID;

/// Registers a new to-do and stores it.
public final class RegisterTodoService implements RegisterTodoUseCase {

    private final SaveTodoPort saveTodo;

    /// Creates the service.
    ///
    /// @param saveTodo stores the new to-do
    public RegisterTodoService(final SaveTodoPort saveTodo) {
        this.saveTodo = saveTodo;
    }

    @Override
    public RegisterTodoResult register(final RegisterTodoCommand command) {
        final Todo todo = Todo.open(new TodoId(UUID.randomUUID()), titleOf(command));
        saveTodo.save(todo);
        return new RegisterTodoResult(todo.id().value());
    }

    private static Title titleOf(final RegisterTodoCommand command) {
        try {
            return new Title(command.title());
        } catch (final IllegalArgumentException exception) {
            throw new InvalidTodoException(exception);
        }
    }
}
