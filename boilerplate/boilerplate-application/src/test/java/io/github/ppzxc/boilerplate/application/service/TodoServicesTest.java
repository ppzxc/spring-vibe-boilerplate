package io.github.ppzxc.boilerplate.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoCommand;
import io.github.ppzxc.boilerplate.application.port.input.GetTodoQuery;
import io.github.ppzxc.boilerplate.application.port.input.InvalidTodoException;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoCommand;
import io.github.ppzxc.boilerplate.application.port.input.TodoNotFoundException;
import io.github.ppzxc.boilerplate.application.port.input.TodoView;
import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

class TodoServicesTest {

    private static final String TITLE = "Write tests";

    private final Map<TodoId, Todo> stored = new ConcurrentHashMap<>();
    private final RegisterTodoService register = new RegisterTodoService(todo -> stored.put(todo.id(), todo));
    private final CompleteTodoService complete =
            new CompleteTodoService(id -> Optional.ofNullable(stored.get(id)), todo -> stored.put(todo.id(), todo));
    private final GetTodoService get = new GetTodoService(id -> Optional.ofNullable(stored.get(id)));

    @Test
    void registeredTodoIsOpen() {
        final UUID id = register.register(new RegisterTodoCommand(TITLE)).id();

        assertThat(get.get(new GetTodoQuery(id))).isEqualTo(new TodoView(id, TITLE, /* completed= */ false));
    }

    @Test
    void everyTodoGetsItsOwnIdentity() {
        final UUID first = register.register(new RegisterTodoCommand("First")).id();
        final UUID second = register.register(new RegisterTodoCommand("Second")).id();

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void completedTodoIsStored() {
        final UUID id = register.register(new RegisterTodoCommand(TITLE)).id();

        final UUID completed = complete.complete(new CompleteTodoCommand(id)).id();

        assertThat(get.get(new GetTodoQuery(completed))).isEqualTo(new TodoView(id, TITLE, /* completed= */ true));
    }

    @Test
    void invalidTitleIsRejected() {
        assertThatExceptionOfType(InvalidTodoException.class)
                .isThrownBy(() -> register.register(new RegisterTodoCommand(" ")))
                .withMessage("Title must not be blank");
    }

    @Test
    void unknownTodoCannotBeRead() {
        final UUID id = UUID.randomUUID();

        assertThatExceptionOfType(TodoNotFoundException.class)
                .isThrownBy(() -> get.get(new GetTodoQuery(id)))
                .withMessageContaining(id.toString());
    }

    @Test
    void unknownTodoCannotBeCompleted() {
        final UUID id = UUID.randomUUID();

        assertThatExceptionOfType(TodoNotFoundException.class)
                .isThrownBy(() -> complete.complete(new CompleteTodoCommand(id)))
                .withMessageContaining(id.toString());
    }
}
