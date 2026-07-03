package com.example.librarysystem.mapper;

import com.example.librarysystem.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BookMapper {
    List<Book> selectAll();
    int insert(Book book);
    int update(Book book);
    int deleteById(Integer bookId);
    Book selectById(Integer bookId);
    int batchInsert(List<Book> books);
    List<Book> selectPage(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);
    int count(@Param("keyword") String keyword);
    int countBeforeBookId(@Param("bookId") Integer bookId, @Param("keyword") String keyword);
    Book selectByIsbn(@Param("isbn") String isbn);
    int updateStockByIsbn(@Param("isbn") String isbn, @Param("totalStock") Integer totalStock, @Param("availableStock") Integer availableStock);
}
