package com.qiao.usermanagement.controller;

import com.jayway.jsonpath.JsonPath;
import com.qiao.usermanagement.integration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerIT
        extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateUser() throws Exception {
        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                "name": "Tom",
                                                "email": "%s",
                                                "mobile": "12966668888",
                                                "age": 29
                                                }
                                                """
                                                .formatted(email)
                                )
                                .header("Authorization"
                                        , "Bearer " + adminToken()
                                )

                )
                .andExpect(status().isCreated())
                .andExpect(
                        jsonPath("$.data.email")
                                .value(email)
                )
        ;
    }


    @Test
    void shouldGetUser() throws Exception {
        String user = createUser();
        Number userId = JsonPath.read(user, "$.data.id");
        Long id = userId.longValue();
        String email = JsonPath.read(
                user,
                "$.data.email"
        );

        mockMvc.perform(
                        get("/users/{id}", id)
                                .header("Authorization"
                                        , "Bearer " + adminToken())
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.email")
                                .value(email)
                )
        ;

    }


    @Test
    void shouldUpdateUser() throws Exception {
        String user = createUser();
        Number userId = JsonPath.read(user, "$.data.id");
        Long id = userId.longValue();
        String email = "updated" + System.nanoTime() + "@gmail.com";

        mockMvc.perform(
                        put("/users/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                "name": "Tom Updated",
                                                "email": "%s",
                                                "mobile": "12966668888",
                                                "age": 29
                                                }
                                                """
                                                .formatted(email)
                                )
                                .header("Authorization",
                                        "Bearer " + adminToken()
                                )


                )

                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.name")
                                .value("Tom Updated")
                )
                .andExpect(
                        jsonPath("$.data.email")
                                .value(email)
                )
        ;
    }

    @Test
    void shouldDeleteUser()
            throws Exception {
        String user = createUser();
        Number userId = JsonPath.read(user, "$.data.id");
        Long id = userId.longValue();
        mockMvc.perform(
                        delete("/users/{id}", id)
                                .with(user("admin").roles("ADMIN"))

                )
                .andExpect(status().isNoContent())
        ;

        mockMvc.perform(
                        get("/users/{id}", id)
                                .with(user("admin").roles("ADMIN"))
                )
                .andExpect(
                        status().isNotFound()
                )
        ;
    }

    @Test
    void shouldNotAllowUserCreate()
            throws Exception {

        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                "name": "Tom",
                                                "email": "%s",
                                                "mobile": "12966668888",
                                                "age": 29
                                                }
                                                """
                                                .formatted(email)
                                )
                                .with(user("user").roles("USER"))


                )
                .andExpect(
                        status()
                                .isForbidden()
                );
    }

    @Test
    void shouldGetUsers() throws Exception {
        mockMvc.perform(
                        get("/users")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.[0]").exists())
        ;
    }

    @Test
    void shouldReturn409WhenEmailAlreadyExists()
            throws Exception {
        String user = createUser();
        String email = JsonPath.read(
                user,
                "$.data.email"
        );

        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                        "name": "Another",
                                        "email": "%s",
                                        "mobile": "12966668888",
                                        "age": 29
                                        }
                                        """
                                        .formatted(email)
                                )
                                .with(user("admin").roles("ADMIN"))

                )
                .andExpect(
                        status()
                                .isConflict()
                )
        ;
    }
}
