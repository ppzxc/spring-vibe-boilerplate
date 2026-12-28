package io.github.ppzxc.boilerplate.adapter.input.http;

import io.github.ppzxc.boilerplate.adapter.input.http.todo.TodoController;
import io.github.ppzxc.boilerplate.adapter.input.http.todo.TodoExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/// Registers the HTTP input adapters.
@AutoConfiguration
@Import({TodoController.class, TodoExceptionHandler.class})
public final class HttpAdapterAutoConfiguration {

    /// Creates the configuration.
    public HttpAdapterAutoConfiguration() {
        // Spring instantiates this class.
    }
}
