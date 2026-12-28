package io.github.ppzxc.boilerplate.adapter.output.data.todo;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.ppzxc.boilerplate.domain.todo.Title;
import io.github.ppzxc.boilerplate.domain.todo.Todo;
import io.github.ppzxc.boilerplate.domain.todo.TodoId;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryTodoAdapterTest {

    private final InMemoryTodoAdapter adapter = new InMemoryTodoAdapter();
    private final Todo todo = Todo.open(new TodoId(UUID.randomUUID()), new Title("Write tests"));

    @Test
    void unknownTodoIsEmpty() {
        assertThat(adapter.load(todo.id())).isEmpty();
    }

    @Test
    void savingAgainReplacesTheState() {
        adapter.save(todo);
        adapter.save(todo.complete());

        assertThat(adapter.load(todo.id())).contains(todo.complete());
    }
}
