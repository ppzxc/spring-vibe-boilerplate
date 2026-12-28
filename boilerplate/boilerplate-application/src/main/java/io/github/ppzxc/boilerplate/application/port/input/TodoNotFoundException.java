package io.github.ppzxc.boilerplate.application.port.input;

import java.io.Serial;
import java.util.UUID;

public final class TodoNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public TodoNotFoundException(final UUID id) {
        super("Todo " + id + " does not exist");
    }
}
