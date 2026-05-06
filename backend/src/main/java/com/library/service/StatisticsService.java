package com.library.service;

import com.library.mapper.BorrowRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务
 */
@Service
public class StatisticsService {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private BookService bookService;
    
    @Autowired
    private BorrowService borrowService;
    
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    
    /**
     * 获取仪表盘统计数据
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalBooks", bookService.getBookCount());
        stats.put("availableBooks", bookService.getAvailableBookCount());
        stats.put("totalUsers", userService.getUserCount());
        stats.put("activeBorrows", borrowService.getActiveBorrowCount());
        stats.put("todayBorrows", borrowService.getTodayBorrowCount());
        stats.put("todayReturns", borrowService.getTodayReturnCount());
        stats.put("overdueCount", borrowService.getOverdueCount());
        
        return stats;
    }
    
    /**
     * 获取借阅趋势（近7天）
     */
    public List<Map<String, Object>> getBorrowTrend() {
        return borrowRecordMapper.getBorrowTrendLast7Days();
    }
    
    /**
     * 获取热门图书TOP10
     */
    public List<Map<String, Object>> getHotBooks() {
        return borrowRecordMapper.getHotBooks();
    }
}
