package io.github.ppzxc.boilerplate.adapter.input.http.todo;

import io.github.ppzxc.boilerplate.application.port.input.InvalidTodoException;
import io.github.ppzxc.boilerplate.application.port.input.TodoNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/// Translates application exceptions into HTTP problem responses.
@RestControllerAdvice
public final class TodoExceptionHandler {

    /// Creates the handler.
    public TodoExceptionHandler() {
        // Spring instantiates this class.
    }

    @ExceptionHandler
    /* package */ ProblemDetail handle(final TodoNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler
    /* package */ ProblemDetail handle(final InvalidTodoException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}
