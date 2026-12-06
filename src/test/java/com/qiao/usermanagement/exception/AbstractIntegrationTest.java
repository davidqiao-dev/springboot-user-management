package com.qiao.usermanagement.exception;

import com.jayway.jsonpath.JsonPath;
import com.qiao.usermanagement.config.AdminProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {
    @Autowired
    private AdminProperties adminProperties;


    protected static final String USER_USERNAME = "user";

    protected static final String USER_PASSWORD = "password";

    @Autowired
    protected MockMvc mockMvc;

    protected String adminToken()
            throws Exception {
        return login(
                adminProperties.username(),
                adminProperties.password()
        );
    }

    protected String userToken()
            throws Exception {
        return login(
                USER_USERNAME,
                USER_PASSWORD
        );
    }

    protected String login(
            String username,
            String password
    ) throws Exception {
        String response =
                mockMvc.perform(
                                post("/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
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

        return JsonPath
                .read(
                        response
                        , "$.data.accessToken"
                )
                ;
    }
}
