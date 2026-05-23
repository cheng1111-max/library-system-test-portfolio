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

    // 添加这个方法：根据读者ID查询借阅记录
    List<BorrowRecord> selectByReaderId(@Param("readerId") Integer readerId);
}