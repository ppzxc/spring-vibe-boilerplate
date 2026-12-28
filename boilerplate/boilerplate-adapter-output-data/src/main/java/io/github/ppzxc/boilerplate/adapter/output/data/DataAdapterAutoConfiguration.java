package io.github.ppzxc.boilerplate.adapter.output.data;

import io.github.ppzxc.boilerplate.adapter.output.data.todo.InMemoryTodoAdapter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/// Registers the output adapters that store data.
@AutoConfiguration
@Import(InMemoryTodoAdapter.class)
public final class DataAdapterAutoConfiguration {

    /// Creates the configuration.
    public DataAdapterAutoConfiguration() {
        // Spring instantiates this class.
    }
}
