package com.qiao.usermanagement.cache;

public record CachedUser(
        Long id,
        String name,
        String email,
        Integer age,
        boolean exists
) {
}
