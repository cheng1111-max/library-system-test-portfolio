package com.example.librarysystem.mapper;
import com.example.librarysystem.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
@Mapper
public interface AdminMapper {
    List<Admin> selectAll();
    int insert(Admin admin);
    int update(Admin admin);
    int deleteById(Integer adminId);
    Admin selectById(Integer adminId);
}