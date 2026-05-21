package com.example.librarysystem.mapper;

import com.example.librarysystem.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AdminMapper {
    List<Admin> selectAll();
    int insert(Admin admin);
    int update(Admin admin);
    int deleteById(Integer adminId);
    Admin selectById(Integer adminId);

    // 添加这个方法
    Admin selectByAdminAccount(@Param("adminAccount") String adminAccount);
}