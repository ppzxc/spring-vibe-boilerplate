package io.github.ppzxc.boilerplate.application.port.input;

import java.util.UUID;

/// Asks for one to-do.
///
/// @param id the identity of the to-do
public record GetTodoQuery(UUID id) {}
