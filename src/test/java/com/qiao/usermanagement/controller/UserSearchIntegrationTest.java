package com.qiao.usermanagement.controller;

import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserSearchIntegrationTest {

    @Autowired
    private UserRepository repository;

    @Autowired
    private MockMvc mockMvc;

    private UserEntity createUser(
            String name,
            String email,
            String mobile,
            Integer age
    ) {
        UserEntity user = new UserEntity();
        user.setName(name);
        user.setEmail(email);
        user.setMobile(mobile);
        user.setAge(age);

        return user;
    }

    @BeforeEach
    void setUp() {

        repository.deleteAll();
        repository.save(
                createUser(
                        "David",
                        "david@test.com",
                        "david123",
                        18
                )
        );

        repository.save(
                createUser(
                        "Tom",
                        "tom@test.com",
                        "tom123",
                        19
                )
        );

        repository.save(
                createUser(
                        "David Smith",
                        "david.smith@test.com",
                        "david123",
                        20
                )
        );
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void shouldSearchByName() throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .param("name", "david")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.content.length()")
                                .value(2)
                )
        ;
    }

    @Test
    void shouldSearchByEmail() throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .param("email", "tom@test.com")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.content[0].name")
                                .value("Tom")
                )

        ;
    }


    @Test
    void shouldSearchByAgeRange() throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .param("minAge", "18")
                                .param("maxAge", "20")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.content.length()")
                                .value(3)
                );
    }

    @Test
    void shouldReturnPagenatedResult() throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .param("page", "0")
                                .param("size", "1")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.size")
                                .value(1)
                );
    }

    @Test
    void shouldSortByAgeDesc() throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .param("sortBy", "age")
                                .param("direction", "desc")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.content[0].age")
                                .value(20)
                );
    }
}
