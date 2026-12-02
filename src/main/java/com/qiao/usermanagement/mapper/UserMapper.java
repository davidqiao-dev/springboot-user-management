package com.qiao.usermanagement.mapper;

import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.model.UserRequest;
import com.qiao.usermanagement.model.UserResponse;

public class UserMapper {

    public static UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getAge(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static UserEntity toEntity(UserRequest request) {
        UserEntity entity = new UserEntity();

        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setAge(request.age());

        return entity;
    }
}
