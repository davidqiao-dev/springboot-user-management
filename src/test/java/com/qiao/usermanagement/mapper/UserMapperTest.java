package com.qiao.usermanagement.mapper;

import com.qiao.usermanagement.dto.UserCreateReq;
import com.qiao.usermanagement.dto.UserResponse;
import com.qiao.usermanagement.dto.UserUpdateReq;
import com.qiao.usermanagement.entity.UserEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class UserMapperTest {

    @Test
    void shouldMapCreateRequestToEntity() {

        UserCreateReq userCreateReq = new UserCreateReq(
                "David",
                "david@test.com",
                "13866668888",
                29
        );

        UserEntity userEntity = UserMapper.toEntity(userCreateReq);

        assertThat(userEntity.getName()).isEqualTo("David");
        assertThat(userEntity.getEmail()).isEqualTo(userCreateReq.email());
        assertThat(userEntity.getMobile()).isEqualTo(userCreateReq.mobile());
        assertThat(userEntity.getAge()).isEqualTo(userCreateReq.age());
    }

    @Test
    void shouldUpdateEntity() {

        UserEntity userEntity = new UserEntity();
        userEntity.setName("David");
        userEntity.setEmail("david@test.com");
        userEntity.setMobile("13866668888");
        userEntity.setAge(29);

        UserUpdateReq userUpdateReq = new UserUpdateReq(
                "New Name",
                "new@test.com",
                "13866668899",
                30
        );
        UserMapper.updateEntity(userUpdateReq, userEntity);

        assertThat(userEntity.getName()).isEqualTo("New Name");
        assertThat(userEntity.getEmail()).isEqualTo(userUpdateReq.email());
        assertThat(userEntity.getMobile()).isEqualTo(userUpdateReq.mobile());
        assertThat(userEntity.getAge()).isEqualTo(userUpdateReq.age());

    }

    @Test
    void shouldMapEntityToResponse() {

        UserEntity userEntity = new UserEntity();
        userEntity.setName("David");
        userEntity.setEmail("david@test.com");
        userEntity.setMobile("13866668888");
        userEntity.setAge(29);

        UserResponse userResponse = UserMapper.toResponse(userEntity);

        assertThat(userResponse.name()).isEqualTo("David");
        assertThat(userResponse.email()).isEqualTo(userEntity.getEmail());
        assertThat(userResponse.mobile()).isEqualTo(userEntity.getMobile());
        assertThat(userResponse.age()).isEqualTo(userEntity.getAge());

    }
}
