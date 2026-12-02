package com.qiao.usermanagement.service;

import com.qiao.usermanagement.config.RedisRetry;
import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.exception.UserNotFoundException;
import com.qiao.usermanagement.model.UserRequest;
import com.qiao.usermanagement.model.UserResponse;
import com.qiao.usermanagement.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Slf4j
public class UserServiceRedisCacheTest {

    @Autowired
    private UserService service;

    @Autowired
    private CacheManager cacheManager;

    @MockitoSpyBean
    private UserRepository repository;

    private Long userId;

    @BeforeEach
    void setup() {

        UserEntity saved = repository.save(
                new UserEntity(
                        "Alice",
                        "alice" + System.nanoTime() + "@test.com",
                        18
                )
        );

        userId = saved.getId();
    }

    @AfterEach
    void cleanDB() {
        if (repository.existsById(userId)) {
            service.deleteUser(userId);

        }
    }

    @Test
    void shouldPutUserIntoCache() {

        UserResponse user = service.getUser(userId);

        assertThat(user).isNotNull();
        Cache.ValueWrapper wrapper = RedisRetry.execute(() -> cacheManager
                .getCache("users")
                .get(userId), Objects::nonNull);


        assertThat(wrapper).isNotNull();
        assertThat(wrapper.get()).isEqualTo(user);
    }


    @Test
    void shouldUpdateCacheAfterUpdate() {

        service.getUser(userId);
        UserRequest updatedUser = new UserRequest(
                "Updated Name",
                "updated@test.com",
                29
        );

        UserResponse result = service.updateUser(userId, updatedUser);

        UserResponse cachedUser = RedisRetry.execute(
                () -> (UserResponse) cacheManager
                        .getCache("users")
                        .get(userId)
                        .get()
                ,
                u -> u != null && u.name().equals(updatedUser.name())
        );


        assertThat(cachedUser)
                .isNotNull()
        ;
        assertThat(cachedUser.name())
                .isEqualTo(updatedUser.name())
        ;

        assertThat(cachedUser.email())
                .isEqualTo(updatedUser.email())
        ;
    }


    @Test
    void shouldRemoveCacheAfterDelete() {
        Cache cache = cacheManager.getCache("users");

        UserResponse user = service.getUser(userId);
        RedisRetry.execute(
                () -> cache.get(userId)
                ,
                Objects::nonNull
        );
        assertThat(cache.get(userId)).isNotNull();

        service.deleteUser(userId);

        RedisRetry.execute(
                () -> cacheManager.getCache("users").get(userId)
                ,
                Objects::isNull
        );

        assertThat(cache.get(userId))
                .isNull();

    }

    @Test
    void shouldHitDatabaseOnlyOnce() {
        service.getUser(userId);
        service.getUser(userId);

        verify(
                repository,
                times(1)
        ).findById(userId);
    }

    @Test
    void shouldCacheNullUser() {

        assertThatThrownBy(
                () -> service.getUser(999999L)
        )
                .isInstanceOf(UserNotFoundException.class)
        ;

        assertThrows(UserNotFoundException.class, () -> service.getUser(999999L));

        assertThatThrownBy(
                () -> service.getUser(999999L)
        )
                .isInstanceOf(UserNotFoundException.class)
        ;

        verify(
                repository,
                times(1)
        ).findById(999999L);

    }
}