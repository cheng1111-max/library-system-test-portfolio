package com.example.librarysystem.mapper;
import com.example.librarysystem.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
@Mapper
public interface NoticeMapper {
    List<Notice> selectAll();
    int insert(Notice notice);
    int update(Notice notice);
    int deleteById(Integer noticeId);
    Notice selectById(Integer noticeId);
}