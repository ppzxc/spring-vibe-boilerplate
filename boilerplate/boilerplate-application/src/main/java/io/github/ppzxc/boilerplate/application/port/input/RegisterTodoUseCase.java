package io.github.ppzxc.boilerplate.application.port.input;

@FunctionalInterface
public interface RegisterTodoUseCase {

    RegisterTodoResult register(RegisterTodoCommand command);
}
