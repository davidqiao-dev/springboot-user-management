package com.qiao.usermanagement.dto;

import jakarta.validation.constraints.*;

public record UserUpdateReq(

        @NotBlank(message = "用户名不能为空")
        @Size(max = 100, message = "用户名长度不能超过100")
        String name,

        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        String email,

        String mobile,

        @Min(value = 18, message = "年龄不能小于18")
        @Max(value = 180, message = "年龄不能大于180")
        Integer age
) {
}
