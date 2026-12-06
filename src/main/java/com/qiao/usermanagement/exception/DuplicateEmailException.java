package com.qiao.usermanagement.exception;

public class DuplicateEmailException
        extends AppException {

    public DuplicateEmailException(
            String email
    ) {
        super("Email already exists: " + email);
    }
}
