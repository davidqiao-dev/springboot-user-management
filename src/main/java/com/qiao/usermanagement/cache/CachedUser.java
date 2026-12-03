package com.qiao.usermanagement.cache;

public record CachedUser(
        Long id,
        String name,
        String email,
        String mobile,
        Integer age,
        boolean exists
) {
}
