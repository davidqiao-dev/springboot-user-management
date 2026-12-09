package com.qiao.usermanagement.controller;

import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.integration.AbstractIntegrationTest;
import com.qiao.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserSearchIT
        extends AbstractIntegrationTest {

    @Autowired
    private UserRepository repository;

    private UserEntity userBuilder(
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
                userBuilder(
                        "David",
                        "david@test.com",
                        "david123",
                        18
                )
        );

        repository.save(
                userBuilder(
                        "Tom",
                        "tom@test.com",
                        "tom123",
                        19
                )
        );

        repository.save(
                userBuilder(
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
                        jsonPath("$.data.content[0].email")
                                .value("tom@test.com")
                )

        ;
    }


    @Test
    void shouldSearchByMinAge()
            throws Exception {
        mockMvc.perform(
                        get("/users/search")
                                .with(user("admin"))
                                .param("minAge", "19")
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.content.length()")
                                .value(2)
                )
        ;

    }

    @Test
    void shouldSearchByMaxAge()
            throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .with(user("admin"))
                                .param("maxAge", "19")
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.content.length()")
                                .value(2)
                )
        ;

    }

    @Test
    void shouldSearchByAgeRange() throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .param("minAge", "19")
                                .param("maxAge", "19")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.content.length()")
                                .value(1)
                );
    }

    @Test
    void shouldSearchByCombinedCriteria()
            throws Exception {
        mockMvc.perform(
                        get("/users/search")
                                .with(user("admin"))
                                .param("name", "tom")
                                .param("minAge", "18")

                )
                .andExpect(
                        status().isOk()
                )
                .andExpect(
                        jsonPath("$.data.content.length()")
                                .value(1)
                )
                .andExpect(
                        jsonPath("$.data.content[0].name")
                                .value("Tom")
                )
        ;

    }

    @Test
    void shouldReturnPagedResult() throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .param("page", "0")
                                .param("size", "2")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.size")
                                .value(2)
                )
                .andExpect(
                        jsonPath("$.data.content.length()")
                                .value(2)
                )
        ;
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
