-- =============================================================
-- 校园二手交易平台 演示种子数据（可重复执行）
-- 由 spring.sql.init.mode=always 在后端启动时自动加载，先于业务代码。
-- 固定主键 + ON DUPLICATE KEY UPDATE：重启/重复执行不会产生重复数据。
--
-- 约定：
--   演示账号密码统一为 123456（下方 BCrypt 哈希即 123456）
--   users.status  1=正常 0=禁用；role 0=普通用户 1=管理员
--   products.status 0=在售 1=已售；category 取值与前端分类 value 一致
--   orders.status  0=待处理 1=已完成 4=已取消
--   messages.is_read 0=未读 1=已读
-- =============================================================

-- ---------- 用户 ----------
INSERT INTO users (id, username, email, password, phone, avatar, status, role, created_time, updated_time, deleted) VALUES
(1, 'admin', 'admin@test.com',  '$2a$10$O6QO3g0RYDXZtpDESsEHF.guJ6mqmnYdQQsSPPaSWVYrlp8tekMtC', NULL, NULL, 1, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00', 0),
(2, 'stu',   'stu@test.com',   '$2a$10$O6QO3g0RYDXZtpDESsEHF.guJ6mqmnYdQQsSPPaSWVYrlp8tekMtC', NULL, NULL, 1, 0, '2026-12-01 09:10:00', '2026-12-01 09:10:00', 0),
(3, '林晓雨', 'linxy@test.com', '$2a$10$O6QO3g0RYDXZtpDESsEHF.guJ6mqmnYdQQsSPPaSWVYrlp8tekMtC', NULL, NULL, 1, 0, '2026-12-02 10:00:00', '2026-12-02 10:00:00', 0),
(4, '陈志强', 'chenzq@test.com','$2a$10$O6QO3g0RYDXZtpDESsEHF.guJ6mqmnYdQQsSPPaSWVYrlp8tekMtC', NULL, NULL, 1, 0, '2026-12-02 11:20:00', '2026-12-02 11:20:00', 0),
(5, '李沐宸', 'limc@test.com', '$2a$10$O6QO3g0RYDXZtpDESsEHF.guJ6mqmnYdQQsSPPaSWVYrlp8tekMtC', NULL, NULL, 1, 0, '2026-12-03 08:40:00', '2026-12-03 08:40:00', 0),
(6, '周浩然', 'zhouhr@test.com','$2a$10$O6QO3g0RYDXZtpDESsEHF.guJ6mqmnYdQQsSPPaSWVYrlp8tekMtC', NULL, NULL, 1, 0, '2026-12-03 15:30:00', '2026-12-03 15:30:00', 0)
ON DUPLICATE KEY UPDATE
  email=VALUES(email), password=VALUES(password), status=VALUES(status), role=VALUES(role);

-- ---------- 分类 ----------
INSERT INTO categories (id, name, description, parent_id, icon, sort_order, status, created_time, updated_time) VALUES
(1, 'books',      '教材书籍',   NULL, NULL, 1, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
(2, 'electronics','电子产品',   NULL, NULL, 2, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
(3, 'transport',  '出行工具',   NULL, NULL, 3, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
(4, 'gaming',     '游戏数码',   NULL, NULL, 4, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
(5, 'clothing',   '服饰穿搭',   NULL, NULL, 5, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
(6, 'living',     '生活用品',   NULL, NULL, 6, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
(7, 'other',      '其他',       NULL, NULL, 7, 1, '2026-12-01 09:00:00', '2026-12-01 09:00:00')
ON DUPLICATE KEY UPDATE description=VALUES(description), sort_order=VALUES(sort_order), status=VALUES(status);

-- ---------- 商品 ----------
INSERT INTO products (id, user_id, title, description, price, original_price, category, `condition`, images, view_count, status, created_time, updated_time, sold_time) VALUES
(1, 5, '九成新《数据结构》教材', '同济版，笔记较少，无缺页划线，考研自用转出', 15.00, 39.00, 'books',      '几乎全新',       NULL, 132, 0, '2026-12-10 10:00:00', '2026-12-10 10:00:00', NULL),
(2, 6, '碳素羽毛球拍', '碳素拍身，轻量好上手，附拍套，正常使用痕迹', 32.00, 68.00, 'other',      '轻微使用痕迹',   NULL,  88, 0, '2026-12-11 14:00:00', '2026-12-11 14:00:00', NULL),
(3, 4, '24 寸显示器 1080P 75Hz', '宿舍桌面屏，接口完好，无坏点，随箱电源线', 420.00, 899.00, 'electronics','轻微使用痕迹',   NULL, 210, 0, '2026-12-12 09:30:00', '2026-12-12 09:30:00', NULL),
(4, 3, '考研英语单词书（2026 版）', '已划重点，内容完整，配套册子齐全', 18.00, 45.00, 'books',      '几乎全新',       NULL, 156, 1, '2026-12-08 16:00:00', '2026-12-19 10:20:00', '2026-12-19 10:20:00'),
(5, 5, '铝合金笔记本支架（可升降）', '垫高散热，折叠便携，承重稳', 35.00, 59.00, 'living',     '全新',           NULL,  64, 0, '2026-12-13 11:00:00', '2026-12-13 11:00:00', NULL),
(6, 4, '机械键盘 87 键（青轴）', '青轴手感清脆，键帽无打油，线可拆卸', 150.00, 329.00, 'gaming',     '轻微使用痕迹',   NULL, 178, 1, '2026-12-09 13:00:00', '2026-12-21 15:40:00', '2026-12-21 15:40:00'),
(7, 6, 'LED 护眼台灯（三档调光）', '宿舍床头灯，触控调光，白光暖光可调', 29.00, 55.00, 'living',     '几乎全新',       NULL,  45, 0, '2026-12-14 19:00:00', '2026-12-14 19:00:00', NULL),
(8, 3, '便携蓝牙音箱（防水款）', '户外骑行随身听，续航约 8 小时，连接稳定', 45.00, 99.00, 'electronics','轻微使用痕迹',   NULL,  73, 0, '2026-12-15 12:00:00', '2026-12-15 12:00:00', NULL),
(9, 4, '电动滑板车（校园代步）', '日常通勤代步，电池续航正常，刹车灵敏，外观有划痕', 320.00, 1299.00, 'transport', '明显使用痕迹',   NULL, 190, 0, '2026-12-16 08:20:00', '2026-12-16 08:20:00', NULL),
(10, 5, '哑铃一对 5kg（塑圈防滑）', '家用力量训练，一对共 10kg，握杆有使用磨损', 40.00, 89.00, 'other',      '有磨损',         NULL,  38, 0, '2026-12-17 17:00:00', '2026-12-17 17:00:00', NULL)
ON DUPLICATE KEY UPDATE
  user_id=VALUES(user_id), title=VALUES(title), description=VALUES(description), price=VALUES(price),
  original_price=VALUES(original_price), category=VALUES(category), `condition`=VALUES(`condition`),
  view_count=VALUES(view_count), status=VALUES(status), sold_time=VALUES(sold_time);

-- ---------- 订单（近 7 天：2026-12-19 ~ 2026-12-25）----------
INSERT INTO orders (id, order_no, buyer_id, seller_id, product_id, price, status, payment_method, transaction_id, created_time, updated_time, paid_time, completed_time) VALUES
(1, 'ORD20261219001', 2, 3, 4,  18.00, 1, 'balance', 'TXN1001', '2026-12-19 10:20:00', '2026-12-19 10:20:00', '2026-12-19 10:20:00', '2026-12-19 10:20:00'),
(2, 'ORD20261221002', 2, 4, 6, 150.00, 1, 'balance', 'TXN1002', '2026-12-21 15:40:00', '2026-12-21 15:40:00', '2026-12-21 15:40:00', '2026-12-21 15:40:00'),
(3, 'ORD20261223003', 6, 4, 9, 320.00, 0, NULL,      NULL,      '2026-12-23 09:10:00', '2026-12-23 09:10:00', NULL, NULL),
(4, 'ORD20261224004', 3, 5, 5,  35.00, 0, NULL,      NULL,      '2026-12-24 18:05:00', '2026-12-24 18:05:00', NULL, NULL),
(5, 'ORD20261220005', 2, 6, 2,  32.00, 4, NULL,      NULL,      '2026-12-20 13:30:00', '2026-12-20 13:30:00', NULL, NULL),
(6, 'ORD20261225006', 5, 3, 8,  45.00, 0, NULL,      NULL,      '2026-12-25 08:50:00', '2026-12-25 08:50:00', NULL, NULL)
ON DUPLICATE KEY UPDATE
  buyer_id=VALUES(buyer_id), seller_id=VALUES(seller_id), product_id=VALUES(product_id), price=VALUES(price),
  status=VALUES(status), created_time=VALUES(created_time), completed_time=VALUES(completed_time);

-- ---------- 收藏 ----------
INSERT INTO favorites (id, user_id, product_id, created_time) VALUES
(1, 2, 1, '2026-12-18 20:00:00'),
(2, 2, 3, '2026-12-18 20:05:00'),
(3, 3, 7, '2026-12-19 11:00:00'),
(4, 6, 9, '2026-12-23 09:15:00')
ON DUPLICATE KEY UPDATE created_time=VALUES(created_time);

-- ---------- 消息 ----------
INSERT INTO messages (id, sender_id, receiver_id, product_id, content, is_read, created_time) VALUES
(1, 2, 3, 1, '请问这本习题集还在吗？明天中午可以在图书馆门口交易吗？', 0, '2026-12-24 12:10:00'),
(2, 3, 2, 1, '在的，明天中午图书馆门口见，到了发消息就行。',             1, '2026-12-24 12:40:00'),
(3, 4, 2, 3, '显示器接口是 HDMI 还是 DP？支持壁挂吗？',                 0, '2026-12-25 09:05:00'),
(4, 5, 6, 5, '收纳支架尺寸大概是多少，能放进宿舍衣柜吗？',               1, '2026-12-23 16:20:00')
ON DUPLICATE KEY UPDATE content=VALUES(content), is_read=VALUES(is_read), created_time=VALUES(created_time);
