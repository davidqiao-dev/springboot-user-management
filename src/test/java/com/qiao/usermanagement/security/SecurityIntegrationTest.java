package com.qiao.usermanagement.security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(
                        get("/users")
                )
                .andExpect(status().is4xxClientError())
        ;

    }

    @Test
    void shouldAccessUsersWithJwt() throws Exception {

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

        String response = mockMvc.perform(
                        get("/users")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0]").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = JsonPath.read(response, "$.data.content[0].id");
        long userId = id.longValue();


        mockMvc.perform(
                        delete("/users/" + userId)
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().is2xxSuccessful())
        ;

    }
}
