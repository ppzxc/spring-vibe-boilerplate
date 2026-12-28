package io.github.ppzxc.boilerplate.application.port.input;

import java.io.Serial;

public final class InvalidTodoException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidTodoException(final IllegalArgumentException cause) {
        super(cause.getMessage(), cause);
    }
}
