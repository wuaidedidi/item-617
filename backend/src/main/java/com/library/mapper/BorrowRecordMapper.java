package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 借阅记录Mapper
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {
    
    @Select("<script>" +
            "SELECT br.*, u.username, b.title as book_title, b.isbn as book_isbn " +
            "FROM borrow_record br " +
            "LEFT JOIN sys_user u ON br.user_id = u.id " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "<where>" +
            "<if test='userId != null'>" +
            "AND br.user_id = #{userId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND br.status = #{status} " +
            "</if>" +
            "<if test='username != null and username != \"\"'>" +
            "AND u.username LIKE CONCAT('%', #{username}, '%') " +
            "</if>" +
            "<if test='bookTitle != null and bookTitle != \"\"'>" +
            "AND b.title LIKE CONCAT('%', #{bookTitle}, '%') " +
            "</if>" +
            "</where>" +
            "ORDER BY br.created_at DESC" +
            "</script>")
    IPage<BorrowRecord> selectBorrowPage(Page<BorrowRecord> page,
                                         @Param("userId") Long userId,
                                         @Param("status") Integer status,
                                         @Param("username") String username,
                                         @Param("bookTitle") String bookTitle);
    
    @Select("SELECT br.*, u.username, b.title as book_title, b.isbn as book_isbn " +
            "FROM borrow_record br " +
            "LEFT JOIN sys_user u ON br.user_id = u.id " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE br.id = #{id}")
    BorrowRecord selectBorrowById(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) FROM borrow_record WHERE user_id = #{userId} AND status = 1")
    int countActiveBorrowsByUser(@Param("userId") Long userId);
    
    @Select("SELECT COUNT(*) FROM borrow_record WHERE book_id = #{bookId} AND user_id = #{userId} AND status = 1")
    int countActiveBorrowsByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);
    
    @Select("SELECT DATE(borrow_date) as date, COUNT(*) as count " +
            "FROM borrow_record " +
            "WHERE borrow_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(borrow_date) " +
            "ORDER BY date")
    List<Map<String, Object>> getBorrowTrendLast7Days();
    
    @Select("SELECT b.id, b.title, COUNT(br.id) as borrow_count " +
            "FROM book b " +
            "LEFT JOIN borrow_record br ON b.id = br.book_id " +
            "GROUP BY b.id, b.title " +
            "ORDER BY borrow_count DESC " +
            "LIMIT 10")
    List<Map<String, Object>> getHotBooks();
}
