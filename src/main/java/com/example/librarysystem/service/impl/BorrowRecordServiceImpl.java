package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.mapper.BorrowRecordMapper;
import com.example.librarysystem.service.BorrowRecordService;
import com.example.librarysystem.utils.PageResult;
import com.example.librarysystem.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BorrowRecordServiceImpl implements BorrowRecordService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Override
    public Result list() {
        List<BorrowRecord> list = borrowRecordMapper.selectAll();
        return Result.success(list);
    }

    @Override
    public Result add(BorrowRecord record) {
        borrowRecordMapper.insert(record);
        return Result.success("添加成功");
    }

    @Override
    public Result update(BorrowRecord record) {
        borrowRecordMapper.update(record);
        return Result.success("修改成功");
    }

    @Override
    public Result delete(Integer id) {
        borrowRecordMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result page(String keyword, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<BorrowRecord> list = borrowRecordMapper.selectPage(keyword, offset, pageSize);
        int total = borrowRecordMapper.count(keyword);
        PageResult<BorrowRecord> pageResult = PageResult.of(list, pageNum, pageSize, total);
        return Result.success(pageResult);
    }

    @Override
    public Result findPage(Integer borrowId, String keyword, int pageSize) {
        int rowNumber = borrowRecordMapper.countBeforeBorrowId(borrowId, keyword);
        if (rowNumber <= 0) rowNumber = 1;
        int pageNum = (rowNumber - 1) / pageSize + 1;
        return Result.success(pageNum);
    }
}