package io.github.ppzxc.boilerplate.application.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.GetTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.output.LoadTodoPort;
import io.github.ppzxc.boilerplate.application.port.output.SaveTodoPort;
import io.github.ppzxc.boilerplate.application.service.CompleteTodoService;
import io.github.ppzxc.boilerplate.application.service.GetTodoService;
import io.github.ppzxc.boilerplate.application.service.RegisterTodoService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class ApplicationAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ApplicationAutoConfiguration.class))
            .withBean(LoadTodoPort.class, () -> id -> Optional.empty())
            .withBean(SaveTodoPort.class, () -> todo -> {});

    @Test
    void everyUseCaseHasItsService() {
        runner.run(context -> {
            assertThat(context.getBean(RegisterTodoUseCase.class)).isInstanceOf(RegisterTodoService.class);
            assertThat(context.getBean(CompleteTodoUseCase.class)).isInstanceOf(CompleteTodoService.class);
            assertThat(context.getBean(GetTodoUseCase.class)).isInstanceOf(GetTodoService.class);
        });
    }
}
