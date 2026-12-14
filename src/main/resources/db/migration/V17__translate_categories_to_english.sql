-- V17__translate_categories_to_english.sql
-- Convert default Vietnamese category names to English while preserving IDs and transaction references

UPDATE categories SET name = 'Salary' WHERE name = 'Lương' AND type = 'INCOME';
UPDATE categories SET name = 'Bonus' WHERE name = 'Thưởng' AND type = 'INCOME';
UPDATE categories SET name = 'Other Income' WHERE name = 'Thu nhập khác' AND type = 'INCOME';

UPDATE categories SET name = 'Food & Dining' WHERE name = 'Ăn uống' AND type = 'EXPENSE';
UPDATE categories SET name = 'Transportation' WHERE name = 'Di chuyển' AND type = 'EXPENSE';
UPDATE categories SET name = 'Shopping' WHERE name = 'Mua sắm' AND type = 'EXPENSE';
UPDATE categories SET name = 'Entertainment' WHERE name = 'Giải trí' AND type = 'EXPENSE';
UPDATE categories SET name = 'Health' WHERE name = 'Sức khỏe' AND type = 'EXPENSE';
UPDATE categories SET name = 'Education' WHERE name = 'Giáo dục' AND type = 'EXPENSE';
UPDATE categories SET name = 'Housing' WHERE name = 'Nhà ở' AND type = 'EXPENSE';
UPDATE categories SET name = 'Bills & Utilities' WHERE name = 'Hóa đơn & Tiện ích' AND type = 'EXPENSE';
UPDATE categories SET name = 'Other' WHERE name = 'Khác' AND type = 'EXPENSE';
