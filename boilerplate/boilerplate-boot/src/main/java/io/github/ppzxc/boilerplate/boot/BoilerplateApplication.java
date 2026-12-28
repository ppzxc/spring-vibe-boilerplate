package io.github.ppzxc.boilerplate.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(proxyBeanMethods = false)
final class BoilerplateApplication {

    private BoilerplateApplication() {}

    static void main(final String... args) {
        SpringApplication.run(BoilerplateApplication.class, args);
    }
}
