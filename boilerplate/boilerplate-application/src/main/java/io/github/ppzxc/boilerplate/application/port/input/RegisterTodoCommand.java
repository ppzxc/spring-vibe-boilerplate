package io.github.ppzxc.boilerplate.application.port.input;

/// Asks to register a to-do.
///
/// @param title the description
public record RegisterTodoCommand(String title) {}
