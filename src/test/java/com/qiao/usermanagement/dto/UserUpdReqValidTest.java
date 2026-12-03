package com.qiao.usermanagement.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class UserUpdReqValidTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldPassValidation() {
        UserUpdateReq userUpdateReq = new UserUpdateReq(
                "David",
                "david@test.com",
                "13966668888",
                44
        );

        Set<ConstraintViolation<UserUpdateReq>> violations =
                validator.validate(userUpdateReq);

        assertThat(violations).isEmpty();
    }

    @Test
    void shouldRejectBlankUserName() {
        UserUpdateReq userUpdateReq = new UserUpdateReq(
                "",
                "david@test.com",
                "13966668888",
                44
        );

        Set<ConstraintViolation<UserUpdateReq>> violations =
                validator.validate(userUpdateReq);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void shouldRejectInvalidEmail() {
        UserUpdateReq userUPdateReq = new UserUpdateReq(
                "David",
                "invalid-email",
                "13866668888",
                28
        );

        Set<ConstraintViolation<UserUpdateReq>> violations =
                validator.validate(userUPdateReq);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void shouldRejectAgeBelow18() {

        UserUpdateReq userUpdateReq = new UserUpdateReq(
                "David",
                "david@test.com",
                "13966668888",
                10
        );

        Set<ConstraintViolation<UserUpdateReq>> violations =
                validator.validate(userUpdateReq);
        assertThat(violations).isNotEmpty();
    }
}
