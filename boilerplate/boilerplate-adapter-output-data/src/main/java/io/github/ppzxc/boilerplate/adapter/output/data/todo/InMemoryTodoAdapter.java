package io.github.ppzxc.boilerplate.adapter.output.data.todo;

import io.github.ppzxc.boilerplate.application.port.output.LoadTodoPort;
import io.github.ppzxc.boilerplate.application.port.output.SaveTodoPort;
import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/// Keeps to-dos in memory.
// shortcut: data is lost on restart, replace this adapter when the project chooses a database.
public final class InMemoryTodoAdapter implements SaveTodoPort, LoadTodoPort {

    private final Map<TodoId, Todo> todos = new ConcurrentHashMap<>();

    /// Creates an empty store.
    public InMemoryTodoAdapter() {
        // The store starts empty.
    }

    @Override
    public void save(final Todo todo) {
        todos.put(todo.id(), todo);
    }

    @Override
    public Optional<Todo> load(final TodoId id) {
        return Optional.ofNullable(todos.get(id));
    }
}
