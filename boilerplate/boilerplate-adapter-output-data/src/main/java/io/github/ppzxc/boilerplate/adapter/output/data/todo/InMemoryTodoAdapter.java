package io.github.ppzxc.boilerplate.adapter.output.data.todo;

import io.github.ppzxc.boilerplate.application.port.output.LoadTodoPort;
import io.github.ppzxc.boilerplate.application.port.output.SaveTodoPort;
import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/// Keeps to-dos in memory.
public final class InMemoryTodoAdapter implements SaveTodoPort, LoadTodoPort {

    private final Map<TodoId, Todo> todos = new ConcurrentHashMap<>();

    @Override
    public void save(final Todo todo) {
        todos.put(todo.id(), todo);
    }

    @Override
    public Optional<Todo> load(final TodoId id) {
        return Optional.ofNullable(todos.get(id));
    }
}
