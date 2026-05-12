package com.example.librarysystem.mapper;
import com.example.librarysystem.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
@Mapper
public interface BorrowRecordMapper {
    List<BorrowRecord> selectAll();
    int insert(BorrowRecord borrowRecord);
    int update(BorrowRecord borrowRecord);
    int deleteById(Integer borrowId);
    BorrowRecord selectById(Integer borrowId);
}