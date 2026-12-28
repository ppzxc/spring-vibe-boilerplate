package io.github.ppzxc.boilerplate.domain.todo;

import java.util.UUID;

/// Identifies a to-do.
///
/// @param value the unique value
public record TodoId(UUID value) {}
