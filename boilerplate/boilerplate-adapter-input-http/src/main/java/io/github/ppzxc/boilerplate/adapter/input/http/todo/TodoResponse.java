package io.github.ppzxc.boilerplate.adapter.input.http.todo;

import java.util.UUID;

/// The body that describes one to-do.
///
/// @param id the identity
/// @param title the description
/// @param completed whether the work is done
public record TodoResponse(UUID id, String title, boolean completed) {}
