package com.example.librarysystem.mapper;

import com.example.librarysystem.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BorrowRecordMapper {
    List<BorrowRecord> selectAll();
    int insert(BorrowRecord borrowRecord);
    int update(BorrowRecord borrowRecord);
    int deleteById(Integer borrowId);
    BorrowRecord selectById(Integer borrowId);

    List<BorrowRecord> selectByReaderId(@Param("readerId") Integer readerId);
    List<BorrowRecord> selectPage(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);
    int count(@Param("keyword") String keyword);
    int countBeforeBorrowId(@Param("borrowId") Integer borrowId, @Param("keyword") String keyword);
}