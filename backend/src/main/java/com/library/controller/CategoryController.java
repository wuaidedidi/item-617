package com.library.controller;

import com.library.common.Result;
import com.library.dto.CategoryDTO;
import com.library.entity.Category;
import com.library.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * 获取所有分类列表
     */
    @GetMapping
    public Result<List<Category>> getAllCategories() {
        List<Category> data = categoryService.getAllCategories();
        return Result.success(data);
    }
    
    /**
     * 获取分类树
     */
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getCategoryTree() {
        List<Map<String, Object>> data = categoryService.getCategoryTree();
        return Result.success(data);
    }
    
    /**
     * 获取分类详情
     */
    @GetMapping("/{id}")
    public Result<Category> getCategoryById(@PathVariable Integer id) {
        Category category = categoryService.getCategoryById(id);
        return Result.success(category);
    }
    
    /**
     * 新增分类 (管理员)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> createCategory(@Valid @RequestBody CategoryDTO dto) {
        categoryService.createCategory(dto);
        return Result.success("创建成功", null);
    }
    
    /**
     * 更新分类 (管理员)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateCategory(@PathVariable Integer id, @Valid @RequestBody CategoryDTO dto) {
        categoryService.updateCategory(id, dto);
        return Result.success("更新成功", null);
    }
    
    /**
     * 删除分类 (管理员)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteCategory(@PathVariable Integer id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功", null);
    }
}
