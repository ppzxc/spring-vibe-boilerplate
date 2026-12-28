package io.github.ppzxc.boilerplate.application.port.input;

import java.util.UUID;

public record TodoView(UUID id, String title, boolean completed) {}
