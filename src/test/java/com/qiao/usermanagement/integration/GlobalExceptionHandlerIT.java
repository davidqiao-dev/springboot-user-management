package com.qiao.usermanagement.integration;

import com.jayway.jsonpath.JsonPath;
import com.qiao.usermanagement.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GlobalExceptionHandlerIT
        extends AbstractIntegrationTest {

    @MockitoBean
    private UserService userService;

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
                .andExpect(
                        jsonPath("$.status")
                                .value(400)
                )
                .andExpect(
                        jsonPath("$.title")
                                .value("Bad Request")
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
                .andExpect(
                        jsonPath("$.status")
                                .value(400)
                )
        ;

    }

    @Test
    void shouldReturn400ForValidationFailure()
            throws Exception {
        mockMvc.perform(
                        post(("/users"))
                                .with(user("admin"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                "name": "",
                                                "email": "bad-email",
                                                "mobile": "12966668888",
                                                "age": 10
                                                }
                                                
                                                """
                                )
                )
                .andExpect(
                        status().isBadRequest()
                )
        ;
    }

    @Test
    void shouldReturn400ForMalformedRequest()
            throws Exception {

        mockMvc.perform(
                        post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        
                                        {
                                        "username": "admin"
                                        """
                                )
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
                        jsonPath("$.status")
                                .value(401)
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
                        jsonPath("$.status")
                                .value(403)
                )
                .andExpect(
                        jsonPath("$.title")
                                .value("Access Denied")
                )
        ;
    }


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
                .andExpect(jsonPath("$.status")
                        .value(404)
                )
                .andExpect(jsonPath("$.title")
                        .value("User Not Found")
                )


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
        String payload = """
                {
                "name": "Another",
                "email": "%s",
                "mobile": "123456789",
                "age": 19
                }
                """
                .formatted(email);


        mockMvc.perform(
                        post("/users")
                                .header("Authorization", "Bearer " + adminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload)
                )
                .andExpect(
                        status().isConflict()
                )
                .andExpect(
                        jsonPath("$.status")
                                .value(409)
                )
                .andExpect(
                        jsonPath("$.title")
                                .value("Duplicate Email")
                )
        ;
    }


    @Test
    void shouldReturn500ForUnexpectedError()
            throws Exception {
        when(
                userService.getUser(anyLong())
        ).thenThrow(
                new RuntimeException(
                        "boom"
                )
        );

        mockMvc.perform(
                        get("/users/1")
                                .header("Authorization", "Bearer " + adminToken())
                )
                .andDo(result ->
                        System.out.println(
                                result
                                        .getResponse()
                                        .getContentAsString()
                        )
                )
                .andExpect(
                        status()
                                .isInternalServerError()
                )
                .andExpect(
                        jsonPath("$.status")
                                .value(500)
                )
                .andExpect(
                        jsonPath("$.title")
                                .value("Internal Server Error")
                )
        ;
    }
}
