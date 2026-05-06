package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 图书DTO
 */
@Data
public class BookDTO {
    
    private Long id;
    
    private String isbn;
    
    @NotBlank(message = "书名不能为空")
    private String title;
    
    private String author;
    
    private String publisher;
    
    private LocalDate publishDate;
    
    private String coverImage;
    
    private String description;
    
    private BigDecimal price;
    
    private Integer categoryId;
    
    @NotNull(message = "总库存不能为空")
    private Integer totalStock;
    
    private Integer availableStock;
    
    private Integer status;
}
