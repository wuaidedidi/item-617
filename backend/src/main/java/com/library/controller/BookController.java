package com.library.controller;

import com.library.common.PageResult;
import com.library.common.Result;
import com.library.dto.BookDTO;
import com.library.entity.Book;
import com.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 图书控制器
 */
@RestController
@RequestMapping("/api/books")
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    /**
     * 分页查询图书列表
     */
    @GetMapping
    public Result<PageResult<Book>> getBookList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer status) {
        PageResult<Book> data = bookService.getBookList(page, size, title, author, isbn, categoryId, status);
        return Result.success(data);
    }
    
    /**
     * 搜索图书
     */
    @GetMapping("/search")
    public Result<PageResult<Book>> searchBooks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        PageResult<Book> data = bookService.getBookList(page, size, keyword, keyword, keyword, null, 1);
        return Result.success(data);
    }
    
    /**
     * 获取图书详情
     */
    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return Result.success(book);
    }
    
    /**
     * 新增图书 (管理员)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> createBook(@Valid @RequestBody BookDTO dto) {
        bookService.createBook(dto);
        return Result.success("创建成功", null);
    }
    
    /**
     * 更新图书 (管理员)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateBook(@PathVariable Long id, @Valid @RequestBody BookDTO dto) {
        bookService.updateBook(id, dto);
        return Result.success("更新成功", null);
    }
    
    /**
     * 删除图书 (管理员)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success("删除成功", null);
    }
    
    /**
     * 更新图书状态 (管理员)
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateBookStatus(@PathVariable Long id, @RequestParam Integer status) {
        bookService.updateBookStatus(id, status);
        return Result.success("状态更新成功", null);
    }
}
