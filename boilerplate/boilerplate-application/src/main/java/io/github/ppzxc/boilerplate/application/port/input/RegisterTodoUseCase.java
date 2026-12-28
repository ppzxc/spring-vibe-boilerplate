package io.github.ppzxc.boilerplate.application.port.input;

/// Registers a new to-do.
@FunctionalInterface
public interface RegisterTodoUseCase {

    /// Registers a new to-do.
    ///
    /// @param command what to register
    /// @return the identity of the new to-do
    /// @throws InvalidTodoException if the title is blank or too long
    RegisterTodoResult register(RegisterTodoCommand command);
}
