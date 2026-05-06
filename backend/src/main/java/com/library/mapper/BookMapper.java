package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 图书Mapper
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {
    
    @Select("<script>" +
            "SELECT b.*, c.name as category_name FROM book b " +
            "LEFT JOIN category c ON b.category_id = c.id " +
            "<where>" +
            "<if test='title != null and title != \"\"'>" +
            "AND b.title LIKE CONCAT('%', #{title}, '%') " +
            "</if>" +
            "<if test='author != null and author != \"\"'>" +
            "AND b.author LIKE CONCAT('%', #{author}, '%') " +
            "</if>" +
            "<if test='isbn != null and isbn != \"\"'>" +
            "AND b.isbn LIKE CONCAT('%', #{isbn}, '%') " +
            "</if>" +
            "<if test='categoryId != null'>" +
            "AND b.category_id = #{categoryId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND b.status = #{status} " +
            "</if>" +
            "</where>" +
            "ORDER BY b.created_at DESC" +
            "</script>")
    IPage<Book> selectBookPage(Page<Book> page, 
                               @Param("title") String title,
                               @Param("author") String author,
                               @Param("isbn") String isbn,
                               @Param("categoryId") Integer categoryId,
                               @Param("status") Integer status);
    
    @Select("SELECT b.*, c.name as category_name FROM book b " +
            "LEFT JOIN category c ON b.category_id = c.id " +
            "WHERE b.id = #{id}")
    Book selectBookById(@Param("id") Long id);
}
