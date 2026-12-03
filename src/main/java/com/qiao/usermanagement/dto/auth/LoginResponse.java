package com.qiao.usermanagement.dto.auth;

public record LoginResponse(
        String accessToken,
        String tokenType
) {
}
