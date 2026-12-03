package com.qiao.usermanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UserSearchRequest(

        @Size(
                max = 100,
                message = "name must not exceed 100 characters"
        )
        String name,

        @Min(
                value = 0
                , message = "minAge must be greater then or equal to 0"
        )
        @Max(
                value = 150
                , message = "minAge must not exceed 150"
        )
        Integer minAge,

        @Min(
                value = 0
                , message = "maxAge must be greater than or equal to 0"
        )
        @Max(
                value = 150,
                message = "maxAge must not exceed 150"
        )
        Integer maxAge,

        @Size(
                max = 255
                , message = "email must not exceed 255 characters"
        )
        String email
) {
}
