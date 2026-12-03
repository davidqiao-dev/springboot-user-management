package com.qiao.usermanagement.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        String mobile,
        Integer age,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

}
