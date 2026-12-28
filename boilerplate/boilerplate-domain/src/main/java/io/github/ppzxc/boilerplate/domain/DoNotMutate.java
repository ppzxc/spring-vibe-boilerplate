package io.github.ppzxc.boilerplate.domain;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Takes one method out of the mutation test, because no test can detect one of its mutants.
///
/// PIT finds this annotation by its simple name. Restructure the code first and use this only when that fails.
@Documented
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface DoNotMutate {

    /// Explains why the mutant behaves like the original code.
    ///
    /// @return the reason, not blank
    String reason();
}
