package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.dto.CategoryDTO;
import com.library.entity.Category;
import com.library.exception.BusinessException;
import com.library.mapper.BookMapper;
import com.library.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分类服务
 */
@Service
public class CategoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    /**
     * 获取所有分类列表
     */
    public List<Category> getAllCategories() {
        return categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)
        );
    }
    
    /**
     * 获取分类树
     */
    public List<Map<String, Object>> getCategoryTree() {
        List<Category> categories = getAllCategories();
        return buildTree(categories, 0);
    }
    
    /**
     * 获取分类详情
     */
    public Category getCategoryById(Integer id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }
    
    /**
     * 新增分类
     */
    @Transactional
    public void createCategory(CategoryDTO dto) {
        // 检查名称是否重复
        Category exist = categoryMapper.selectOne(
            new LambdaQueryWrapper<Category>().eq(Category::getName, dto.getName())
        );
        if (exist != null) {
            throw new BusinessException("分类名称已存在");
        }
        
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        if (category.getParentId() == null) {
            category.setParentId(0);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        
        categoryMapper.insert(category);
        logger.info("新增分类: {}", dto.getName());
    }
    
    /**
     * 更新分类
     */
    @Transactional
    public void updateCategory(Integer id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 检查名称是否被其他分类使用
        if (!category.getName().equals(dto.getName())) {
            Category exist = categoryMapper.selectOne(
                new LambdaQueryWrapper<Category>().eq(Category::getName, dto.getName())
            );
            if (exist != null) {
                throw new BusinessException("分类名称已存在");
            }
        }
        
        BeanUtils.copyProperties(dto, category);
        category.setId(id);
        
        categoryMapper.updateById(category);
        logger.info("更新分类: {}", dto.getName());
    }
    
    /**
     * 删除分类
     */
    @Transactional
    public void deleteCategory(Integer id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 检查是否有子分类
        long childCount = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>().eq(Category::getParentId, id)
        );
        if (childCount > 0) {
            throw new BusinessException("该分类下有子分类，无法删除");
        }
        
        // 检查是否有图书使用该分类
        long bookCount = bookMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.library.entity.Book>()
                .eq(com.library.entity.Book::getCategoryId, id)
        );
        if (bookCount > 0) {
            throw new BusinessException("该分类下有图书，无法删除");
        }
        
        categoryMapper.deleteById(id);
        logger.info("删除分类: {}", category.getName());
    }
    
    private List<Map<String, Object>> buildTree(List<Category> categories, Integer parentId) {
        List<Map<String, Object>> tree = new ArrayList<>();
        
        for (Category category : categories) {
            if (category.getParentId().equals(parentId)) {
                Map<String, Object> node = new HashMap<>();
                node.put("id", category.getId());
                node.put("name", category.getName());
                node.put("description", category.getDescription());
                node.put("parentId", category.getParentId());
                node.put("sortOrder", category.getSortOrder());
                
                List<Map<String, Object>> children = buildTree(categories, category.getId());
                if (!children.isEmpty()) {
                    node.put("children", children);
                }
                
                tree.add(node);
            }
        }
        
        return tree;
    }
}
