package com.qiao.usermanagement.integration;

import org.junit.jupiter.api.Test;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SecurityIntegrationTest
        extends AbstractIntegrationTest {

    @Test
    void shouldRejectAnonymousUser()
            throws Exception {
        mockMvc.perform(
                        get("/users")
                )
                .andExpect(
                        status().isUnauthorized()
                )
        ;
    }

    @Test
    void shouldAllowAccessWithJwt()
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

    @Test
    void shouldAllowAdminDelete()
            throws Exception {
        mockMvc.perform(
                        delete("/users/1")
                                .header("Authorization", "Bearer " + adminToken())
                )
                .andExpect(
                        result -> {
                            int status =
                                    result
                                            .getResponse()
                                            .getStatus();

                            assertTrue(
                                    status == 200
                                            || status == 204
                                            || status == 404
                            );
                        }
                )
        ;
    }

    @Test
    void shouldRejectUserDelete()
            throws Exception {

        mockMvc.perform(
                        delete("/users/1")
                                .header("Authorization", "Bearer " + userToken())
                )
                .andExpect(
                        status().isForbidden()
                )
        ;
    }

    @Test
    void shouldAllowAnonymousHealth()
            throws Exception {

        mockMvc.perform(
                        get("/actuator/health")
                )
                .andExpect(
                        status().isOk()
                )
        ;
    }

    @Test
    void shouldRejectMetricsForUser()
            throws Exception {

        mockMvc.perform(
                        get("/actuator/metrics")
                                .header("Authorization", "Bearer " + userToken())
                )
                .andExpect(
                        status().isForbidden()
                )
        ;

    }

    @Test
    void shouldAllowMetricsForActuator()
            throws Exception {
        mockMvc.perform(
                        get("/actuator/metrics")
                                .with(
                                        httpBasic(
                                                "monitor",
                                                "actuator"
                                        )
                                )
                )
                .andExpect(
                        status().isOk()
                )
        ;

    }
}
