package com.qiao.usermanagement.controller;

import com.qiao.usermanagement.common.ApiResponse;
import com.qiao.usermanagement.dto.UserCreateReq;
import com.qiao.usermanagement.dto.UserResponse;
import com.qiao.usermanagement.dto.UserSearchRequest;
import com.qiao.usermanagement.dto.UserUpdateReq;
import com.qiao.usermanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'USER')"
    )
    @Operation(
            summary = "获取用户",
            description = "Required role: ADMIN, USER"
    )
    public ApiResponse<UserResponse> getUser(@PathVariable Long id) {

        return ApiResponse.success(
                userService.getUser(id)
        );
    }

    @PostMapping
    @PreAuthorize(
            "hasRole('ADMIN')"
    )
    @Operation(
            summary = "创建用户",
            description = "Required role: ADMIN"
    )
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserCreateReq user
    ) {

        UserResponse createdUser = userService.createUser(user);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponse.success(
                                "User created successfully",
                                createdUser)
                );
    }

    @PutMapping("/{id}")
    @PreAuthorize(
            "hasRole('ADMIN')"
    )
    @Operation(
            summary = "更新用户",
            description = "Required role: ADMIN"
    )
    public ApiResponse<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateReq user
    ) {

        return ApiResponse.success(
                "User updated successfully",
                userService.updateUser(id, user)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(
            "hasRole('ADMIN')"
    )
    @Operation(
            summary = "删除用户",
            description = "Required role: ADMIN"
    )
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'USER')"
    )
    @Operation(
            summary = "获取用户列表",
            description = "Required role: ADMIN, USER"
    )
    public ApiResponse<Page<UserResponse>> getUsers(
            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size,
            @RequestParam(defaultValue = "id")
            String sortBy,
            @RequestParam(defaultValue = "asc")
            String direction
    ) {

        return ApiResponse.success(
                userService.getUsers(page, size, sortBy, direction)
        );
    }


    @GetMapping("/search")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'USER')"
    )
    @Operation(
            summary = "高级查询",
            description = "Required role: ADMIN, USER"
    )
    public ApiResponse<Page<UserResponse>> searchUsers(
            @RequestParam(required = false)
            String name,
            @RequestParam(required = false)
            String email,
            @RequestParam(required = false)
            Integer minAge,
            @RequestParam(required = false)
            Integer maxAge,
            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size,
            @RequestParam(defaultValue = "id")
            String sortBy,
            @RequestParam(defaultValue = "asc")
            String direction
    ) {

        UserSearchRequest request =
                new UserSearchRequest(
                        name,
                        minAge,
                        maxAge,
                        email
                );
        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ApiResponse.success(
                userService.searchUsers(request, pageable)
        );
    }
}
