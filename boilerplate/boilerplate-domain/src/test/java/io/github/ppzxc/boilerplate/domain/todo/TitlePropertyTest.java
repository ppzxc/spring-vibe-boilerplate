package io.github.ppzxc.boilerplate.domain.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import net.jqwik.api.Example;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.StringLength;
import net.jqwik.api.constraints.Whitespace;

class TitlePropertyTest {

    @Property
    void textWithinTheLimitIsKept(@ForAll @NotBlank @StringLength(max = Title.MAX_LENGTH) final String text) {
        assertThat(new Title(text).value()).isEqualTo(text);
    }

    @Property
    void blankTextIsRejected(@ForAll @Whitespace @StringLength(max = Title.MAX_LENGTH) final String text) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Title(text)).withMessage("Title must not be blank");
    }

    @Property
    void longerTextIsRejected(@ForAll @NotBlank @StringLength(min = Title.MAX_LENGTH + 1) final String text) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Title(text))
                .withMessage("Title must not be longer than 100 characters");
    }

    @Example
    void theLimitItselfIsAllowed() {
        final String text = "x".repeat(Title.MAX_LENGTH);

        assertThat(new Title(text).value()).isEqualTo(text);
    }
}
