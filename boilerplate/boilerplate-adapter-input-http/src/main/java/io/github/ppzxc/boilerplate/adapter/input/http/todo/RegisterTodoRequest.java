package io.github.ppzxc.boilerplate.adapter.input.http.todo;

import org.jspecify.annotations.Nullable;

/// The body of a registration request.
///
/// @param title the description, null when the client did not send it
public record RegisterTodoRequest(@Nullable String title) {}
