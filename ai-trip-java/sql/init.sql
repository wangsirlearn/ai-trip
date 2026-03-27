-- AI旅行平台 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS trip DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE trip;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `role` TINYINT DEFAULT 0 COMMENT '角色: 0普通用户 1商家 2管理员',
    `vip_level` TINYINT DEFAULT 0 COMMENT 'VIP等级: 0普通用户 1铜牌 2银牌 3金牌 4钻石',
    `vip_expire_time` DATETIME DEFAULT NULL COMMENT 'VIP过期时间',
    `points` INT DEFAULT 0 COMMENT '积分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入测试数据 - 添加VIP用户
INSERT INTO `user` (`username`, `password`, `phone`, `role`, `vip_level`) VALUES 
('vip_bronze', '123456', '13800000003', 0, 1),
('vip_silver', '123456', '13800000004', 0, 2),
('vip_gold', '123456', '13800000005', 0, 3),
('vip_diamond', '123456', '13800000006', 0, 4);

-- 酒店表
CREATE TABLE IF NOT EXISTS `hotel` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '酒店名称',
    `address` VARCHAR(255) NOT NULL COMMENT '地址',
    `city` VARCHAR(50) NOT NULL COMMENT '城市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区域',
    `latitude` DECIMAL(10,7) DEFAULT NULL COMMENT '纬度',
    `longitude` DECIMAL(10,7) DEFAULT NULL COMMENT '经度',
    `star` TINYINT DEFAULT 3 COMMENT '星级 1-5',
    `rating` DECIMAL(3,1) DEFAULT 5.0 COMMENT '评分',
    `facilities` JSON COMMENT '设施 早餐/停车/WiFi',
    `images` JSON COMMENT '图片列表',
    `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0下架 1上架',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_city` (`city`),
    KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='酒店表';

-- 房型表
CREATE TABLE IF NOT EXISTS `room` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `hotel_id` BIGINT NOT NULL COMMENT '酒店ID',
    `name` VARCHAR(50) NOT NULL COMMENT '房型名称',
    `area` INT DEFAULT NULL COMMENT '面积 ㎡',
    `bed_type` VARCHAR(20) DEFAULT NULL COMMENT '床型',
    `max_occupancy` INT DEFAULT 2 COMMENT '最大入住人数',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `inventory` INT DEFAULT 0 COMMENT '库存',
    `images` JSON COMMENT '图片列表',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_hotel_id` (`hotel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房型表';

