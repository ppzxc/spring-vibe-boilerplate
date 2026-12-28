package io.github.ppzxc.boilerplate.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/// Starts the application. The modules register their beans through auto-configuration.
@SpringBootApplication(proxyBeanMethods = false)
public final class BoilerplateApplication {

    private BoilerplateApplication() {}

    /// Runs the application.
    ///
    /// @param args the command line arguments
    public static void main(final String[] args) {
        SpringApplication.run(BoilerplateApplication.class, args);
    }
}
