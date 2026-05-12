package com.example.librarysystem.mapper;
import com.example.librarysystem.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
@Mapper
public interface CategoryMapper {
    List<Category> selectAll();
    int insert(Category category);
    int update(Category category);
    int deleteById(Integer categoryId);
    Category selectById(Integer categoryId);
}