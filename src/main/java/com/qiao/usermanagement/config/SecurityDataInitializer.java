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

    @Bean
    public ApplicationRunner createUserAccount(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder
    ) {

        return args ->
        {
            boolean exists = accountRepository
                    .findByUsername("user")
                    .isPresent();

            if (exists) {
                return;
            }

            AccountEntity user = new AccountEntity();
            user.setUsername("user");
            user.setPassword(
                    passwordEncoder.encode("password")
            );

            user.setRole(Role.ROLE_USER);

            accountRepository.save(user);


        };
    }

    @Bean
    public ApplicationRunner createMonitorAccount(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args ->
        {
            boolean exists = accountRepository
                    .findByUsername("monitor")
                    .isPresent();

            if (exists) {
                return;
            }

            AccountEntity monitor = new AccountEntity();
            monitor.setUsername("monitor");
            monitor.setPassword(passwordEncoder.encode("actuator"));

            monitor.setRole(Role.ROLE_ACTUATOR);

            accountRepository.save(monitor);
        };
    }
}
