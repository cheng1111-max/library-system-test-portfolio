package com.example.librarysystem.config;

import com.example.librarysystem.utils.SqlExportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// @Component
public class DataSyncRunner implements ApplicationRunner {

    @Autowired
    private SqlExportUtil sqlExportUtil;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("[数据同步] 应用启动完成，开始将数据库数据同步到 library_db.sql...");
        sqlExportUtil.exportDatabaseToSql();
        System.out.println("[数据同步] 数据库数据已同步到 library_db.sql");
    }
}
