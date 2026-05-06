package com.library.controller;

import com.library.common.Result;
import com.library.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> data = statisticsService.getDashboardStats();
        return Result.success(data);
    }
    
    /**
     * 获取借阅趋势 (管理员)
     */
    @GetMapping("/borrow-trend")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Map<String, Object>>> getBorrowTrend() {
        List<Map<String, Object>> data = statisticsService.getBorrowTrend();
        return Result.success(data);
    }
    
    /**
     * 获取热门图书
     */
    @GetMapping("/hot-books")
    public Result<List<Map<String, Object>>> getHotBooks() {
        List<Map<String, Object>> data = statisticsService.getHotBooks();
        return Result.success(data);
    }
}
