package io.github.ppzxc.boilerplate.application.service;

import io.github.ppzxc.boilerplate.application.port.input.GetTodoQuery;
import io.github.ppzxc.boilerplate.application.port.input.GetTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.TodoNotFoundException;
import io.github.ppzxc.boilerplate.application.port.input.TodoView;
import io.github.ppzxc.boilerplate.application.port.output.LoadTodoPort;
import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;

/// Reads a stored to-do.
public final class GetTodoService implements GetTodoUseCase {

    private final LoadTodoPort loadTodo;

    /// Creates the service.
    ///
    /// @param loadTodo loads the to-do
    public GetTodoService(final LoadTodoPort loadTodo) {
        this.loadTodo = loadTodo;
    }

    @Override
    public TodoView get(final GetTodoQuery query) {
        final Todo todo =
                loadTodo.load(new TodoId(query.id())).orElseThrow(() -> new TodoNotFoundException(query.id()));
        return new TodoView(todo.id().value(), todo.title().value(), todo.completed());
    }
}
