package io.github.ppzxc.boilerplate.application.port.input;

import java.util.UUID;

/// Asks to complete a to-do.
///
/// @param id the identity of the to-do
public record CompleteTodoCommand(UUID id) {}
