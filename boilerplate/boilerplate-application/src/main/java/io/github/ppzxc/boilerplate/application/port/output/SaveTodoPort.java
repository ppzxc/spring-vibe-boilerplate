package io.github.ppzxc.boilerplate.application.port.output;

import io.github.ppzxc.boilerplate.domain.todo.Todo;

/// Stores a to-do.
@FunctionalInterface
public interface SaveTodoPort {

    /// Stores the to-do and replaces an earlier state with the same identity.
    ///
    /// @param todo the to-do to store
    void save(Todo todo);
}
