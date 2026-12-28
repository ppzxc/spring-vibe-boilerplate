package io.github.ppzxc.boilerplate.application.port.input;

@FunctionalInterface
public interface CompleteTodoUseCase {

    CompleteTodoResult complete(CompleteTodoCommand command);
}
