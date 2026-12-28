package io.github.ppzxc.boilerplate.application.port.input;

/// Reads one to-do.
@FunctionalInterface
public interface GetTodoUseCase {

    /// Reads one to-do.
    ///
    /// @param query which to-do to read
    /// @return the to-do
    /// @throws TodoNotFoundException if the to-do does not exist
    TodoView get(GetTodoQuery query);
}
