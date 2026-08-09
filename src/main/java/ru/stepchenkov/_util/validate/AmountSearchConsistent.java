package ru.stepchenkov._util.validate;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import ru.stepchenkov._util.validate.validator.AmountSearchTypeValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AmountSearchTypeValidator.class)
public @interface AmountSearchConsistent {
    String message() default "amount and amount type must be filled in";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
