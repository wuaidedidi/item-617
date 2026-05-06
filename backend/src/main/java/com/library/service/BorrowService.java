package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.exception.BusinessException;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 借阅服务
 */
@Service
public class BorrowService {
    
    private static final Logger logger = LoggerFactory.getLogger(BorrowService.class);
    
    private static final int MAX_BORROW_LIMIT = 5; // 最大借阅数量
    private static final int BORROW_DAYS = 30; // 借阅天数
    private static final int RENEW_DAYS = 15; // 续借天数
    
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    /**
     * 分页查询借阅记录 (管理员)
     */
    public PageResult<BorrowRecord> getBorrowList(Integer page, Integer size, 
                                                   Integer status, String username, String bookTitle) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        Page<BorrowRecord> result = (Page<BorrowRecord>) borrowRecordMapper.selectBorrowPage(
            pageParam, null, status, username, bookTitle
        );
        return PageResult.of(result);
    }
    
    /**
     * 获取用户借阅记录
     */
    public PageResult<BorrowRecord> getMyBorrowList(Long userId, Integer page, Integer size, Integer status) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        Page<BorrowRecord> result = (Page<BorrowRecord>) borrowRecordMapper.selectBorrowPage(
            pageParam, userId, status, null, null
        );
        return PageResult.of(result);
    }
    
    /**
     * 获取借阅记录详情
     */
    public BorrowRecord getBorrowById(Long id) {
        BorrowRecord record = borrowRecordMapper.selectBorrowById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        return record;
    }
    
    /**
     * 借阅图书
     */
    @Transactional
    public void borrowBook(Long userId, Long bookId) {
        // 检查用户借阅数量
        int activeBorrows = borrowRecordMapper.countActiveBorrowsByUser(userId);
        if (activeBorrows >= MAX_BORROW_LIMIT) {
            throw new BusinessException("借阅数量已达上限（" + MAX_BORROW_LIMIT + "本）");
        }
        
        // 检查是否已借阅该书
        int existBorrow = borrowRecordMapper.countActiveBorrowsByUserAndBook(userId, bookId);
        if (existBorrow > 0) {
            throw new BusinessException("您已借阅此书，请先归还");
        }
        
        // 检查图书库存
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        if (book.getStatus() != 1) {
            throw new BusinessException("该图书已下架");
        }
        if (book.getAvailableStock() <= 0) {
            throw new BusinessException("该图书暂无库存");
        }
        
        // 创建借阅记录
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(BORROW_DAYS));
        record.setStatus(1); // 借阅中
        
        borrowRecordMapper.insert(record);
        
        // 更新图书库存
        book.setAvailableStock(book.getAvailableStock() - 1);
        bookMapper.updateById(book);
        
        logger.info("用户{}借阅图书: {}", userId, book.getTitle());
    }
    
    /**
     * 归还图书
     */
    @Transactional
    public void returnBook(Long userId, Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        
        // 普通用户只能归还自己的借阅
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此借阅记录");
        }
        
        if (record.getStatus() != 1 && record.getStatus() != 3) {
            throw new BusinessException("该借阅已归还");
        }
        
        // 更新借阅记录
        record.setReturnDate(LocalDateTime.now());
        record.setStatus(2); // 已归还
        borrowRecordMapper.updateById(record);
        
        // 恢复图书库存
        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            book.setAvailableStock(book.getAvailableStock() + 1);
            bookMapper.updateById(book);
        }
        
        logger.info("用户{}归还图书: recordId={}", userId, recordId);
    }
    
    /**
     * 管理员归还图书
     */
    @Transactional
    public void adminReturnBook(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        
        if (record.getStatus() != 1 && record.getStatus() != 3) {
            throw new BusinessException("该借阅已归还");
        }
        
        // 更新借阅记录
        record.setReturnDate(LocalDateTime.now());
        record.setStatus(2); // 已归还
        borrowRecordMapper.updateById(record);
        
        // 恢复图书库存
        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            book.setAvailableStock(book.getAvailableStock() + 1);
            bookMapper.updateById(book);
        }
        
        logger.info("管理员归还图书: recordId={}", recordId);
    }
    
    /**
     * 续借图书
     */
    @Transactional
    public void renewBook(Long userId, Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此借阅记录");
        }
        
        if (record.getStatus() != 1) {
            throw new BusinessException("该借阅无法续借");
        }
        
        // 续借：延长应还日期
        record.setDueDate(record.getDueDate().plusDays(RENEW_DAYS));
        record.setRemark("已续借" + RENEW_DAYS + "天");
        borrowRecordMapper.updateById(record);
        
        logger.info("用户{}续借图书: recordId={}", userId, recordId);
    }
    
    /**
     * 获取借阅中数量
     */
    public long getActiveBorrowCount() {
        return borrowRecordMapper.selectCount(
            new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getStatus, 1)
        );
    }
    
    /**
     * 获取今日借阅数量
     */
    public long getTodayBorrowCount() {
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return borrowRecordMapper.selectCount(
            new LambdaQueryWrapper<BorrowRecord>()
                .ge(BorrowRecord::getBorrowDate, todayStart)
        );
    }
    
    /**
     * 获取今日归还数量
     */
    public long getTodayReturnCount() {
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return borrowRecordMapper.selectCount(
            new LambdaQueryWrapper<BorrowRecord>()
                .ge(BorrowRecord::getReturnDate, todayStart)
                .eq(BorrowRecord::getStatus, 2)
        );
    }
    
    /**
     * 获取逾期数量
     */
    public long getOverdueCount() {
        return borrowRecordMapper.selectCount(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, 1)
                .lt(BorrowRecord::getDueDate, LocalDateTime.now())
        );
    }
    
    /**
     * 更新逾期状态
     */
    @Transactional
    public void updateOverdueStatus() {
        borrowRecordMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, 1)
                .lt(BorrowRecord::getDueDate, LocalDateTime.now())
        ).forEach(record -> {
            record.setStatus(3); // 已逾期
            borrowRecordMapper.updateById(record);
        });
    }
}
