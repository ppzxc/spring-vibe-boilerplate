package io.github.ppzxc.boilerplate.adapter.input.http.todo;

import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoCommand;
import io.github.ppzxc.boilerplate.application.port.input.CompleteTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.GetTodoQuery;
import io.github.ppzxc.boilerplate.application.port.input.GetTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoCommand;
import io.github.ppzxc.boilerplate.application.port.input.RegisterTodoUseCase;
import io.github.ppzxc.boilerplate.application.port.input.TodoView;
import java.net.URI;
import java.util.Objects;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/// Exposes the to-do use cases over HTTP.
@RestController
@RequestMapping("/todos")
public final class TodoController {

    private final RegisterTodoUseCase registerTodo;
    private final CompleteTodoUseCase completeTodo;
    private final GetTodoUseCase getTodo;

    /// Creates the controller.
    ///
    /// @param registerTodo registers a to-do
    /// @param completeTodo completes a to-do
    /// @param getTodo reads a to-do
    public TodoController(
            final RegisterTodoUseCase registerTodo,
            final CompleteTodoUseCase completeTodo,
            final GetTodoUseCase getTodo) {
        this.registerTodo = registerTodo;
        this.completeTodo = completeTodo;
        this.getTodo = getTodo;
    }

    /// Registers a to-do.
    ///
    /// @param request the to-do to register
    /// @return an empty response that points to the new to-do
    @PostMapping
    public ResponseEntity<Void> register(@RequestBody final RegisterTodoRequest request) {
        final String title = Objects.requireNonNullElse(request.title(), "");
        final UUID id = registerTodo.register(new RegisterTodoCommand(title)).id();
        return ResponseEntity.created(URI.create("/todos/" + id)).build();
    }

    /// Completes a to-do.
    ///
    /// @param id the identity
    @PostMapping("/{id}/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void complete(@PathVariable final UUID id) {
        completeTodo.complete(new CompleteTodoCommand(id));
    }

    /// Reads a to-do.
    ///
    /// @param id the identity
    /// @return the to-do
    @GetMapping("/{id}")
    public TodoResponse get(@PathVariable final UUID id) {
        final TodoView todo = getTodo.get(new GetTodoQuery(id));
        return new TodoResponse(todo.id(), todo.title(), todo.completed());
    }
}
