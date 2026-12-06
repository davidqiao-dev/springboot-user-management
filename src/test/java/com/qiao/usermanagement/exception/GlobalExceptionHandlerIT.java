package com.qiao.usermanagement.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GlobalExceptionHandlerIT
        extends AbstractIntegrationTest {

    @Test
    void shouldReturn404WhenUserNotFound()
            throws Exception {

        mockMvc.perform(
                        get("/users/9999999")
                                .header(
                                        "Authorization"
                                        , "Bearer " + adminToken()
                                )
                )
                .andExpect(
                        status().isNotFound()
                )
                .andExpect(jsonPath("$.title")
                        .value("User Not Found")
                )
                .andExpect(jsonPath("$.status")
                        .value(404)
                )

        ;
    }

    @Test
    void shouldReturn409WhenEmailAlreadyExists()
            throws Exception {

        String payload = """
                {
                "name": "David",
                "email": "david%d@test.com",
                "mobile": "123456789",
                "age": 19
                }
                """
                .formatted(System.nanoTime());

        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload)
                                .header("Authorization", "Bearer " + adminToken())
                )
                .andExpect(
                        status().isCreated()
                )
        ;

        mockMvc.perform(
                        post("/users")
                                .header("Authorization", "Bearer " + adminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload)
                )
                .andExpect(
                        status().isConflict()
                )
        ;
    }

    @Test
    void shouldReturn400ForInvalidAgeRange()
            throws Exception {

        mockMvc.perform(
                        get("/users/search")
                                .header("Authorization", "Bearer " + adminToken())
                                .param("minAge", "30")
                                .param("maxAge", "20")

                )
                .andExpect(
                        status().isBadRequest()
                )
        ;
    }


    @Test
    void shouldReturn400ForPageValidation()
            throws Exception {

        mockMvc.perform(
                        get("/users")
                                .header("Authorization", "Bearer " + adminToken())
                                .param("page", "-1")
                )
                .andExpect(
                        status().isBadRequest()
                )
        ;

    }

    @Test
    void shouldReturn401WithoutToken()
            throws Exception {

        mockMvc.perform(
                        get("/users")

                )
                .andExpect(
                        status().isUnauthorized()
                )
                .andExpect(
                        jsonPath("$.title")
                                .value("Unauthorized")
                )
        ;
    }

    @Test
    void shouldReturn403ForUserDelete()
            throws Exception {

        mockMvc.perform(
                        delete("/users/1")
                                .header("Authorization", "Bearer " + userToken())
                )
                .andExpect(
                        status().isForbidden()
                )
                .andExpect(
                        jsonPath("$.title")
                                .value("Access Denied")
                )
        ;
    }

    @Test
    void shouldReturn500ForUnexpectedError()
            throws Exception {

        mockMvc.perform(
                        get("/test/error")
                                .header("Authorization", "Bearer " + adminToken())
                )
                .andExpect(
                        status().isInternalServerError()
                )
                .andExpect(
                        jsonPath("$.status").value(500)
                )
                .andExpect(
                        jsonPath("$.title").value("Internal Server Error")
                )
        ;
    }
}
