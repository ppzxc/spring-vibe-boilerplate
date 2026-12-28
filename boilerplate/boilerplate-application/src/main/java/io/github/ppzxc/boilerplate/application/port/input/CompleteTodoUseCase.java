package io.github.ppzxc.boilerplate.application.port.input;

/// Completes a to-do.
@FunctionalInterface
public interface CompleteTodoUseCase {

    /// Completes a to-do. Completing it again changes nothing.
    ///
    /// @param command what to complete
    /// @return the identity of the completed to-do
    /// @throws TodoNotFoundException if the to-do does not exist
    CompleteTodoResult complete(CompleteTodoCommand command);
}
