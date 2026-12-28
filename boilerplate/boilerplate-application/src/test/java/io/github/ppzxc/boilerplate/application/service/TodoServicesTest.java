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
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TodoServicesTest {

    private final Map<TodoId, Todo> stored = new HashMap<>();
    private final RegisterTodoService register = new RegisterTodoService(todo -> stored.put(todo.id(), todo));
    private final CompleteTodoService complete =
            new CompleteTodoService(id -> Optional.ofNullable(stored.get(id)), todo -> stored.put(todo.id(), todo));
    private final GetTodoService get = new GetTodoService(id -> Optional.ofNullable(stored.get(id)));

    @Test
    void registeredTodoIsOpen() {
        final UUID id =
                register.register(new RegisterTodoCommand("Write tests")).id();

        assertThat(get.get(new GetTodoQuery(id))).isEqualTo(new TodoView(id, "Write tests", /* completed= */ false));
    }

    @Test
    void everyTodoGetsItsOwnIdentity() {
        final UUID first = register.register(new RegisterTodoCommand("First")).id();
        final UUID second = register.register(new RegisterTodoCommand("Second")).id();

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void completedTodoIsStored() {
        final UUID id =
                register.register(new RegisterTodoCommand("Write tests")).id();

        assertThat(complete.complete(new CompleteTodoCommand(id)).id()).isEqualTo(id);
        assertThat(get.get(new GetTodoQuery(id)).completed()).isTrue();
    }

    @Test
    void invalidTitleIsRejectedAndNotStored() {
        assertThatExceptionOfType(InvalidTodoException.class)
                .isThrownBy(() -> register.register(new RegisterTodoCommand(" ")))
                .withMessage("Title must not be blank");
        assertThat(stored).isEmpty();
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
        assertThat(stored).isEmpty();
    }
}
