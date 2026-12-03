package com.qiao.usermanagement.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class UsrCrtReqValidTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldPassValidation() {
        UserCreateReq userCreateReq = new UserCreateReq(
                "David",
                "david@test.com",
                "13966668888",
                44
        );

        Set<ConstraintViolation<UserCreateReq>> violations =
                validator.validate(userCreateReq);

        assertThat(violations).isEmpty();
    }

    @Test
    void shouldRejectBlankUserName() {
        UserCreateReq userCreateReq = new UserCreateReq(
                "",
                "david@test.com",
                "13966668888",
                44
        );

        Set<ConstraintViolation<UserCreateReq>> violations =
                validator.validate(userCreateReq);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void shouldRejectInvalidEmail() {
        UserCreateReq userUPdateReq = new UserCreateReq(
                "David",
                "invalid-email",
                "13866668888",
                28
        );

        Set<ConstraintViolation<UserCreateReq>> violations =
                validator.validate(userUPdateReq);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void shouldRejectAgeBelow18() {

        UserCreateReq userCreateReq = new UserCreateReq(
                "David",
                "david@test.com",
                "13966668888",
                10
        );

        Set<ConstraintViolation<UserCreateReq>> violations =
                validator.validate(userCreateReq);
        assertThat(violations).isNotEmpty();
    }
}
