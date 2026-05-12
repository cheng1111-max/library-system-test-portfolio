package com.example.librarysystem.mapper;
import com.example.librarysystem.entity.Log;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
@Mapper
public interface LogMapper {
    List<Log> selectAll();
    int insert(Log log);
    int update(Log log);
    int deleteById(Integer logId);
    Log selectById(Integer logId);
}