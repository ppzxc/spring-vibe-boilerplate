package io.github.ppzxc.boilerplate.boot;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class BoilerplateApplicationTests {

    private final ApplicationContext context;

    @Autowired
    BoilerplateApplicationTests(final ApplicationContext context) {
        this.context = context;
    }

    // A wrong path or name in an .imports file is silently ignored, so check registration.
    @Test
    void moduleAutoConfigurationsAreRegistered() {
        assertThat(new String[] {
                    "io.github.ppzxc.boilerplate.application.autoconfigure.ApplicationAutoConfiguration",
                    "io.github.ppzxc.boilerplate.adapter.input.http.HttpAdapterAutoConfiguration",
                    "io.github.ppzxc.boilerplate.adapter.output.data.DataAdapterAutoConfiguration",
                })
                .allSatisfy(
                        name -> assertThat(context.containsBean(name)).as(name).isTrue());
    }
}
