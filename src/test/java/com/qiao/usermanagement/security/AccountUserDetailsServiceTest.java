package com.qiao.usermanagement.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class AccountUserDetailsServiceTest {

    @Autowired
    private UserDetailsService userDetailsService;

    @Test
    void shouldLoadAdmin() {

        UserDetails user = userDetailsService.loadUserByUsername("admin");

        assertThat(user.getUsername()).isEqualTo("admin");

        assertThat(user.getAuthorities()).isNotEmpty();
    }
}