-- 景点表
CREATE TABLE IF NOT EXISTS `scenic` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '景点名称',
    `city` VARCHAR(50) NOT NULL COMMENT '城市',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `level` VARCHAR(20) DEFAULT NULL COMMENT '级别 5A/4A/3A',
    `description` TEXT COMMENT '简介',
    `opening_hours` VARCHAR(100) DEFAULT NULL COMMENT '开放时间',
    `rating` DECIMAL(3,1) DEFAULT 5.0 COMMENT '评分',
    `images` JSON COMMENT '图片列表',
    `ticket_price` DECIMAL(10,2) DEFAULT 0 COMMENT '门票价格',
    `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0下架 1上架',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_city` (`city`),
    KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '类型 1酒店 2景点',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `target_name` VARCHAR(100) NOT NULL COMMENT '目标名称',
    `check_in_date` DATE NOT NULL COMMENT '入住/游玩日期',
    `nights` INT DEFAULT 1 COMMENT '入住晚数',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0待支付 1已支付 2已使用 3已取消 4退款',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `session_id` VARCHAR(32) NOT NULL COMMENT '会话ID',
    `messages` JSON COMMENT '消息历史',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0活跃 1结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '类型 1酒店 2景点',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`user_id`, `type`, `target_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 插入测试数据
INSERT INTO `user` (`username`, `password`, `phone`, `role`) VALUES 
('admin', 'admin', '13800000000', 2),
('merchant', 'merchant', '13800000001', 1),
('test', 'test', '13800000002', 0);

INSERT INTO `hotel` (`name`, `address`, `city`, `star`, `rating`, `facilities`, `merchant_id`) VALUES
('上海外滩酒店', '中山东一路100号', '上海', 5, 4.8, '["早餐","停车","WiFi","健身房"]', 2),
('上海静安香格里拉', '延安中路1218号', '上海', 5, 4.9, '["早餐","停车","WiFi","游泳池"]', 2),
('杭州西湖四季', '西湖区灵隐路5号', '杭州', 5, 4.7, '["早餐","停车","WiFi"]', 2);

INSERT INTO `room` (`hotel_id`, `name`, `area`, `bed_type`, `max_occupancy`, `price`, `inventory`) VALUES
(1, '豪华大床房', 45, '大床', 2, 888.00, 10),
(1, '行政套房', 80, '大床', 2, 1688.00, 5),
(2, '高级双床房', 40, '双床', 2, 698.00, 15);

INSERT INTO `scenic` (`name`, `city`, `level`, `description`, `opening_hours`, `rating`, `ticket_price`, `merchant_id`) VALUES
('上海迪士尼乐园', '上海', '5A', '中国大陆第一个迪士尼主题乐园', '08:30-20:30', 4.7, 475.00, 2),
('东方明珠广播电视塔', '上海', '5A', '上海地标性建筑', '08:00-21:30', 4.5, 199.00, 2),
('西湖', '杭州', '5A', '世界文化遗产', '全天开放', 4.8, 0.00, 2);

-- 景点秒杀表
CREATE TABLE IF NOT EXISTS `scenic_flash_sale` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `scenic_id` BIGINT NOT NULL COMMENT '景点ID',
    `scenic_name` VARCHAR(100) NOT NULL COMMENT '景点名称',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
    `sale_price` DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
    `total_inventory` INT NOT NULL COMMENT '总库存',
    `remaining_inventory` INT NOT NULL COMMENT '剩余库存',
    `vip_only` TINYINT DEFAULT 0 COMMENT '是否VIP专享 0否 1是',
    `vip_min_level` TINYINT DEFAULT 0 COMMENT 'VIP最低等级要求',
    `vip_inventory` INT DEFAULT 0 COMMENT 'VIP专享库存',
    `vip_remaining_inventory` INT DEFAULT 0 COMMENT 'VIP剩余库存',
    `limit_per_user` INT DEFAULT 1 COMMENT '每人限购数量',
    `vip_limit_per_user` INT DEFAULT 3 COMMENT 'VIP限购数量',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0未开始 1进行中 2已结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_scenic_id` (`scenic_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点秒杀表';

-- 秒杀订单表
CREATE TABLE IF NOT EXISTS `flash_sale_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `flash_sale_id` BIGINT NOT NULL COMMENT '秒杀活动ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_vip_level` TINYINT DEFAULT 0 COMMENT '购买时VIP等级',
    `scenic_id` BIGINT NOT NULL COMMENT '景点ID',
    `scenic_name` VARCHAR(100) NOT NULL COMMENT '景点名称',
    `quantity` INT NOT NULL COMMENT '购买数量',
    `price` DECIMAL(10,2) NOT NULL COMMENT '购买价格',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0待支付 1已支付 2已取消 3已退款',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_flash` (`user_id`, `flash_sale_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单表';

-- 插入测试数据 - 景点秒杀
INSERT INTO `scenic_flash_sale` (`scenic_id`, `scenic_name`, `city`, `original_price`, `sale_price`, `total_inventory`, `remaining_inventory`, `limit_per_user`, `start_time`, `end_time`, `status`) VALUES
(1, '上海迪士尼乐园', '上海', 475.00, 299.00, 100, 100, 2, '2026-05-01 10:00:00', '2026-05-03 22:00:00', 0),
(2, '东方明珠广播电视塔', '上海', 199.00, 99.00, 200, 200, 1, '2026-05-01 10:00:00', '2026-05-03 22:00:00', 0);