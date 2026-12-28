package io.github.ppzxc.boilerplate.application.port.output;

import io.github.ppzxc.boilerplate.domain.todo.Todo;

@FunctionalInterface
public interface SaveTodoPort {

    void save(Todo todo);
}
