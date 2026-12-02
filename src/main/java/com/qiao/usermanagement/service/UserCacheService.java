package com.qiao.usermanagement.service;

import com.qiao.usermanagement.cache.CachedUser;

import java.util.Optional;

public interface UserCacheService {

    Optional<CachedUser> get(Long id);

    void put(CachedUser user);

    void evict(Long id);

}
