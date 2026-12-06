package com.qiao.usermanagement.security;

import com.jayway.jsonpath.JsonPath;
import com.qiao.usermanagement.dto.auth.LoginRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.util.AssertionErrors.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(
                        get("/users")
                )
                .andExpect(status().isUnauthorized())
        ;

    }


    @Test
    void shouldAccessUsersWithToken() throws Exception {

        String token = loginAndGetToken(
                "admin",
                "admin123"
        );

        mockMvc.perform(
                        get("/users")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())
        ;
    }

    @Test
    void shouldRejectWithInvalidToken() throws Exception {
        mockMvc.perform(
                        get("/users")
                                .header("Authorization", "Bearer invalid")
                )
                .andExpect(status().isUnauthorized())
        ;

    }

    private String loginAndGetToken(
            String username
            , String password
    ) throws Exception {
        String response =
                mockMvc.perform(

                                post("/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                """
                                                                {
                                                                "username": "%s",
                                                                "password": "%s"
                                                                }
                                                        
                                                        """
                                                        .formatted(
                                                                username,
                                                                password
                                                        )
                                        )

                        )
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();


        return JsonPath.read(
                response,
                "$.data.accessToken"
        );
    }


    @Test
    void shouldAllowUserRead() throws Exception {


        String token = loginAndGetToken(
                "user",
                "password"
        );

        mockMvc.perform(
                        get("/users")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())

        ;

    }

    @Test
    void shouldRejectUserDelete() throws Exception {
        String token = loginAndGetToken(
                "user",
                "password"
        );

        mockMvc.perform(
                        delete("/users/1")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isForbidden())
        ;
    }

    @Test
    void shouldAllowAdminDelete() throws Exception {

        String token = loginAndGetToken(
                "admin",
                "admin123"
        );

        mockMvc.perform(
                        delete("/users/1")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(
                        result -> {
                            int status =
                                    result
                                            .getResponse()
                                            .getStatus();

                            assertTrue("不强依赖用户ID存在",
                                    status == 200
                                            || status == 204
                                            || status == 404
                            );

                        }
                )
        ;

    }
}
