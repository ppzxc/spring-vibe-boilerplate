package io.github.ppzxc.boilerplate.application.port.input;

import java.io.Serial;
import java.util.UUID;

/// The requested to-do does not exist.
public final class TodoNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /// Creates the exception.
    ///
    /// @param id the identity that was not found
    public TodoNotFoundException(final UUID id) {
        super("Todo " + id + " does not exist");
    }
}
