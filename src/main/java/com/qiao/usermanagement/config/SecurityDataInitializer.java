package com.qiao.usermanagement.config;

import com.qiao.usermanagement.entity.AccountEntity;
import com.qiao.usermanagement.repository.AccountRepository;
import com.qiao.usermanagement.security.Role;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityDataInitializer {

    @Bean
    public ApplicationRunner createAdminAccount(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            AdminProperties adminProperties

    ) {

        return args -> {
            boolean exists = accountRepository
                    .findByUsername(adminProperties.username())
                    .isPresent();

            if (exists) {
                return;
            }

            AccountEntity admin = new AccountEntity();
            admin.setUsername(adminProperties.username());
            admin.setPassword(
                    passwordEncoder.encode(adminProperties.password())
            );

            admin.setRole(Role.ROLE_ADMIN);

            accountRepository.save(admin);

        };

    }
}
