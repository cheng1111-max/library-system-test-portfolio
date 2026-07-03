package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.mapper.ReaderMapper;
import com.example.librarysystem.service.ReaderService;
import com.example.librarysystem.utils.PageResult;
import com.example.librarysystem.utils.PasswordUtil;
import com.example.librarysystem.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class ReaderServiceImpl implements ReaderService {

    @Autowired
    private ReaderMapper readerMapper;

    @Override
    public Result login(Integer readerId, String password) {
        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            return Result.fail("读者不存在");
        }
        // 支持两种模式：1) 数据库存的是 hash 过的密码 → 用 verify 比较
        //             2) 数据库存的是明文（旧数据）→ 直接 equals 比较
        boolean passwordOk = PasswordUtil.verify(password, reader.getPassword())
                || reader.getPassword().equals(password);
        if (!passwordOk) {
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
        if (reader.getReaderId() == null) {
            return Result.fail("读者ID不能为空");
        }

        Reader existingReader = readerMapper.selectById(reader.getReaderId());
        if (existingReader == null) {
            return Result.fail("读者不存在");
        }

        if (reader.getReaderName() != null && !reader.getReaderName().equals(existingReader.getReaderName())) {
            return Result.fail("姓名不可修改");
        }

        readerMapper.update(reader);
        return Result.success("修改成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result delete(Integer id) {
        try {
            readerMapper.deleteById(id);
            log.info("删除读者成功：readerId={}", id);
            return Result.success("删除成功");
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null && (message.contains("foreign key constraint")
                    || message.contains("外键约束")
                    || message.contains("FOREIGN KEY"))) {
                String errorMsg = "删除失败：该读者存在借阅记录，无法删除";
                log.error(errorMsg + "，readerId={}", id, e);
                return Result.fail(errorMsg);
            }
            log.error("删除读者失败：readerId={}", id, e);
            return Result.fail("删除失败：" + e.getMessage());
        }
    }

    @Override
    public Result batchAdd(List<Reader> readers) {
        if (readers == null || readers.isEmpty()) {
            return Result.fail("导入数据不能为空");
        }
        int count = readerMapper.batchInsert(readers);
        return Result.success("成功导入 " + count + " 位读者");
    }

    @Override
    public Result page(String keyword, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Reader> list = readerMapper.selectPage(keyword, offset, pageSize);
        int total = readerMapper.count(keyword);
        PageResult<Reader> pageResult = PageResult.of(list, pageNum, pageSize, total);
        return Result.success(pageResult);
    }

    @Override
    public Result findPage(Integer readerId, String keyword, int pageSize) {
        int rowNumber = readerMapper.countBeforeReaderId(readerId, keyword);
        if (rowNumber <= 0) rowNumber = 1;
        int pageNum = (rowNumber - 1) / pageSize + 1;
        return Result.success(pageNum);
    }

    // —— 12位学号规则相关 ——
    @Override
    public int countByClassPrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) return 0;
        return readerMapper.countByClassPrefix(prefix);
    }

    @Override
    public int countByReaderNo(String readerNo) {
        if (readerNo == null || readerNo.isEmpty()) return 0;
        return readerMapper.countByReaderNo(readerNo);
    }

    @Override
    public Reader findByReaderNo(String readerNo) {
        if (readerNo == null || readerNo.isEmpty()) return null;
        return readerMapper.selectByReaderNo(readerNo);
    }
}