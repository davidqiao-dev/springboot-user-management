package com.qiao.usermanagement.cache;

import com.qiao.usermanagement.dto.UserResponse;

public class CachedUserMapper {
    private CachedUserMapper() {
    }

    public static CachedUser fromUser(UserResponse user) {
        return new CachedUser(
                user.id(),
                user.name(),
                user.email(),
                user.mobile(),
                user.age(),
                true
        );
    }

    public static UserResponse toUser(CachedUser cachedUser) {
        return new UserResponse(
                cachedUser.id(),
                cachedUser.name(),
                cachedUser.email(),
                cachedUser.mobile(),
                cachedUser.age(),
                null,
                null
        );
    }

    public static CachedUser fromNull(Long id) {
        return new CachedUser(id,
                null,
                null,
                null,
                null,
                false
        );
    }
}
