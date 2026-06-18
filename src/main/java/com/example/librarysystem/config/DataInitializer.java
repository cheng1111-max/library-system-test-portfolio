package com.example.librarysystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            // 检查表是否存在
            Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'library_db' AND table_name = 'reader'", 
                Integer.class);
            
            if (tableCount == null || tableCount == 0) {
                System.out.println("[数据初始化] 检测到表不存在，正在创建表并导入数据...");
                executeSqlFile();
                System.out.println("[数据初始化] 表创建和数据导入完成！");
            } else {
                // 表存在，检查数据是否为空
                Integer readerCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM reader", Integer.class);
                if (readerCount != null && readerCount == 0) {
                    System.out.println("[数据初始化] 表已存在但数据为空，正在导入初始数据...");
                    executeInsertData();
                    System.out.println("[数据初始化] 初始数据导入完成！");
                } else {
                    System.out.println("[数据初始化] 数据库已就绪，共有 " + readerCount + " 条读者数据");
                }
            }
        } catch (Exception e) {
            System.err.println("[数据初始化] 初始化检查失败: " + e.getMessage());
            System.out.println("[数据初始化] 提示：请确保MySQL已启动且library_db数据库已创建");
        }
    }

    private void executeSqlFile() {
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("sql/library_db.sql")) {
            if (is == null) {
                System.err.println("[数据初始化] 未找到 library_db.sql 文件");
                return;
            }

            String sqlContent = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));

            // 分割并执行SQL语句
            String[] statements = sqlContent.split(";");
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        jdbcTemplate.execute(trimmed);
                    } catch (Exception e) {
                        // 忽略单条SQL执行错误
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[数据初始化] 执行SQL文件失败: " + e.getMessage());
        }
    }

    private void executeInsertData() {
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("sql/library_db.sql")) {
            if (is == null) return;

            String sqlContent = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));

            // 只执行INSERT语句
            String[] statements = sqlContent.split(";");
            boolean inInsertSection = false;
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (trimmed.contains("INSERT INTO reader")) {
                    inInsertSection = true;
                }
                if (trimmed.contains("INSERT INTO book")) {
                    inInsertSection = false;
                }
                
                if (inInsertSection && trimmed.startsWith("INSERT")) {
                    try {
                        jdbcTemplate.execute(trimmed);
                    } catch (Exception e) {
                        // 忽略错误
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[数据初始化] 导入数据失败: " + e.getMessage());
        }
    }
}
