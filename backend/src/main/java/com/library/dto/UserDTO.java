package com.library.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 用户信息DTO (用于管理员操作)
 */
@Data
public class UserDTO {
    
    private Long id;
    
    private String username;
    
    private String password;
    
    @Pattern(regexp = "^$|^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "邮箱格式不正确")
    private String email;
    
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    private String avatar;
    
    private Integer roleId;
    
    private Integer status;
}
