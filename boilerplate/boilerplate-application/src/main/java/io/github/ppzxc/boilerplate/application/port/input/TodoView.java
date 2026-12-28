package io.github.ppzxc.boilerplate.application.port.input;

import java.util.UUID;

/// A to-do as callers see it.
///
/// @param id the identity
/// @param title the description
/// @param completed whether the work is done
public record TodoView(UUID id, String title, boolean completed) {}
