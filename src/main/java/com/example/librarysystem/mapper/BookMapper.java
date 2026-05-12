package com.example.librarysystem.mapper;

import com.example.librarysystem.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BookMapper {
    List<Book> selectAll();
    int insert(Book book);
    int update(Book book);
    int deleteById(Integer bookId);
    Book selectById(Integer bookId);
}
