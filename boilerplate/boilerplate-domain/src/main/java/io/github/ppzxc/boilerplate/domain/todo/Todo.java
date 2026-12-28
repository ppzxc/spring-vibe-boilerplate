package io.github.ppzxc.boilerplate.domain.todo;

public record Todo(TodoId id, Title title, boolean completed) {

    public static Todo open(final TodoId id, final Title title) {
        return new Todo(id, title, false);
    }

    public Todo complete() {
        return new Todo(id, title, true);
    }
}
