package com.example.librarysystem.mapper;

import com.example.librarysystem.entity.Reader;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ReaderMapper {
    List<Reader> selectAll();
    int insert(Reader reader);
    int update(Reader reader);
    int deleteById(Integer readerId);
    Reader selectById(Integer readerId);
}
