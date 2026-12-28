package io.github.ppzxc.boilerplate.adapter.input.http;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.ppzxc.boilerplate.adapter.input.http.todo.TodoController;
import io.github.ppzxc.boilerplate.adapter.input.http.todo.TodoExceptionHandler;
import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoResult;
import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.GetTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoResult;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.TodoView;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class HttpAdapterAutoConfigurationTest {

    private static final UUID ID = new UUID(0L, 1L);

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(HttpAdapterAutoConfiguration.class))
            .withBean(RegisterTodoUseCase.class, () -> command -> new RegisterTodoResult(ID))
            .withBean(CompleteTodoUseCase.class, () -> command -> new CompleteTodoResult(ID))
            .withBean(GetTodoUseCase.class, () -> query -> new TodoView(ID, "Write tests", true));

    @Test
    void controllerAndExceptionHandlerAreRegistered() {
        runner.run(context ->
                assertThat(context).hasSingleBean(TodoController.class).hasSingleBean(TodoExceptionHandler.class));
    }
}
