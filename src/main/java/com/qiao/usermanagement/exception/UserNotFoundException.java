package com.qiao.usermanagement.exception;

public class UserNotFoundException
        extends AppException {

    public UserNotFoundException(Long id) {
        super("User not found " + id);
    }

    public UserNotFoundException(String email) {
        super("User not found " + email);
    }
}
