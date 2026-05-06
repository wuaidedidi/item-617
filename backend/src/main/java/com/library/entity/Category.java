package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 图书分类实体类
 */
@Data
@TableName("category")
public class Category {
    
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String name;
    
    private String description;
    
    private Integer parentId;
    
    private Integer sortOrder;
}
