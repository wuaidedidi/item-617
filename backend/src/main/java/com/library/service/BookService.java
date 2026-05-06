package com.library.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.dto.BookDTO;
import com.library.entity.Book;
import com.library.exception.BusinessException;
import com.library.mapper.BookMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 图书服务
 */
@Service
public class BookService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    
    @Autowired
    private BookMapper bookMapper;
    
    /**
     * 分页查询图书
     */
    public PageResult<Book> getBookList(Integer page, Integer size, String title, 
                                        String author, String isbn, 
                                        Integer categoryId, Integer status) {
        Page<Book> pageParam = new Page<>(page, size);
        Page<Book> result = (Page<Book>) bookMapper.selectBookPage(pageParam, title, author, isbn, categoryId, status);
        return PageResult.of(result);
    }
    
    /**
     * 获取图书详情
     */
    public Book getBookById(Long id) {
        Book book = bookMapper.selectBookById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        return book;
    }
    
    /**
     * 新增图书
     */
    @Transactional
    public void createBook(BookDTO dto) {
        // 验证库存
        if (dto.getTotalStock() == null || dto.getTotalStock() <= 0) {
            throw new BusinessException("总库存必须大于0");
        }
        
        Book book = new Book();
        BeanUtils.copyProperties(dto, book);
        
        if (book.getAvailableStock() == null) {
            book.setAvailableStock(book.getTotalStock());
        }
        if (book.getStatus() == null) {
            book.setStatus(1);
        }
        
        bookMapper.insert(book);
        logger.info("新增图书: {}", dto.getTitle());
    }
    
    /**
     * 更新图书
     */
    @Transactional
    public void updateBook(Long id, BookDTO dto) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        // 计算可借数量变化
        int stockDiff = dto.getTotalStock() - book.getTotalStock();
        int newAvailable = book.getAvailableStock() + stockDiff;
        if (newAvailable < 0) {
            throw new BusinessException("总库存不能小于已借出数量");
        }
        
        BeanUtils.copyProperties(dto, book);
        book.setId(id);
        book.setAvailableStock(newAvailable);
        
        bookMapper.updateById(book);
        logger.info("更新图书: {}", dto.getTitle());
    }
    
    /**
     * 删除图书
     */
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        if (book.getAvailableStock() < book.getTotalStock()) {
            throw new BusinessException("该图书有未归还的借阅记录，无法删除");
        }
        
        bookMapper.deleteById(id);
        logger.info("删除图书: {}", book.getTitle());
    }
    
    /**
     * 更新图书状态
     */
    @Transactional
    public void updateBookStatus(Long id, Integer status) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        book.setStatus(status);
        bookMapper.updateById(book);
        logger.info("更新图书状态: {} -> {}", book.getTitle(), status);
    }
    
    /**
     * 获取图书总数
     */
    public long getBookCount() {
        return bookMapper.selectCount(null);
    }
    
    /**
     * 获取可借图书总数
     */
    public long getAvailableBookCount() {
        return bookMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Book>()
                .gt(Book::getAvailableStock, 0)
                .eq(Book::getStatus, 1)
        );
    }
}
