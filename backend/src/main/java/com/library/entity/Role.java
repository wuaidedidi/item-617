package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 角色实体类
 */
@Data
@TableName("sys_role")
public class Role {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String code;
    
    private String description;
}
