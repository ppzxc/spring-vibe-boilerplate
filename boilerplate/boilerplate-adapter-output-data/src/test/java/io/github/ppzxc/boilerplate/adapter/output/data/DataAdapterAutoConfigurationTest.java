package io.github.ppzxc.boilerplate.adapter.output.data;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.ppzxc.boilerplate.application.port.output.LoadTodoPort;
import io.github.ppzxc.boilerplate.application.port.output.SaveTodoPort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class DataAdapterAutoConfigurationTest {

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(DataAdapterAutoConfiguration.class));

    @Test
    void everyOutputPortHasOneAdapter() {
        runner.run(
                context -> assertThat(context).hasSingleBean(LoadTodoPort.class).hasSingleBean(SaveTodoPort.class));
    }
}
