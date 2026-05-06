package com.library.controller;

import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 借阅控制器
 */
@RestController
@RequestMapping("/api/borrows")
public class BorrowController {
    
    @Autowired
    private BorrowService borrowService;
    
    /**
     * 分页查询借阅记录 (管理员)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<BorrowRecord>> getBorrowList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String bookTitle) {
        PageResult<BorrowRecord> data = borrowService.getBorrowList(page, size, status, username, bookTitle);
        return Result.success(data);
    }
    
    /**
     * 获取我的借阅记录
     */
    @GetMapping("/my")
    public Result<PageResult<BorrowRecord>> getMyBorrowList(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        PageResult<BorrowRecord> data = borrowService.getMyBorrowList(user.getId(), page, size, status);
        return Result.success(data);
    }
    
    /**
     * 获取借阅记录详情
     */
    @GetMapping("/{id}")
    public Result<BorrowRecord> getBorrowById(@PathVariable Long id) {
        BorrowRecord record = borrowService.getBorrowById(id);
        return Result.success(record);
    }
    
    /**
     * 借阅图书
     */
    @PostMapping("/borrow/{bookId}")
    public Result<Void> borrowBook(@AuthenticationPrincipal User user, @PathVariable Long bookId) {
        borrowService.borrowBook(user.getId(), bookId);
        return Result.success("借阅成功", null);
    }
    
    /**
     * 归还图书
     */
    @PostMapping("/return/{id}")
    public Result<Void> returnBook(@AuthenticationPrincipal User user, @PathVariable Long id) {
        borrowService.returnBook(user.getId(), id);
        return Result.success("归还成功", null);
    }
    
    /**
     * 管理员归还图书
     */
    @PostMapping("/admin-return/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> adminReturnBook(@PathVariable Long id) {
        borrowService.adminReturnBook(id);
        return Result.success("归还成功", null);
    }
    
    /**
     * 续借图书
     */
    @PostMapping("/renew/{id}")
    public Result<Void> renewBook(@AuthenticationPrincipal User user, @PathVariable Long id) {
        borrowService.renewBook(user.getId(), id);
        return Result.success("续借成功", null);
    }
}
