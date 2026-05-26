drop database if exists `auction_user`;
drop database if exists `auction_product`;
drop database if exists `auction_bid`;
drop database if exists `auction_order`;
drop database if exists `auction_notice`;



-- =================================================================================
-- 1. 用户中心数据库 (auction_user)
-- =================================================================================
CREATE DATABASE IF NOT EXISTS `auction_user` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `auction_user`;

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `email` VARCHAR(100) NOT NULL COMMENT '邮箱(登录账号)',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `balance` DECIMAL(12, 2) DEFAULT 0.00 COMMENT '账户余额',
    `role` TINYINT DEFAULT 0 COMMENT '角色: 0-普通用户, 1-管理员',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-正常, 1-锁定',
    `lock_time` DATETIME DEFAULT NULL COMMENT '锁定时间（用于强制退出登录校验）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB COMMENT='用户信息表';

CREATE TABLE IF NOT EXISTS `balance_flow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `change_amount` DECIMAL(12, 2) NOT NULL COMMENT '变动金额(正为增加,负为减少)',
    `balance_before` DECIMAL(12, 2) NOT NULL COMMENT '变动前余额',
    `balance_after` DECIMAL(12, 2) NOT NULL COMMENT '变动后余额',
    `scene` TINYINT NOT NULL COMMENT '场景: 0-充值, 1-系统扣减, 2-系统增加',
    `ref_id` BIGINT DEFAULT NULL COMMENT '关联业务ID(可选)',
    `ref_sn` VARCHAR(64) DEFAULT NULL COMMENT '关联业务编号(可选)',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_scene` (`scene`)
) ENGINE=InnoDB COMMENT='余额流水表';

-- 插入假数据 (密码为 123456 加密后的结果，加密方式: MD5('auction_litx' + 明文密码))
-- 123456加密后的结果为 1eae3bb0cdd0e336d5a7fb057d62553e
INSERT INTO `sys_user` (`email`, `password`, `nickname`, `avatar`, `balance`, `role`, `status`) VALUES
('admin@litx.cn', MD5(CONCAT('auction_litx', '123456')), '系统管理员', 'https://vip.123pan.cn/1843810803/20610808', 200000.00, 1, 0),
('x@litx.cn', MD5(CONCAT('auction_litx', '123456')), '拍卖新手', 'https://vip.123pan.cn/1843810803/20610808',20000.00, 0, 0),
('y@litx.cn', MD5(CONCAT('auction_litx', '123456')), '收藏家小王', 'https://vip.123pan.cn/1843810803/20610808',20000.00, 0, 0);

