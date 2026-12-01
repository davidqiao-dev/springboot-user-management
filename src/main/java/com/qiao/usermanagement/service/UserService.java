package com.qiao.usermanagement.service;

import com.qiao.usermanagement.model.UserRequest;
import com.qiao.usermanagement.model.UserResponse;
import org.springframework.data.domain.Page;

public interface UserService {

    UserResponse getUser(Long id);

    UserResponse createUser(UserRequest user);

    UserResponse updateUser(Long id, UserRequest user);

    void deleteUser(Long id);

    Page<UserResponse> getUsers(
            int page
            , int size
            , String sortBy
            , String direction
    );

    UserResponse getUserByEmail(String email);
}
