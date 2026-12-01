package com.qiao.usermanagement.controller;

import com.qiao.usermanagement.common.ApiResponse;
import com.qiao.usermanagement.model.UserRequest;
import com.qiao.usermanagement.model.UserResponse;
import com.qiao.usermanagement.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUser(@PathVariable Long id) {

        return ApiResponse.success(
                userService.getUser(id)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserRequest user) {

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
    public ApiResponse<UserResponse> updateUser(@Valid @PathVariable Long id,
                                                @RequestBody UserRequest user) {

        return ApiResponse.success(
                "User updated successfully",
                userService.updateUser(id, user)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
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
    public ApiResponse<UserResponse> getUserByEmail(
            @RequestParam String email
    ){

        return ApiResponse.success(
                userService.getUserByEmail(email)
        );
    }
}
