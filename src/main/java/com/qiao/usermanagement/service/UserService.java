package com.qiao.usermanagement.service;

import com.qiao.usermanagement.dto.UserCreateReq;
import com.qiao.usermanagement.dto.UserResponse;
import com.qiao.usermanagement.dto.UserSearchRequest;
import com.qiao.usermanagement.dto.UserUpdateReq;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse getUser(Long id);

    UserResponse createUser(UserCreateReq user);

    UserResponse updateUser(Long id, UserUpdateReq user);

    void deleteUser(Long id);

    Page<UserResponse> getUsers(
            int page
            , int size
            , String sortBy
            , String direction
    );

    UserResponse getUserByEmail(String email);

    Page<UserResponse> searchUsers(
            UserSearchRequest request
            , Pageable pageable
    );
}
