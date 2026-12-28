package io.github.ppzxc.boilerplate.application.port.input;

import java.util.UUID;

/// The outcome of a completion.
///
/// @param id the identity of the completed to-do
public record CompleteTodoResult(UUID id) {}
