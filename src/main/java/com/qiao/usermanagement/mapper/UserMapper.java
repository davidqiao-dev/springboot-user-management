package com.qiao.usermanagement.mapper;

import com.qiao.usermanagement.dto.UserUpdateReq;
import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.dto.UserCreateReq;
import com.qiao.usermanagement.dto.UserResponse;

public class UserMapper {

    public static UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getMobile(),
                entity.getAge(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static UserEntity toEntity(UserCreateReq request) {
        UserEntity entity = new UserEntity();

        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setMobile(request.mobile());
        entity.setAge(request.age());

        return entity;
    }

    public static void updateEntity(UserUpdateReq request, UserEntity entity) {
        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setMobile(request.mobile());
        entity.setAge(request.age());
    }
}
