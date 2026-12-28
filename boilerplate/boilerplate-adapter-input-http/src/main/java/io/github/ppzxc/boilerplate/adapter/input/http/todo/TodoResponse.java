package io.github.ppzxc.boilerplate.adapter.input.http.todo;

import java.util.UUID;

public record TodoResponse(UUID id, String title, boolean completed) {}
