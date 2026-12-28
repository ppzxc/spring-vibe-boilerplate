package io.github.ppzxc.boilerplate.application.port.input;

import java.io.Serial;

/// The caller sent a to-do that breaks a domain rule.
public final class InvalidTodoException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /// Creates the exception.
    ///
    /// @param cause the broken domain rule
    public InvalidTodoException(final IllegalArgumentException cause) {
        super(cause.getMessage(), cause);
    }
}
