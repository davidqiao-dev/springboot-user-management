package com.qiao.usermanagement.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(

        @NotBlank(message = "app.admin.username is required")
        @Size(min = 3, max = 50)
        String username,

        @NotBlank(message = "app.admin.password is required")
        @Size(min = 8, max = 100)
        String password
) {


}
