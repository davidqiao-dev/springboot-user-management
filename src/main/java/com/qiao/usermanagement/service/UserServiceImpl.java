package com.qiao.usermanagement.service;

import com.qiao.usermanagement.cache.CachedUser;
import com.qiao.usermanagement.cache.CachedUserMapper;
import com.qiao.usermanagement.dto.UserSearchRequest;
import com.qiao.usermanagement.dto.UserUpdateReq;
import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.exception.BadRequestException;
import com.qiao.usermanagement.exception.DuplicateEmailException;
import com.qiao.usermanagement.exception.UserNotFoundException;
import com.qiao.usermanagement.mapper.UserMapper;
import com.qiao.usermanagement.dto.UserCreateReq;
import com.qiao.usermanagement.dto.UserResponse;
import com.qiao.usermanagement.repository.UserRepository;
import com.qiao.usermanagement.repository.specification.UserSpecification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    private final UserCacheService userCacheService;

    public UserServiceImpl(
            UserRepository repository,
            UserCacheService userCacheService
    ) {

        this.repository = repository;
        this.userCacheService = userCacheService;
    }

    @Override
    @Cacheable(value = "users", key = "#p0")
    public UserResponse getUser(Long id) {


        Optional<CachedUser> cached = userCacheService.get(id);
        if (cached.isPresent()) {
            CachedUser cachedUser = cached.get();

            if (!cachedUser.exists()) {
                throw new UserNotFoundException(id);
            }

            return CachedUserMapper.toUser(cachedUser);
        }

        System.out.println("loading user from database...");
        log.info("loading user {} from database...", id);
        Optional<UserEntity> userEntity = repository.findById(id);

        if (userEntity.isEmpty()) {
            userCacheService.put(CachedUserMapper.fromNull(id));

            throw new UserNotFoundException(id);
        }

        UserResponse userResponse = UserMapper.toResponse(userEntity.get());

        userCacheService.put(CachedUserMapper.fromUser(userResponse));

        return userResponse;
    }

    @Override
    public UserResponse createUser(UserCreateReq user) {

        if (
                repository.existsByEmail(
                        user.email()
                )
        ) {
            throw new DuplicateEmailException(user.email());
        }

        UserEntity entity = repository.save(
                UserMapper.toEntity(user)
        );
        return UserMapper.toResponse(entity);
    }

    @Override
    @CachePut(value = "users", key = "#id")
    public UserResponse updateUser(Long id, UserUpdateReq user) {

        UserEntity updateUser = repository.findById(id).orElseThrow(
                () -> new UserNotFoundException(id)
        );
        UserMapper.updateEntity(user, updateUser);

        if (
                !user.email().equals(updateUser.getEmail())
                        &&
                        repository.existsByEmail(user.email())
        ) {
            throw new DuplicateEmailException(user.email());
        }
        return UserMapper.toResponse(repository.save(updateUser));
    }

    @Override
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {

        if (!repository.existsById(id)) {
            throw new UserNotFoundException(id);
        }

        repository.deleteById(id);
    }

    @Override
    public Page<UserResponse> getUsers(
            int page
            , int size
            , String sortBy
            , String direction
    ) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return repository.findAll(pageable)
                .map(UserMapper::toResponse)
                ;
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        return UserMapper.toResponse(
                repository.findByEmail(email)
                        .orElseThrow(() -> new UserNotFoundException(email))
        )
                ;
    }

    @Override
    public Page<UserResponse> searchUsers(
            UserSearchRequest request
            , Pageable pageable) {

        validateSearchRequest(request);

        return repository.findAll(
                        UserSpecification.search(request)
                        , pageable
                )
                .map(UserMapper::toResponse)
                ;
    }

    private void validateSearchRequest(UserSearchRequest request) {

        if (
                request.minAge() != null
                        && request.maxAge() != null
                        && request.minAge() > request.maxAge()
        ) {
            throw new BadRequestException("minAge cannot be greater than maxAge");
        }
    }

}
