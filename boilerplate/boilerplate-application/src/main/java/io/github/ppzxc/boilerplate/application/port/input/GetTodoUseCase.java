package io.github.ppzxc.boilerplate.application.port.input;

@FunctionalInterface
public interface GetTodoUseCase {

    TodoView get(GetTodoQuery query);
}
