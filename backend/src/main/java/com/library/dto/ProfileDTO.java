package com.library.dto;

import lombok.Data;

/**
 * 个人信息更新DTO（不包含用户名）
 */
@Data
public class ProfileDTO {
    
    private String email;
    
    private String phone;
    
    private String avatar;
}
