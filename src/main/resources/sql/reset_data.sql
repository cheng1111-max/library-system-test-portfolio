-- ========================================
-- 数据重置脚本：清空所有数据
-- ========================================

SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM notice;
DELETE FROM borrow_record;
DELETE FROM book;
DELETE FROM reader;

SET FOREIGN_KEY_CHECKS = 1;