-- 余额流水记录：特斯拉 Model 3 竞拍过程
-- 系统管理员(id=1)：初始余额 200000.00
INSERT INTO `balance_flow` (`user_id`, `change_amount`, `balance_before`, `balance_after`, `scene`, `ref_id`, `remark`, `create_time`) VALUES
(1, -10000.00, 200000.00, 190000.00, 1, 1, '竞拍保证金冻结，商品：特斯拉 Model 3 2023款', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(1,  10000.00, 190000.00, 200000.00, 2, 4, '竞拍保证金退还（被超出），商品：特斯拉 Model 3 2023款', DATE_SUB(NOW(), INTERVAL 119 MINUTE));

-- 拍卖新手(id=2)：初始余额 200000.00，最终余额 20000.00
INSERT INTO `balance_flow` (`user_id`, `change_amount`, `balance_before`, `balance_after`, `scene`, `ref_id`, `remark`, `create_time`) VALUES
(2, -10000.00, 200000.00, 190000.00, 1, 4, '竞拍保证金冻结，商品：特斯拉 Model 3 2023款', DATE_SUB(NOW(), INTERVAL 125 MINUTE)),
(2, -170000.00, 190000.00, 20000.00, 1, 1, '支付订单尾款：ORD202605210001', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(2,  10000.00, 20000.00, 30000.00, 2, 3, '竞拍保证金退还，商品：特斯拉 Model 3 2023款', DATE_SUB(NOW(), INTERVAL 119 MINUTE));

-- 收货地址表
CREATE TABLE IF NOT EXISTS `user_address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(30) NOT NULL COMMENT '收货人手机号',
    `receiver_address` VARCHAR(255) NOT NULL COMMENT '收货详细地址',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址: 0-否, 1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='用户收货地址表';

INSERT INTO `user_address` (`user_id`, `receiver_name`, `receiver_phone`, `receiver_address`, `is_default`) VALUES
(1, '张管理员', '13900001111', '上海市 市辖区 浦东新区 张江高科技园区博云路2号', 1),
(2, '拍卖新手', '13800138000', '北京市 市辖区 朝阳区 建国路88号SOHO现代城A座1508', 1),
(2, '小李', '13900139000', '北京市 市辖区 东城区 中关村大街1号', 0),
(3, '收藏家小王', '13700137000', '广东省 广州市 天河区 天河路385号太古汇1座', 1);

-- 登录记录表
CREATE TABLE IF NOT EXISTS `login_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '登录IP地址',
    `device_info` VARCHAR(500) DEFAULT NULL COMMENT '设备信息(User-Agent)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB COMMENT='用户登录记录表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `username` VARCHAR(100) DEFAULT NULL COMMENT '用户名/昵称',
    `operation` VARCHAR(100) NOT NULL COMMENT '操作类型',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    `target_id` BIGINT DEFAULT NULL COMMENT '目标ID',
    `target_type` VARCHAR(50) DEFAULT NULL COMMENT '目标类型',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '操作IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_operation` (`operation`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB COMMENT='用户操作日志表';

-- 商品收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    `product_price` DECIMAL(12, 2) DEFAULT NULL COMMENT '商品当前价',
    `product_status` INT DEFAULT NULL COMMENT '商品状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='用户商品收藏表';

# INSERT INTO favorite (id, user_id, product_id, product_name, product_image, product_price, product_status) VALUES (1, 2, 3, '劳力士潜航者型手表', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/b273c660-04bb-4da1-b80f-bca06779298f.jpg', 50000.00, 0);
# INSERT INTO favorite (id, user_id, product_id, product_name, product_image, product_price, product_status) VALUES (2, 2, 2, '明代青花瓷碗', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/009d561f-70fb-4278-9a03-4f22a42a87cf.jpg', 1000.00, 1);

-- 浏览记录表
CREATE TABLE IF NOT EXISTS `browse_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    `product_price` DECIMAL(12, 2) DEFAULT NULL COMMENT '商品当前价',
    `product_status` INT DEFAULT NULL COMMENT '商品状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB COMMENT='用户浏览记录表';

INSERT INTO browse_history (id, user_id, product_id, product_name, product_image, product_price, product_status) VALUES (1, 2, 4, '特斯拉 Model 3 2023款', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/93bfe8ae-879b-4831-9ca5-cf0c5547eca9.jpg', 180000.00, 2);
INSERT INTO browse_history (id, user_id, product_id, product_name, product_image, product_price, product_status) VALUES (2, 2, 2, '明代青花瓷碗', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/009d561f-70fb-4278-9a03-4f22a42a87cf.jpg', 1000.00, 1);
INSERT INTO browse_history (id, user_id, product_id, product_name, product_image, product_price, product_status) VALUES (3, 2, 3, '劳力士潜航者型手表', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/b273c660-04bb-4da1-b80f-bca06779298f.jpg', 50000.00, 0);

-- =================================================================================
-- 2. 商品中心数据库 (auction_product)
-- =================================================================================
CREATE DATABASE IF NOT EXISTS `auction_product` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `auction_product`;

-- 商品分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='商品分类表';

-- 插入假数据
INSERT INTO `category` (`name`, `sort`) VALUES
('珠宝首饰', 1),
('古玩字画', 2),
('数码产品', 3),
('房产汽车', 4);

-- 拍卖商品表
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `description` TEXT COMMENT '商品描述',
    `images` TEXT COMMENT '商品图片(JSON数组或逗号分隔的OSS路径)',
    `start_price` DECIMAL(12, 2) NOT NULL COMMENT '起拍价',
    `current_price` DECIMAL(12, 2) NOT NULL COMMENT '当前最高价',
    `deposit` DECIMAL(12, 2) DEFAULT 0.00 COMMENT '保证金金额',
    `bid_increment` DECIMAL(12, 2) DEFAULT 0.00 COMMENT '加价幅度',
    `delay_seconds` INT DEFAULT 120 COMMENT '延迟周期(秒),竞拍结束前出价将延后结束时间',
    `start_time` DATETIME NOT NULL COMMENT '竞拍开始时间',
    `end_time` DATETIME NOT NULL COMMENT '竞拍结束时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待开始, 1-竞拍中, 2-已成交, 3-已流拍, 4-已下架',
    `bidder_count` INT DEFAULT 0 COMMENT '竞拍人数',
    `bid_count` INT DEFAULT 0 COMMENT '出价次数',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `favorite_count` INT DEFAULT 0 COMMENT '收藏数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB COMMENT='拍卖商品表';

-- 插入假数据
INSERT INTO `product` (`name`, `category_id`, `description`, `images`, `start_price`, `current_price`, `deposit`, `bid_increment`, `delay_seconds`, `start_time`, `end_time`, `status`) VALUES
('泡泡', 2, '超可爱的泡泡！', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/57f2e503-f8f2-447d-87de-1ddf4a0d3713.png,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/b992ac93-9523-4848-8c91-c91216f7950b.png,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/cc36837c-8373-40c1-a7ed-b05dde6d8589.png,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/11de73d4-99b3-4fc1-b843-56bf711d15d2.jpg', 1000.00, 1000.00, 200.00, 50.00, 120, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1),
('明代青花瓷碗', 2, '精美明代青花瓷，具有极高收藏价值。', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/009d561f-70fb-4278-9a03-4f22a42a87cf.jpg,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/43e55b82-2eff-465b-a61c-8f3659ebdf4c.jpg,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/2b76845e-807a-45c9-b6a0-57339f50bbbd.jpg,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/b104e6ec-b357-4498-bd62-b15bdde32bbf.jpg', 1000.00, 1000.00, 200.00, 100.00, 120, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1),
('劳力士潜航者型手表', 1, '经典黑水鬼，全套附件齐全。', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/b273c660-04bb-4da1-b80f-bca06779298f.jpg,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/c591ec98-82dc-4f44-b55d-e302212cc1d5.jpg', 50000.00, 50000.00, 5000.00, 500.00, 180, DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 6 HOUR), 0),
('特斯拉 Model 3 2023款', 4, '准新车，行驶里程仅1000公里。', 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/93bfe8ae-879b-4831-9ca5-cf0c5547eca9.jpg,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/15543863-e1bd-4525-b5de-8030281e0dec.jpg,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/538f24e5-2bef-416b-8dc7-467c7b612ed1.jpg,https://litx-auction.oss-cn-hangzhou.aliyuncs.com/53c6d09f-5e74-4fbc-8442-1c4c0e0cadb7.jpg', 150000.00, 180000.00, 10000.00, 1000.00, 300, DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 2),
('测试商品1', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 1280.00, 1280.00, 200.00, 50.00, 120, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), 1),
('测试商品2', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 3560.00, 3560.00, 500.00, 100.00, 180, DATE_ADD(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 6 HOUR), 0),
('测试商品3', 3, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 890.00, 890.00, 100.00, 20.00, 60, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 1 HOUR), 1),
('测试商品4', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 5200.00, 5200.00, 800.00, 200.00, 120, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 1 HOUR), 2),
('测试商品5', 4, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 12800.00, 12800.00, 2000.00, 500.00, 300, DATE_ADD(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 8 HOUR), 0),
('测试商品6', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 2450.00, 2450.00, 400.00, 80.00, 120, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1),
('测试商品7', 3, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 1560.00, 1560.00, 200.00, 60.00, 180, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 1 HOUR), 1),
('测试商品8', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 6800.00, 6800.00, 1000.00, 200.00, 120, DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 7 HOUR), 0),
('测试商品9', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 980.00, 980.00, 150.00, 30.00, 60, DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 3),
('测试商品10', 4, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 29800.00, 29800.00, 5000.00, 1000.00, 300, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 4 HOUR), 1),
('测试商品11', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 1890.00, 1890.00, 300.00, 50.00, 120, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1),
('测试商品12', 3, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 4320.00, 4320.00, 600.00, 150.00, 180, DATE_ADD(NOW(), INTERVAL 4 HOUR), DATE_ADD(NOW(), INTERVAL 10 HOUR), 0),
('测试商品13', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 760.00, 760.00, 100.00, 25.00, 60, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 1 HOUR), 1),
('测试商品14', 4, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 15800.00, 15800.00, 2500.00, 500.00, 300, DATE_ADD(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 5 HOUR), 0),
('测试商品15', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 3450.00, 3450.00, 500.00, 100.00, 120, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), 1),
('测试商品16', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 2150.00, 2150.00, 300.00, 80.00, 180, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 1 HOUR), 2),
('测试商品17', 3, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 9800.00, 9800.00, 1500.00, 300.00, 120, DATE_ADD(NOW(), INTERVAL 5 HOUR), DATE_ADD(NOW(), INTERVAL 12 HOUR), 0),
('测试商品18', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 860.00, 860.00, 120.00, 30.00, 60, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 1 HOUR), 1),
('测试商品19', 4, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 45600.00, 45600.00, 6000.00, 2000.00, 300, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1),
('测试商品20', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 1890.00, 1890.00, 300.00, 60.00, 120, DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 8 HOUR), 0),
('测试商品21', 3, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 640.00, 640.00, 80.00, 20.00, 60, DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 3 HOUR), 3),
('测试商品22', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 7800.00, 7800.00, 1200.00, 250.00, 180, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), 1),
('测试商品23', 4, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 22500.00, 22500.00, 3000.00, 800.00, 300, DATE_ADD(NOW(), INTERVAL 6 HOUR), DATE_ADD(NOW(), INTERVAL 14 HOUR), 0),
('测试商品24', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 1120.00, 1120.00, 180.00, 40.00, 120, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1),
('测试商品25', 3, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 5600.00, 5600.00, 800.00, 200.00, 180, DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 2),
('测试商品26', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 3280.00, 3280.00, 500.00, 100.00, 120, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1),
('测试商品27', 4, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 9600.00, 9600.00, 1500.00, 300.00, 300, DATE_ADD(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 6 HOUR), 0),
('测试商品28', 2, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 4500.00, 4500.00, 700.00, 150.00, 120, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 1 HOUR), 1),
('测试商品29', 3, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 2750.00, 2750.00, 400.00, 100.00, 180, DATE_ADD(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 9 HOUR), 0),
('测试商品30', 1, NULL, 'https://litx-auction.oss-cn-hangzhou.aliyuncs.com/20e6922d-6a2c-4ef7-b416-89793043e8a6.jpg', 15600.00, 15600.00, 2000.00, 500.00, 300, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1);

-- =================================================================================
-- 3. 竞拍中心数据库 (auction_bid)
-- =================================================================================
CREATE DATABASE IF NOT EXISTS `auction_bid` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `auction_bid`;

-- 竞拍出价记录表
CREATE TABLE IF NOT EXISTS `bid_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `bid_price` DECIMAL(12, 2) NOT NULL COMMENT '出价金额',
    `bid_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '出价时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_product` (`product_id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='竞拍出价记录表';

-- 插入假数据：特斯拉 Model 3 竞拍过程
-- 商品ID=4，保证金=10000.00，起拍价=150000.00，最终成交价=180000.00（拍卖新手胜出）
INSERT INTO `bid_record` (`product_id`, `user_id`, `bid_price`, `bid_time`) VALUES
(4, 1, 155000.00, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(4, 2, 160000.00, DATE_SUB(NOW(), INTERVAL 150 MINUTE)),
(4, 1, 170000.00, DATE_SUB(NOW(), INTERVAL 135 MINUTE)),
(4, 2, 180000.00, DATE_SUB(NOW(), INTERVAL 125 MINUTE));

-- =================================================================================
-- 4. 订单中心数据库 (auction_order)
-- =================================================================================
CREATE DATABASE IF NOT EXISTS `auction_order` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `auction_order`;

-- 订单表
CREATE TABLE IF NOT EXISTS `auction_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_sn` VARCHAR(64) NOT NULL COMMENT '订单编号',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `pay_amount` DECIMAL(12, 2) NOT NULL COMMENT '支付金额',
    `deposit_amount` DECIMAL(12, 2) DEFAULT 0.00 COMMENT '保证金金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待支付, 1-已支付, 2-已发货, 3-已完成, 4-已关闭',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(30) DEFAULT NULL COMMENT '收货人手机号',
    `receiver_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
    `carrier` VARCHAR(50) DEFAULT NULL COMMENT '快递公司',
    `tracking_no` VARCHAR(64) DEFAULT NULL COMMENT '快递单号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_sn` (`order_sn`),
    KEY `idx_buyer` (`buyer_id`)
) ENGINE=InnoDB COMMENT='竞拍订单表';

-- 插入假数据：特斯拉 Model 3 竞拍成交订单（拍卖新手胜出）
INSERT INTO `auction_order` (`order_sn`, `product_id`, `buyer_id`, `pay_amount`, `deposit_amount`, `status`, `pay_time`, `ship_time`, `receiver_name`, `receiver_phone`, `receiver_address`, `carrier`, `tracking_no`, `create_time`) VALUES
('ORD202605210001', 4, 2, 180000.00, 10000.00, 2, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 1 HOUR), '拍卖新手', '13800138000', '北京市朝阳区建国路88号SOHO现代城A座1508', '顺丰速运', 'SF1234567890', DATE_SUB(NOW(), INTERVAL 2 HOUR));

-- =================================================================================
-- 5. 通知服务数据库 (auction_notice)
-- =================================================================================
CREATE DATABASE IF NOT EXISTS `auction_notice` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `auction_notice`;

-- 通知记录表
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(100) NOT NULL COMMENT '通知标题',
    `content` TEXT NOT NULL COMMENT '通知内容',
    `type` TINYINT DEFAULT 0 COMMENT '类型: 0-系统通知, 1-竞拍成功, 2-保证金退还',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='通知记录表';

-- 插入假数据
INSERT INTO `notification` (`user_id`, `title`, `content`, `type`, `is_read`) VALUES
(1, '系统欢迎通知', '欢迎来到网上在线拍卖系统，祝您竞拍愉快！', 0, 0),
(2, '系统欢迎通知', '欢迎来到网上在线拍卖系统，祝您竞拍愉快！', 0, 0),
(3, '系统欢迎通知', '欢迎来到网上在线拍卖系统，祝您竞拍愉快！', 0, 0);
