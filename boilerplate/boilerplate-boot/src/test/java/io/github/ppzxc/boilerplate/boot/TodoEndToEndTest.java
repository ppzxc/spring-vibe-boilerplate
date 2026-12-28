package io.github.ppzxc.boilerplate.boot;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@AutoConfigureMockMvc
class TodoEndToEndTest {

    private final MockMvcTester mvc;

    @Autowired
    TodoEndToEndTest(final MockMvcTester mvc) {
        this.mvc = mvc;
    }

    @Test
    void registeredTodoCanBeCompleted() {
        final String location = Objects.requireNonNull(mvc.post()
                .uri("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "Write tests"}
                        """)
                .exchange()
                .getResponse()
                .getHeader("Location"));

        assertThat(mvc.post().uri(location + "/complete")).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(mvc.get().uri(location))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .extractingPath("$.completed")
                .isEqualTo(true);
    }
}
