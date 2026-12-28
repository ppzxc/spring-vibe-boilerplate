package io.github.ppzxc.boilerplate.application.port.input;

import java.util.UUID;

/// The outcome of a registration.
///
/// @param id the identity of the new to-do
public record RegisterTodoResult(UUID id) {}
