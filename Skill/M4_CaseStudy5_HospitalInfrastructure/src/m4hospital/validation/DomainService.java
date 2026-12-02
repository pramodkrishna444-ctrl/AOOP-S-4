package m4hospital.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a pure domain service whose dependencies must point inward (no infrastructure fields)
 * and remain bounded by {@link #maxDependencies()}. Used for automated architectural validation.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DomainService {
    int maxDependencies() default 3;
}
