package com.example.librarysystem.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
    private List<T> list;
    private Integer pageNum;
    private Integer pageSize;
    private Integer total;
    private Integer totalPages;

    public static <T> PageResult<T> of(List<T> list, int pageNum, int pageSize, int total) {
        int totalPages = (int) Math.ceil((double) total / pageSize);
        return new PageResult<>(list, pageNum, pageSize, total, totalPages);
    }
}