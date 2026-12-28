package io.github.ppzxc.boilerplate.adapter.input.http.todo;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoResult;
import io.github.ppzxc.boilerplate.application.port.input.InvalidTodoException;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoResult;
import io.github.ppzxc.boilerplate.application.port.input.TodoNotFoundException;
import io.github.ppzxc.boilerplate.application.port.input.TodoView;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TodoControllerTest {

    private static final UUID KNOWN = new UUID(0L, 1L);
    private static final UUID UNKNOWN = new UUID(0L, 2L);

    private final MockMvcTester mvc = MockMvcTester.create(MockMvcBuilders.standaloneSetup(new TodoController(
                    command -> {
                        if (command.title().isEmpty()) {
                            throw new InvalidTodoException(new IllegalArgumentException("Title must not be blank"));
                        }
                        return new RegisterTodoResult(KNOWN);
                    },
                    command -> {
                        requireKnown(command.id());
                        return new CompleteTodoResult(KNOWN);
                    },
                    query -> {
                        requireKnown(query.id());
                        return new TodoView(KNOWN, "Write tests", true);
                    }))
            .setControllerAdvice(new TodoExceptionHandler())
            .build());

    @Test
    void registrationPointsToTheNewTodo() {
        assertThat(mvc.post()
                        .uri("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"title": "Write tests"}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "/todos/" + KNOWN);
    }

    @Test
    void missingTitleIsABadRequest() {
        assertThat(mvc.post()
                        .uri("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("Title must not be blank");
    }

    @Test
    void completionReturnsNoContent() {
        assertThat(mvc.post().uri("/todos/{id}/complete", KNOWN)).hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void unknownTodoCannotBeCompleted() {
        assertThat(mvc.post().uri("/todos/{id}/complete", UNKNOWN)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void knownTodoIsReturned() {
        assertThat(mvc.get().uri("/todos/{id}", KNOWN))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .isStrictlyEqualTo("""
                        {"id": "%s", "title": "Write tests", "completed": true}\
                        """.formatted(KNOWN));
    }

    @Test
    void unknownTodoIsNotFound() {
        assertThat(mvc.get().uri("/todos/{id}", UNKNOWN))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("Todo " + UNKNOWN + " does not exist");
    }

    private static void requireKnown(final UUID id) {
        if (!id.equals(KNOWN)) {
            throw new TodoNotFoundException(id);
        }
    }
}
