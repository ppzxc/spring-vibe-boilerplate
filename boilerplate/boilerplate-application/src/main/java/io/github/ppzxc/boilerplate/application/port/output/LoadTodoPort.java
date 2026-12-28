package io.github.ppzxc.boilerplate.application.port.output;

import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;
import java.util.Optional;

@FunctionalInterface
public interface LoadTodoPort {

    Optional<Todo> load(TodoId id);
}
