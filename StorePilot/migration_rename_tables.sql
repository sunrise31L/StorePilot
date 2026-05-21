-- ============================================================
-- Migration: Rename tables & columns (safe — skips if already done)
-- Database: sky_take_out @ 192.168.186.128:3306
-- Usage: mysql -h 192.168.186.128 -u root -p'123456' sky_take_out < migration_rename_tables.sql
-- ============================================================

DELIMITER //

-- Helper: rename table only if old exists and new doesn't
CREATE PROCEDURE IF NOT EXISTS safe_rename_table(IN old_name VARCHAR(64), IN new_name VARCHAR(64))
BEGIN
  DECLARE old_exists INT DEFAULT 0;
  DECLARE new_exists INT DEFAULT 0;
  SELECT COUNT(*) INTO old_exists FROM information_schema.tables
    WHERE table_schema = 'sky_take_out' AND table_name = old_name;
  SELECT COUNT(*) INTO new_exists FROM information_schema.tables
    WHERE table_schema = 'sky_take_out' AND table_name = new_name;
  IF old_exists > 0 AND new_exists = 0 THEN
    SET @sql = CONCAT('RENAME TABLE `', old_name, '` TO `', new_name, '`');
    PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    SELECT CONCAT('OK: ', old_name, ' → ', new_name) AS result;
  ELSEIF new_exists > 0 THEN
    SELECT CONCAT('SKIP: ', new_name, ' already exists') AS result;
  ELSE
    SELECT CONCAT('SKIP: ', old_name, ' not found') AS result;
  END IF;
END //

-- Helper: rename column only if old exists and new doesn't
CREATE PROCEDURE IF NOT EXISTS safe_rename_column(
  IN tbl VARCHAR(64), IN old_col VARCHAR(64), IN new_col VARCHAR(64), IN col_type VARCHAR(64))
BEGIN
  DECLARE old_exists INT DEFAULT 0;
  DECLARE new_exists INT DEFAULT 0;
  SELECT COUNT(*) INTO old_exists FROM information_schema.columns
    WHERE table_schema = 'sky_take_out' AND table_name = tbl AND column_name = old_col;
  SELECT COUNT(*) INTO new_exists FROM information_schema.columns
    WHERE table_schema = 'sky_take_out' AND table_name = tbl AND column_name = new_col;
  IF old_exists > 0 AND new_exists = 0 THEN
    SET @sql = CONCAT('ALTER TABLE `', tbl, '` CHANGE COLUMN `', old_col, '` `', new_col, '` ', col_type);
    PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    SELECT CONCAT('OK: ', tbl, '.', old_col, ' → ', new_col) AS result;
  ELSEIF new_exists > 0 THEN
    SELECT CONCAT('SKIP: ', tbl, '.', new_col, ' already exists') AS result;
  ELSE
    SELECT CONCAT('SKIP: ', tbl, '.', old_col, ' not found') AS result;
  END IF;
END //

DELIMITER ;

-- Execute table renames
CALL safe_rename_table('dish', 'product');
CALL safe_rename_table('dish_flavor', 'product_spec');
CALL safe_rename_table('setmeal', 'combo');
CALL safe_rename_table('setmeal_dish', 'combo_product');

-- Execute column renames
CALL safe_rename_column('shopping_cart', 'dish_id', 'product_id', 'BIGINT');
CALL safe_rename_column('shopping_cart', 'setmeal_id', 'combo_id', 'BIGINT');
CALL safe_rename_column('shopping_cart', 'dish_flavor', 'product_spec', 'VARCHAR(255)');
CALL safe_rename_column('order_detail', 'dish_id', 'product_id', 'BIGINT');
CALL safe_rename_column('order_detail', 'setmeal_id', 'combo_id', 'BIGINT');
CALL safe_rename_column('order_detail', 'dish_flavor', 'product_spec', 'VARCHAR(255)');

-- Cleanup
DROP PROCEDURE IF EXISTS safe_rename_table;
DROP PROCEDURE IF EXISTS safe_rename_column;
