package com.qiao.usermanagement.service;

import com.qiao.usermanagement.dto.UserCreateReq;
import com.qiao.usermanagement.dto.UserSearchRequest;
import com.qiao.usermanagement.dto.UserUpdateReq;
import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.exception.BadRequestException;
import com.qiao.usermanagement.exception.DuplicateEmailException;
import com.qiao.usermanagement.exception.UserNotFoundException;
import com.qiao.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    UserRepository repository;

    @Mock
    UserCacheService userCacheService;

    @InjectMocks
    UserServiceImpl service;

    private UserEntity user() {
        UserEntity user =
                new UserEntity();

        user.setId(1L);
        user.setName("David");
        user.setEmail("david@example.com");
        user.setAge(29);
        return user;
    }

    @BeforeEach
    void setup() {
        lenient().when(
                userCacheService.get(anyLong())
        ).thenReturn(
                Optional.empty()
        );
    }

    @Test
    void shouldGetUser() {


        when(
                repository.findById(1L)
        ).thenReturn(
                Optional.of(user())
        );

        assertThatCode(
                () -> service.getUser(1L)
        ).doesNotThrowAnyException();

        verify(
                repository
        )
                .findById(1L)
        ;

    }

    @Test
    void shouldThrowWhenUserNotFound() {


        when(
                repository.findById(1L)
        )
                .thenReturn(
                        Optional.empty()
                )
        ;

        assertThatThrownBy(
                () -> service.getUser(1L)
        ).isInstanceOf(
                UserNotFoundException.class
        );


    }

    @Test
    void shouldCreateUser() {
        UserCreateReq req =
                new UserCreateReq(
                        "David",
                        "davie@example.com",
                        "12966668888",
                        22
                );

        when(
                repository.existsByEmail(
                        req.email()
                )
        ).thenReturn(false);

        when(
                repository.save(any())
        ).thenReturn(user());

        assertThatCode(
                () -> service.createUser(req)
        ).doesNotThrowAnyException();

        verify(
                repository
        ).save(any(UserEntity.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        UserCreateReq req = new UserCreateReq(
                "David",
                "david@example.com",
                "12966668888",
                22
        );

        when(
                repository.existsByEmail(req.email())
        ).thenReturn(true);

        assertThatThrownBy(
                () -> service.createUser(req)
        ).isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void shouldUpdateUser() {

        UserUpdateReq req =
                new UserUpdateReq(
                        "Updated",
                        "updated@example.com",
                        "12966668888",
                        23
                );

        when(repository.findById(1L))
                .thenReturn(Optional.of(user()));

        when(
                repository.save(any())
        ).thenAnswer(
                invocation -> invocation.getArgument(0)
        );

        assertThatCode(
                () -> service.updateUser(
                        1L
                        , req
                )
        ).doesNotThrowAnyException();

        verify(
                repository
        ).save(any(UserEntity.class))
        ;
    }

    @Test
    void shouldThrowWhenUpdatingMissingUser() {

        when(
                repository.findById(1L)
        ).thenReturn(Optional.empty());

        UserUpdateReq req = new UserUpdateReq(
                "Updated",
                "updated@example.com",
                "12988889999",
                19
        );

        assertThatThrownBy(
                () -> service.updateUser(1L, req)
        ).isInstanceOf(
                UserNotFoundException.class
        );

    }


    @Test
    void shouldDeleteUser() {

        when(
                repository.existsById(1L)
        ).thenReturn(true);

        service.deleteUser(1L);

        verify(
                repository
        ).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingMissingUser() {

        when(
                repository.existsById(1L)
        ).thenReturn(false);


        assertThatThrownBy(
                () -> service.deleteUser(1L)
        ).isInstanceOf(UserNotFoundException.class);

    }

    @Test
    void shouldSearchUsers() {

        UserSearchRequest request =
                new UserSearchRequest(
                        "david"
                        , null
                        , null
                        , null
                );


        Page<UserEntity> page =
                new PageImpl<>(
                        List.of(
                                user()
                        )
                );


        when(
                repository.findAll(
                        Mockito.<Specification<UserEntity>>any(),
                        any(Pageable.class)
                )
        ).thenReturn(page);

        Page<?> result =
                service.searchUsers(
                        request,
                        PageRequest.of(0, 10)
                );

        assertThat(
                result
        ).hasSize(1);

    }

    @Test
    void shouldRejectInvalidAgeRange() {
        UserSearchRequest request =
                new UserSearchRequest(
                        null,
                        30,
                        20,
                        null
                );

        assertThatThrownBy(
                () -> service.searchUsers(
                        request,
                        PageRequest.of(0, 10)
                )
        )
                .isInstanceOf(BadRequestException.class)
        ;

    }
}
