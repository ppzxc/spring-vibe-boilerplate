package io.github.ppzxc.boilerplate.application.autoconfigure;

import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.GetTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.output.LoadTodoPort;
import io.github.ppzxc.boilerplate.application.port.output.SaveTodoPort;
import io.github.ppzxc.boilerplate.application.service.CompleteTodoService;
import io.github.ppzxc.boilerplate.application.service.GetTodoService;
import io.github.ppzxc.boilerplate.application.service.RegisterTodoService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/// Registers the use cases of the application module.
@AutoConfiguration
public final class ApplicationAutoConfiguration {

    /// Creates the configuration.
    public ApplicationAutoConfiguration() {
        // Spring instantiates this class.
    }

    @Bean
    /* package */ RegisterTodoUseCase registerTodoUseCase(final SaveTodoPort saveTodo) {
        return new RegisterTodoService(saveTodo);
    }

    @Bean
    /* package */ CompleteTodoUseCase completeTodoUseCase(final LoadTodoPort loadTodo, final SaveTodoPort saveTodo) {
        return new CompleteTodoService(loadTodo, saveTodo);
    }

    @Bean
    /* package */ GetTodoUseCase getTodoUseCase(final LoadTodoPort loadTodo) {
        return new GetTodoService(loadTodo);
    }
}
