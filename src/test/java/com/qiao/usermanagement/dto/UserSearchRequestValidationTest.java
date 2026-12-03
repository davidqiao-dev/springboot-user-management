package com.qiao.usermanagement.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class UserSearchRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldRejectNegativeMinAge() {

        UserSearchRequest request =
                new UserSearchRequest(
                        null
                        , -1
                        , 50
                        , null
                );

        Set<ConstraintViolation<UserSearchRequest>>
                violations = validator.validate(request);

        assertThat(violations).isNotEmpty();

    }
}
