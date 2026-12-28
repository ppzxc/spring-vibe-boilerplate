package io.github.ppzxc.boilerplate.domain.todo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

class TodoPropertyTest {

    @Property
    void newTodoIsOpen(@ForAll("ids") final TodoId id, @ForAll("titles") final Title title) {
        assertThat(Todo.open(id, title)).isEqualTo(new Todo(id, title, /* completed= */ false));
    }

    @Property
    void completionKeepsIdentityAndTitle(@ForAll("ids") final TodoId id, @ForAll("titles") final Title title) {
        assertThat(Todo.open(id, title).complete()).isEqualTo(new Todo(id, title, /* completed= */ true));
    }

    @Property
    void completingAgainChangesNothing(@ForAll("ids") final TodoId id, @ForAll("titles") final Title title) {
        final Todo completed = Todo.open(id, title).complete();

        assertThat(completed.complete()).isEqualTo(completed);
    }

    @Provide
    Arbitrary<TodoId> ids() {
        return Combinators.combine(Arbitraries.longs(), Arbitraries.longs())
                .as((high, low) -> new TodoId(new UUID(high, low)));
    }

    @Provide
    Arbitrary<Title> titles() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(Title.MAX_LENGTH)
                .map(Title::new);
    }
}
