package io.github.ppzxc.boilerplate.domain.todo;

/// Something that has to be done.
///
/// @param id the identity
/// @param title the description
/// @param completed whether the work is done
public record Todo(TodoId id, Title title, boolean completed) {

    /// Creates a to-do that is not done yet.
    ///
    /// @param id the identity
    /// @param title the description
    /// @return the open to-do
    public static Todo open(final TodoId id, final Title title) {
        return new Todo(id, title, /* completed= */ false);
    }

    /// Marks the to-do as done. Completing it again changes nothing.
    ///
    /// @return the completed to-do
    public Todo complete() {
        return new Todo(id, title, /* completed= */ true);
    }
}
