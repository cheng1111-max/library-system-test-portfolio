package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.mapper.ReaderMapper;
import com.example.librarysystem.service.ReaderService;
import com.example.librarysystem.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReaderServiceImpl implements ReaderService {

    @Autowired
    private ReaderMapper readerMapper;

    // 核心修正：去掉selectByReaderNo，改用selectById做登录（适配成员B的Mapper）
    @Override
    public Result login(Integer readerId, String password) {
        // 用成员B已有的selectById方法（替代selectByReaderNo）
        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            return Result.fail("读者不存在");
        }
        if (!reader.getPassword().equals(password)) {
            return Result.fail("密码错误");
        }
        if (reader.getStatus() == 0) {
            return Result.fail("账号已禁用");
        }
        return Result.success(reader);
    }

    @Override
    public Result list() {
        List<Reader> list = readerMapper.selectAll();
        return Result.success(list);
    }

    @Override
    public Result add(Reader reader) {
        readerMapper.insert(reader);
        return Result.success("添加成功");
    }

    @Override
    public Result update(Reader reader) {
        readerMapper.update(reader);
        return Result.success("修改成功");
    }

    @Override
    public Result delete(Integer id) {
        readerMapper.deleteById(id);
        return Result.success("删除成功");
    }
}