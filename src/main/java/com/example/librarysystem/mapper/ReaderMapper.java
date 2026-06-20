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

    // —— 12位学号规则相关 ——
    // 统计同一班级（学号前10位相同）已有读者数
    int countByClassPrefix(@Param("prefix") String prefix);
    // 检查学号是否已存在
    int countByReaderNo(@Param("readerNo") String readerNo);
    // 按学号查找读者
    Reader selectByReaderNo(@Param("readerNo") String readerNo);
}
