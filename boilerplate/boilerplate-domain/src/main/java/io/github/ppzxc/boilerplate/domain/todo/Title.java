package io.github.ppzxc.boilerplate.domain.todo;

public record Title(String value) {

    public static final int MAX_LENGTH = 100;

    public Title {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Title must not be longer than " + MAX_LENGTH + " characters");
        }
    }
}
