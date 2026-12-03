package com.qiao.usermanagement.config;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class AdminPropertiesTest {

    @Autowired
    private AdminProperties adminProperties;

    @Test
    void shouldLoadProperties() {

        assertThat(adminProperties.username()).isNotBlank();
        assertThat(adminProperties.password()).isNotBlank();

        assertThat(adminProperties.username())
                .isIn(
                        "admin"
                        , "superadmin"
                )
        ;
    }


}
