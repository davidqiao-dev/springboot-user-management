package com.qiao.usermanagement.integration;

import com.qiao.usermanagement.config.AdminProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class AuthControllerIT
        extends AbstractIntegrationTest {

    @Autowired
    private AdminProperties adminProperties;

    @Test
    void shouldLoginSuccessfully()
            throws Exception {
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
                                                        adminProperties.username()
                                                        , adminProperties.password()
                                                )
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.accessToken")
                                .isNotEmpty()
                )
                .andExpect(
                        jsonPath("$.data.tokenType")
                                .value("Bearer")
                )
        ;

    }

    @Test
    void shouldRejectWrongPassword()
            throws Exception {

        mockMvc.perform(
                        post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                "username": "%s",
                                                "password": "wrong-password"
                                                }
                                                """
                                                .formatted(adminProperties.username())
                                )
                )
                .andExpect(
                        status().isUnauthorized()
                )
                .andExpect(
                        jsonPath("$.status")
                                .value(401)
                )
        ;
    }

    @Test
    void shouldRejectUnknownUser()
            throws Exception {

        mockMvc.perform(
                        post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                "username": "unknown",
                                                "password": "password"
                                                }
                                                """)
                )
                .andExpect(
                        status().isUnauthorized()
                )
        ;
    }

    @Test
    void shouldRejectBlankUserName()
            throws Exception {

        mockMvc.perform(
                        post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        
                                        {
                                        "username": "",
                                        "password": "password"
                                        }
                                        """)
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
    void shouldRejectBlankPassword()
            throws Exception {
        mockMvc.perform(
                        post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                        "username": "admin",
                                        "password": ""
                                        }
                                        """)
                )
                .andExpect(
                        status().isBadRequest()
                );
    }

    @Test
    void shouldReturnJwtThatCanBeUsed()
            throws Exception {
        mockMvc.perform(
                        get("/users")
                                .header("Authorization", "Bearer " + adminToken())
                )
                .andExpect(
                        status().isOk()
                )
        ;
    }


}
