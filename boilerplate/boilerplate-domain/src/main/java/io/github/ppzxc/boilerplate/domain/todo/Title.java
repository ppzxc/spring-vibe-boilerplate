package io.github.ppzxc.boilerplate.domain.todo;

/// The text that describes a to-do.
///
/// @param value the text, not blank and at most [#MAX_LENGTH] characters long
public record Title(String value) {

    /// The longest allowed title.
    public static final int MAX_LENGTH = 100;

    /// Checks the title.
    ///
    /// @param value the text
    /// @throws IllegalArgumentException if the text is blank or too long
    public Title {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Title must not be longer than " + MAX_LENGTH + " characters");
        }
    }
}
