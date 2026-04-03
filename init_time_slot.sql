-- 初始化时间段数据
INSERT INTO time_slot (slot_name, start_hour, end_hour, is_active, create_time) VALUES
('上午', 8, 12, 1, NOW()),
('下午', 14, 18, 1, NOW()),
('晚上', 19, 22, 1, NOW());
