package io.github.ppzxc.boilerplate.application.port.output;

import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;
import java.util.Optional;

/// Loads a stored to-do.
@FunctionalInterface
public interface LoadTodoPort {

    /// Loads a stored to-do.
    ///
    /// @param id the identity
    /// @return the to-do, or empty if it does not exist
    Optional<Todo> load(TodoId id);
}
