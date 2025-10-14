package com.example.productdisplay.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueProductNameValidator.class)
@Documented
public @interface UniqueProductName {
    String message() default "产品名称已存在";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}