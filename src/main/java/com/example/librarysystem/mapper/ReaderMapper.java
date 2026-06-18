package com.example.librarysystem.mapper;

import com.example.librarysystem.entity.Reader;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ReaderMapper {
    List<Reader> selectAll();
    int insert(Reader reader);
    int update(Reader reader);
    int deleteById(Integer readerId);
    Reader selectById(Integer readerId);
    int batchInsert(List<Reader> readers);
    List<Reader> selectPage(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);
    int count(@Param("keyword") String keyword);
    int countBeforeReaderId(@Param("readerId") Integer readerId, @Param("keyword") String keyword);
}
