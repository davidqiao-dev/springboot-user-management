package com.qiao.usermanagement.integration;

import com.jayway.jsonpath.JsonPath;
import com.qiao.usermanagement.config.RedisRetry;
import com.qiao.usermanagement.dto.UserResponse;
import com.qiao.usermanagement.dto.UserUpdateReq;
import com.qiao.usermanagement.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;
import java.util.Set;

import static java.lang.Thread.sleep;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserCacheIT
        extends AbstractIntegrationTest {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @BeforeEach
    void clearCache() {

        Set<String> keys = redisTemplate.keys("*");

        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Test
    void shouldCacheUserLookup()
            throws Exception {

        String userCreated = createUser();
        Number userId =
                JsonPath
                        .read(userCreated, "$.data.id");

        String cacheKey = "users::" + userId;

        assertThat(
                redisTemplate.hasKey(cacheKey)
        )
                .isFalse()
        ;

        mockMvc.perform(
                        get("/users/{id}", userId)
                                .with(user("admin"))

                )
                .andExpect(
                        status().isOk()
                )
        ;

        assertThat(
                redisTemplate.hasKey(cacheKey)
        )
                .isTrue()
        ;
    }


    @Test
    void shouldUpdateCachedUser()
            throws Exception {

        String userCreated = createUser();
        Number idNum = JsonPath.read(
                userCreated, "$.data.id"
        );

        long id = idNum.longValue();
        String cacheKey = "users::" + id;

        mockMvc.perform(
                        get("/users/{id}", id)
                                .with(user("admin").roles("ADMIN"))
                )
                .andExpect(
                        status().isOk()
                )
        ;

        assertThat(
                redisTemplate.hasKey(cacheKey)
        ).isTrue()
        ;

        String newEmail = "new" + System.nanoTime() + "@test.com";
        mockMvc.perform(
                        put("/users/{id}", id)
                                .with(user("admin").roles("ADMIN"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                "name": "Updated Name",
                                                "email": "%s",
                                                "mobile": "12966668888",
                                                "age": 22
                                                }
                                                """
                                                .formatted(newEmail)
                                )
                )
                .andExpect(
                        status().isOk()
                );

        assertThat(
                redisTemplate.hasKey(cacheKey)
        ).isTrue()
        ;

        String cachedJson = redisTemplate
                .opsForValue()
                .get(cacheKey);

        UserResponse cachedUser = cachedJson == null ? null :
                objectMapper.readValue(cachedJson, UserResponse.class);

        assertThat(cachedUser.name()).isEqualTo("Updated Name");
        assertThat(cachedUser.email()).isEqualTo(newEmail);


    }

    @Test
    void shouldEvictCacheAfterDelete()
            throws Exception {

        String userCreated = createUser();
        Number idNum = JsonPath.read(
                userCreated
                , "$.data.id"
        );
        long id = idNum.longValue();

        String cacheKey = "users::" + id;

        mockMvc.perform(
                        get("/users/{id}", id)
                                .with(user("admin").roles("ADMIN"))
                )
                .andExpect(
                        status().isOk()
                )
        ;

        assertThat(
                redisTemplate.hasKey(cacheKey)
        ).isTrue()
        ;


        mockMvc.perform(
                        delete("/users/{id}", id)
                                .with(user("admin").roles("ADMIN"))

                )
                .andExpect(
                        status().isNoContent()
                )
        ;

        assertThat(
                redisTemplate.hasKey(cacheKey)
        ).isFalse()
        ;
    }

    @Test
    void shouldNotCacheMissingUser()
            throws Exception {

        long id = 9999999L;
        String cacheKey = "users::" + id;

        mockMvc.perform(
                        get("/users/{id}", id)
                                .with(user("admin").roles("ADMIN"))
                )
                .andExpect(
                        status().isNotFound()
                )
        ;

        assertThat(
                redisTemplate.hasKey(cacheKey)
        ).isFalse()
        ;
    }

    @Test
    void shouldUpdateCachedUserByService()
            throws Exception {
        String createdUser = createUser();
        Number idNum = JsonPath
                .read(
                        createdUser,
                        "$.data.id"
                );
        long id = idNum.longValue();

        String cacheKey = "users::" + id;

        UserResponse userResponse = userService.getUser(id);

        String cachedUserJson = RedisRetry.execute(() -> {
                    return redisTemplate.opsForValue().get(cacheKey);
                }, Objects::nonNull
        );
        UserResponse cachedUser = objectMapper.readValue(cachedUserJson, UserResponse.class);
        assertThat(cachedUser).isEqualTo(userResponse);

        UserUpdateReq updateReq = new UserUpdateReq(
                "Updated",
                "updated" + System.nanoTime() + "@test.com",
                "12988889999",
                19
        );
        UserResponse updatedUser = userService.updateUser(id, updateReq);

        String updatedCacheJson = RedisRetry.execute(
                () -> redisTemplate.opsForValue().get(cacheKey),
                Objects::nonNull
        );
        UserResponse updatedCache = objectMapper
                .readValue(updatedCacheJson, UserResponse.class);

        assertThat(updatedCache).isEqualTo(updatedUser);

    }
}
