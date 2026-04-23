-- 创建数据库
CREATE DATABASE IF NOT EXISTS lost_found DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE lost_found;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(20) DEFAULT NULL COMMENT '身份证号',
    `role` TINYINT DEFAULT 0 COMMENT '角色：0普通用户，1管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用，1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用，1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品分类表';

-- 失物信息表
DROP TABLE IF EXISTS `lost_item`;
CREATE TABLE `lost_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '失物ID',
    `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `item_name` VARCHAR(100) NOT NULL COMMENT '物品名称',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `lost_time` DATETIME DEFAULT NULL COMMENT '丢失时间',
    `lost_location` VARCHAR(200) DEFAULT NULL COMMENT '丢失地点',
    `description` TEXT COMMENT '物品描述',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '图片地址，逗号分隔',
    `contact_info` VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
    `hide_contact` TINYINT DEFAULT 0 COMMENT '是否隐藏联系方式：0否，1是',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0待审核，1已发布，2已找回',
    `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0待审核，1通过，2驳回',
    `audit_reason` VARCHAR(255) DEFAULT NULL COMMENT '审核原因',
    `audit_by` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `like_count` INT DEFAULT 0 COMMENT '点赞次数',
    `collect_count` INT DEFAULT 0 COMMENT '收藏次数',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0否，1是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_audit_status` (`audit_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物信息表';

-- 招领信息表
DROP TABLE IF EXISTS `found_item`;
CREATE TABLE `found_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '招领ID',
    `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `item_name` VARCHAR(100) NOT NULL COMMENT '物品名称',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `found_time` DATETIME DEFAULT NULL COMMENT '拾获时间',
    `found_location` VARCHAR(200) DEFAULT NULL COMMENT '拾获地点',
    `description` TEXT COMMENT '物品描述',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '图片地址，逗号分隔',
    `contact_info` VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
    `hide_contact` TINYINT DEFAULT 0 COMMENT '是否隐藏联系方式：0否，1是',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0待审核，1已发布，2已认领',
    `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0待审核，1通过，2驳回',
    `audit_reason` VARCHAR(255) DEFAULT NULL COMMENT '审核原因',
    `audit_by` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `like_count` INT DEFAULT 0 COMMENT '点赞次数',
    `collect_count` INT DEFAULT 0 COMMENT '收藏次数',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0否，1是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_audit_status` (`audit_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招领信息表';

-- 公告表
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0否，1是',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0草稿，1发布',
    `publish_by` BIGINT DEFAULT NULL COMMENT '发布人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`),
    KEY `idx_publish_by` (`publish_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 消息表
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `from_user_id` BIGINT DEFAULT NULL COMMENT '发送者ID',
    `to_user_id` BIGINT NOT NULL COMMENT '接收者ID',
    `title` VARCHAR(100) DEFAULT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `type` TINYINT DEFAULT 0 COMMENT '类型：0系统通知，1审核通知，2私信',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0否，1是',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID',
    `related_type` TINYINT DEFAULT NULL COMMENT '关联类型：1失物，2招领',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`),
    KEY `idx_to_user_id` (`to_user_id`),
    KEY `idx_from_user_id` (`from_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 收藏表
DROP TABLE IF EXISTS `collection`;
CREATE TABLE `collection` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `item_type` TINYINT NOT NULL COMMENT '物品类型：1失物，2招领',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_item` (`user_id`, `item_id`, `item_type`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 举报表
DROP TABLE IF EXISTS `report`;
CREATE TABLE `report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '举报ID',
    `user_id` BIGINT NOT NULL COMMENT '举报人ID',
    `item_id` BIGINT NOT NULL COMMENT '被举报物品ID',
    `item_type` TINYINT NOT NULL COMMENT '物品类型：1失物，2招领',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '举报原因',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0待处理，1已处理',
    `handle_by` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handle_result` VARCHAR(500) DEFAULT NULL COMMENT '处理结果',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0否，1是',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_item_id` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表';

-- 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `operation` VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    `params` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0失败，1成功',
    `error_msg` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    `duration` BIGINT DEFAULT NULL COMMENT '执行时长(ms)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 插入管理员数据（密码为123456，使用MD5加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`, `email`, `role`, `status`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800138000', 'admin@lostfound.com', 1, 1);

-- 插入普通用户测试数据（密码均为123456，使用MD5加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`, `email`, `avatar`, `real_name`, `role`, `status`) VALUES
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13800138001', 'zhangsan@qq.com', '/upload/avatar/user1.jpg', '张三', 0, 1),
('lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13800138002', 'lisi@qq.com', '/upload/avatar/user2.jpg', '李四', 0, 1),
('wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', '13800138003', 'wangwu@qq.com', '/upload/avatar/user3.jpg', '王五', 0, 1),
('zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '13800138004', 'zhaoliu@qq.com', '/upload/avatar/user4.jpg', '赵六', 0, 1),
('sunqi', 'e10adc3949ba59abbe56e057f20f883e', '孙七', '13800138005', 'sunqi@qq.com', '/upload/avatar/user5.jpg', '孙七', 0, 1),
('zhouba', 'e10adc3949ba59abbe56e057f20f883e', '周八', '13800138006', 'zhouba@qq.com', '/upload/avatar/user6.jpg', '周八', 0, 1),
('wujiu', 'e10adc3949ba59abbe56e057f20f883e', '吴九', '13800138007', 'wujiu@qq.com', '/upload/avatar/user7.jpg', '吴九', 0, 1),
('zhengshi', 'e10adc3949ba59abbe56e057f20f883e', '郑十', '13800138008', 'zhengshi@qq.com', '/upload/avatar/user8.jpg', '郑十', 0, 1),
('xiaoming', 'e10adc3949ba59abbe56e057f20f883e', '小明', '13800138009', 'xiaoming@qq.com', '/upload/avatar/user9.jpg', '小明', 0, 1),
('xiaohong', 'e10adc3949ba59abbe56e057f20f883e', '小红', '13800138010', 'xiaohong@qq.com', '/upload/avatar/user10.jpg', '小红', 0, 1),
('xiaohua', 'e10adc3949ba59abbe56e057f20f883e', '小花', '13800138011', 'xiaohua@qq.com', '/upload/avatar/user11.jpg', '小花', 0, 1),
('xiaoli', 'e10adc3949ba59abbe56e057f20f883e', '小李', '13800138012', 'xiaoli@qq.com', '/upload/avatar/user12.jpg', '小李', 0, 1),
('xiaogang', 'e10adc3949ba59abbe56e057f20f883e', '小刚', '13800138013', 'xiaogang@qq.com', '/upload/avatar/user13.jpg', '小刚', 0, 1),
('xiaofang', 'e10adc3949ba59abbe56e057f20f883e', '小芳', '13800138014', 'xiaofang@qq.com', '/upload/avatar/user14.jpg', '小芳', 0, 1),
('xiaojun', 'e10adc3949ba59abbe56e057f20f883e', '小军', '13800138015', 'xiaojun@qq.com', '/upload/avatar/user15.jpg', '小军', 0, 1);

-- 插入分类数据
INSERT INTO `category` (`name`, `icon`, `sort`, `status`) VALUES
('证件', 'id-card', 1, 1),
('电子产品', 'phone', 2, 1),
('钥匙', 'key', 3, 1),
('钱包', 'wallet', 4, 1),
('背包', 'bag', 5, 1),
('衣物', 'clothes', 6, 1),
('书籍', 'book', 7, 1),
('饰品', 'jewelry', 8, 1),
('文具', 'pen', 9, 1),
('其他', 'other', 10, 1);

-- 插入失物信息测试数据
INSERT INTO `lost_item` (`user_id`, `title`, `item_name`, `category_id`, `lost_time`, `lost_location`, `description`, `images`, `contact_info`, `hide_contact`, `status`, `audit_status`, `view_count`, `like_count`, `collect_count`, `is_top`, `create_time`) VALUES
(2, '丢失身份证一张', '身份证', 1, '2024-01-15 10:30:00', '学校图书馆一楼', '在图书馆一楼自习室丢失身份证一张，姓名为张三，如有拾获请联系我，万分感谢！', '/upload/lost/idcard1.jpg,/upload/lost/idcard2.jpg', '13800138001', 0, 1, 1, 156, 23, 12, 1, '2024-01-15 11:00:00'),
(3, '丢失黑色钱包', '钱包', 4, '2024-01-16 14:20:00', '学生食堂二楼', '黑色皮质钱包一个，内有身份证、银行卡和现金若干，钱包上有小熊挂饰', '/upload/lost/wallet1.jpg', '13800138002', 1, 1, 1, 89, 15, 8, 0, '2024-01-16 15:00:00'),
(4, '丢失苹果手机', 'iPhone 14', 2, '2024-01-17 09:00:00', '操场跑道附近', 'iPhone 14 Pro Max，深空黑色，屏幕有裂纹，手机壳为蓝色硅胶壳', '/upload/lost/phone1.jpg', '13800138003', 0, 1, 1, 234, 45, 32, 1, '2024-01-17 10:00:00'),
(5, '丢失宿舍钥匙', '钥匙', 3, '2024-01-18 16:45:00', '教学楼A栋三楼', '一串钥匙，共3把，钥匙扣是一个小熊玩偶', '/upload/lost/key1.jpg', '13800138004', 0, 1, 1, 67, 8, 5, 0, '2024-01-18 17:30:00'),
(6, '丢失黑色双肩包', '双肩包', 5, '2024-01-19 11:30:00', '篮球场', '黑色耐克双肩包，内有笔记本电脑、课本和充电器', '/upload/lost/bag1.jpg', '13800138005', 0, 1, 1, 145, 28, 18, 0, '2024-01-19 12:00:00'),
(7, '丢失学生证', '学生证', 1, '2024-01-20 08:15:00', '校门口公交站', '学生证一张，姓名为孙七，照片处有轻微划痕', '/upload/lost/studentcard1.jpg', '13800138005', 0, 1, 1, 78, 12, 6, 0, '2024-01-20 09:00:00'),
(8, '丢失蓝牙耳机', 'AirPods', 2, '2024-01-21 13:00:00', '图书馆三楼阅览室', '苹果AirPods Pro，白色充电盒，外壳有轻微磨损', '/upload/lost/airpods1.jpg', '13800138006', 0, 1, 1, 189, 35, 24, 1, '2024-01-21 14:00:00'),
(9, '丢失银行卡', '银行卡', 1, '2024-01-22 15:30:00', '超市收银台', '建设银行储蓄卡一张，卡号后四位为8899', '/upload/lost/bankcard1.jpg', '13800138007', 1, 1, 1, 56, 7, 3, 0, '2024-01-22 16:00:00'),
(10, '丢失眼镜', '近视眼镜', 10, '2024-01-23 10:00:00', '实验室二楼', '黑框近视眼镜，度数约400度，镜片有防蓝光涂层', '/upload/lost/glasses1.jpg', '13800138008', 0, 1, 1, 43, 5, 2, 0, '2024-01-23 11:00:00'),
(11, '丢失运动水杯', '水杯', 10, '2024-01-24 17:20:00', '体育馆', '蓝色保温水杯，杯身有划痕，杯盖为黑色', '/upload/lost/cup1.jpg', '13800138009', 0, 1, 1, 34, 4, 1, 0, '2024-01-24 18:00:00'),
(2, '丢失U盘', 'U盘', 2, '2024-01-25 09:45:00', '机房三楼', '金士顿32GB银色U盘，内有重要学习资料', '/upload/lost/usb1.jpg', '13800138001', 0, 1, 1, 98, 16, 9, 0, '2024-01-25 10:30:00'),
(3, '丢失手表', '手表', 8, '2024-01-26 14:10:00', '游泳馆', '卡西欧电子表，黑色表带，表盘有轻微划痕', '/upload/lost/watch1.jpg', '13800138002', 0, 1, 1, 112, 22, 15, 0, '2024-01-26 15:00:00'),
(4, '丢失课本', '高等数学', 7, '2024-01-27 11:00:00', '自习室', '高等数学上册，封面有笔记标记，书角有折痕', '/upload/lost/book1.jpg', '13800138003', 0, 1, 1, 45, 6, 3, 0, '2024-01-27 12:00:00'),
(5, '丢失雨伞', '雨伞', 10, '2024-01-28 16:30:00', '教学楼门口', '透明折叠伞，手柄处有蓝色装饰', '/upload/lost/umbrella1.jpg', '13800138004', 0, 1, 1, 28, 3, 1, 0, '2024-01-28 17:00:00'),
(6, '丢失充电宝', '充电宝', 2, '2024-01-29 10:15:00', '咖啡厅', '小米20000mAh充电宝，白色外壳，有轻微划痕', '/upload/lost/powerbank1.jpg', '13800138005', 0, 1, 1, 76, 11, 7, 0, '2024-01-29 11:00:00'),
(7, '丢失外套', '羽绒服', 6, '2024-01-30 08:30:00', '宿舍楼下', '黑色羽绒服，左袖口有白色污渍，内衬为红色', '/upload/lost/coat1.jpg', '13800138005', 0, 1, 1, 89, 14, 8, 0, '2024-01-30 09:00:00'),
(8, '丢失耳机', '有线耳机', 2, '2024-01-31 13:45:00', '校车上', '华为有线耳机，白色，线长约1.2米', '/upload/lost/earphone1.jpg', '13800138006', 0, 1, 1, 52, 8, 4, 0, '2024-01-31 14:30:00'),
(9, '丢失笔袋', '笔袋', 9, '2024-02-01 15:00:00', '教室B201', '蓝色帆布笔袋，内有钢笔、圆珠笔若干', '/upload/lost/pencilcase1.jpg', '13800138007', 0, 1, 1, 23, 2, 1, 0, '2024-02-01 16:00:00'),
(10, '丢失项链', '银项链', 8, '2024-02-02 11:20:00', '舞蹈房', '细银项链，吊坠为心形，链长约45cm', '/upload/lost/necklace1.jpg', '13800138008', 1, 1, 1, 167, 32, 28, 1, '2024-02-02 12:00:00'),
(11, '丢失驾驶证', '驾驶证', 1, '2024-02-03 09:30:00', '停车场', '驾驶证一本，姓名为小明，照片处有保护膜', '/upload/lost/license1.jpg', '13800138009', 0, 1, 1, 64, 9, 5, 0, '2024-02-03 10:00:00');

-- 插入招领信息测试数据
INSERT INTO `found_item` (`user_id`, `title`, `item_name`, `category_id`, `found_time`, `found_location`, `description`, `images`, `contact_info`, `hide_contact`, `status`, `audit_status`, `view_count`, `like_count`, `collect_count`, `is_top`, `create_time`) VALUES
(2, '拾到身份证一张', '身份证', 1, '2024-01-15 11:00:00', '图书馆一楼大厅', '在图书馆一楼大厅拾到身份证一张，姓名为李某某，请失主联系认领', '/upload/found/idcard1.jpg', '13800138001', 0, 1, 1, 178, 28, 15, 1, '2024-01-15 12:00:00'),
(3, '拾到黑色钱包', '钱包', 4, '2024-01-16 15:00:00', '食堂门口', '在食堂门口拾到黑色钱包一个，内有现金若干，请失主带证件认领', '/upload/found/wallet1.jpg', '13800138002', 1, 1, 1, 123, 19, 11, 0, '2024-01-16 16:00:00'),
(4, '拾到华为手机', '华为手机', 2, '2024-01-17 10:30:00', '操场看台', '在操场看台拾到华为手机一部，黑色，有透明手机壳', '/upload/found/huawei1.jpg', '13800138003', 0, 1, 1, 256, 52, 38, 1, '2024-01-17 11:00:00'),
(5, '拾到钥匙一串', '钥匙', 3, '2024-01-18 17:00:00', '教学楼B栋', '在教学楼B栋拾到钥匙一串，共4把，有蓝色钥匙扣', '/upload/found/key1.jpg', '13800138004', 0, 1, 1, 89, 12, 6, 0, '2024-01-18 18:00:00'),
(6, '拾到蓝色背包', '背包', 5, '2024-01-19 12:00:00', '足球场', '在足球场拾到蓝色背包一个，内有课本和文具', '/upload/found/bag1.jpg', '13800138005', 0, 1, 1, 134, 24, 16, 0, '2024-01-19 13:00:00'),
(7, '拾到校园卡', '校园卡', 1, '2024-01-20 09:00:00', '超市门口', '在超市门口拾到校园卡一张，卡号为2024XXXX', '/upload/found/card1.jpg', '13800138005', 0, 1, 1, 67, 9, 4, 0, '2024-01-20 10:00:00'),
(8, '拾到蓝牙耳机', '蓝牙耳机', 2, '2024-01-21 14:00:00', '图书馆二楼', '在图书馆二楼拾到蓝牙耳机一只，白色，品牌不明', '/upload/found/earphone1.jpg', '13800138006', 0, 1, 1, 198, 38, 26, 1, '2024-01-21 15:00:00'),
(9, '拾到水杯', '保温杯', 10, '2024-01-22 16:00:00', '体育馆门口', '在体育馆门口拾到保温杯一个，不锈钢材质，杯身有贴纸', '/upload/found/cup1.jpg', '13800138007', 0, 1, 1, 45, 6, 2, 0, '2024-01-22 17:00:00'),
(10, '拾到眼镜', '眼镜', 10, '2024-01-23 11:30:00', '实验室一楼', '在实验室一楼拾到眼镜一副，金丝边框', '/upload/found/glasses1.jpg', '13800138008', 0, 1, 1, 56, 8, 3, 0, '2024-01-23 12:00:00'),
(11, '拾到雨伞', '雨伞', 10, '2024-01-24 17:00:00', '教学楼A栋', '在教学楼A栋拾到黑色折叠伞一把', '/upload/found/umbrella1.jpg', '13800138009', 0, 1, 1, 34, 4, 1, 0, '2024-01-24 18:00:00'),
(2, '拾到平板电脑', 'iPad', 2, '2024-01-25 10:00:00', '自习室', '在自习室拾到iPad一台，有蓝色保护壳，已交至保卫处', '/upload/found/ipad1.jpg', '13800138001', 0, 1, 1, 312, 68, 45, 1, '2024-01-25 11:00:00'),
(3, '拾到手链', '手链', 8, '2024-01-26 14:30:00', '花园', '在校园花园拾到银色手链一条，有星星吊坠', '/upload/found/bracelet1.jpg', '13800138002', 1, 1, 1, 145, 29, 22, 0, '2024-01-26 15:00:00'),
(4, '拾到课本', '英语教材', 7, '2024-01-27 09:00:00', '教室C301', '在教室C301拾到英语教材一本，封面有姓名标注', '/upload/found/book1.jpg', '13800138003', 0, 1, 1, 38, 5, 2, 0, '2024-01-27 10:00:00'),
(5, '拾到充电器', '充电器', 2, '2024-01-28 15:30:00', '宿舍楼', '在宿舍楼拾到苹果充电器一个，白色数据线', '/upload/found/charger1.jpg', '13800138004', 0, 1, 1, 72, 10, 5, 0, '2024-01-28 16:00:00'),
(6, '拾到帽子', '棒球帽', 6, '2024-01-29 11:00:00', '篮球场', '在篮球场拾到黑色棒球帽一顶，有NY标志', '/upload/found/hat1.jpg', '13800138005', 0, 1, 1, 28, 3, 1, 0, '2024-01-29 12:00:00'),
(7, '拾到运动手环', '手环', 2, '2024-01-30 16:00:00', '健身房', '在健身房拾到小米手环一个，黑色表带', '/upload/found/band1.jpg', '13800138005', 0, 1, 1, 89, 14, 8, 0, '2024-01-30 17:00:00'),
(8, '拾到耳机盒', '耳机盒', 2, '2024-01-31 10:30:00', '咖啡厅', '在咖啡厅拾到白色耳机盒一个，内有耳机', '/upload/found/case1.jpg', '13800138006', 0, 1, 1, 156, 26, 17, 0, '2024-01-31 11:00:00'),
(9, '拾到笔记本', '笔记本', 9, '2024-02-01 14:00:00', '图书馆四楼', '在图书馆四楼拾到笔记本一本，封面为蓝色', '/upload/found/notebook1.jpg', '13800138007', 0, 1, 1, 23, 2, 1, 0, '2024-02-01 15:00:00'),
(10, '拾到戒指', '戒指', 8, '2024-02-02 09:30:00', '游泳池', '在游泳池更衣室拾到银色戒指一枚', '/upload/found/ring1.jpg', '13800138008', 1, 1, 1, 234, 48, 35, 1, '2024-02-02 10:00:00'),
(11, '拾到公交卡', '公交卡', 1, '2024-02-03 12:00:00', '校门口', '在校门口拾到公交卡一张，蓝色卡面', '/upload/found/buscard1.jpg', '13800138009', 0, 1, 1, 45, 6, 3, 0, '2024-02-03 13:00:00');

-- 插入公告数据
INSERT INTO `notice` (`title`, `content`, `is_top`, `status`, `publish_by`) VALUES
('欢迎使用工科院失物招领系统', '欢迎使用工科院失物招领系统！本系统旨在帮助大家快速发布和查找失物信息，请各位同学积极使用，共同维护校园秩序。如有问题请联系管理员。', 1, 1, 1),
('关于规范发布失物招领信息的通知', '为了提高失物招领效率，请各位同学在发布信息时注意以下几点：\n1. 标题简洁明了，包含物品名称\n2. 详细描述物品特征、丢失时间和地点\n3. 上传清晰的物品照片\n4. 留下有效的联系方式\n感谢大家的配合！', 1, 1, 1),
('系统升级公告', '系统将于本周六凌晨2:00-4:00进行升级维护，届时系统将暂停服务，请提前做好相关安排。', 0, 1, 1),
('失物招领小贴士', '发现物品丢失后，请第一时间到丢失地点寻找，同时在本系统发布失物信息。如果拾到他人遗失物品，请及时发布招领信息或交至学校保卫处。', 0, 1, 1),
('实名认证功能上线', '为了提高信息可信度，系统现已支持实名认证功能。完成实名认证的用户发布的信息将显示认证标识，提高信息可信度。', 0, 1, 1);

-- 插入消息数据
INSERT INTO `message` (`from_user_id`, `to_user_id`, `title`, `content`, `type`, `is_read`, `related_id`, `related_type`) VALUES
(1, 2, '审核通过通知', '您发布的失物信息"丢失身份证一张"已审核通过，现已在失物广场展示。', 1, 0, 1, 1),
(1, 3, '审核通过通知', '您发布的失物信息"丢失黑色钱包"已审核通过，现已在失物广场展示。', 1, 1, 2, 1),
(1, 4, '审核驳回通知', '您发布的失物信息"丢失苹果手机"因信息不完整被驳回，请补充详细描述后重新提交。', 1, 0, 3, 1),
(1, 5, '审核通过通知', '您发布的招领信息"拾到钥匙一串"已审核通过，现已在招领广场展示。', 1, 0, 4, 2),
(1, 6, '系统通知', '欢迎使用工科院失物招领系统，请遵守平台规则，发布真实有效的信息。', 0, 1, NULL, NULL),
(2, 3, '关于钱包认领的咨询', '您好，我看到您发布的钱包招领信息，请问钱包内有多少现金？我想确认是否是我的。', 2, 0, 2, 2),
(4, 2, '关于身份证的咨询', '您好，我在图书馆捡到了身份证，请问您丢失的身份证姓名是什么？', 2, 0, 1, 1),
(1, 7, '审核通过通知', '您发布的失物信息"丢失宿舍钥匙"已审核通过，现已在失物广场展示。', 1, 0, 5, 1),
(1, 8, '审核通过通知', '您发布的招领信息"拾到蓝牙耳机"已审核通过，现已在招领广场展示。', 1, 0, 8, 2),
(1, 9, '系统通知', '您的账号已完成实名认证，感谢您的配合。', 0, 0, NULL, NULL);

-- 插入收藏数据
INSERT INTO `collection` (`user_id`, `item_id`, `item_type`) VALUES
(2, 1, 2),
(2, 4, 2),
(3, 1, 1),
(3, 8, 2),
(4, 3, 1),
(4, 11, 2),
(5, 6, 1),
(5, 5, 2),
(6, 8, 1),
(6, 12, 2),
(7, 10, 1),
(7, 3, 2),
(8, 20, 1),
(8, 19, 2),
(9, 4, 1),
(9, 1, 2),
(10, 12, 1),
(10, 8, 2),
(11, 3, 1),
(11, 11, 2);

-- 插入举报数据
INSERT INTO `report` (`user_id`, `item_id`, `item_type`, `reason`, `status`, `handle_by`, `handle_result`, `handle_time`) VALUES
(2, 5, 1, '信息描述与实际不符，涉嫌虚假信息', 1, 1, '经核实，该信息确实存在虚假成分，已下架处理。', '2024-01-25 10:00:00'),
(3, 8, 2, '联系方式无法接通', 0, NULL, NULL, NULL),
(4, 12, 1, '图片不清晰，无法辨别物品', 1, 1, '已通知发布者重新上传清晰图片。', '2024-01-26 14:30:00'),
(5, 15, 2, '疑似重复发布', 0, NULL, NULL, NULL),
(6, 18, 1, '物品描述过于简单', 0, NULL, NULL, NULL);

-- 插入操作日志数据
INSERT INTO `operation_log` (`user_id`, `user_name`, `operation`, `method`, `params`, `ip`, `status`, `duration`) VALUES
(1, 'admin', '用户登录', 'POST /api/user/login', '{"username":"admin"}', '192.168.1.100', 1, 156),
(1, 'admin', '审核失物信息', 'PUT /api/lost/audit/1', '{"auditStatus":1}', '192.168.1.100', 1, 89),
(1, 'admin', '发布公告', 'POST /api/notice', '{"title":"系统升级公告"}', '192.168.1.100', 1, 234),
(2, 'zhangsan', '用户登录', 'POST /api/user/login', '{"username":"zhangsan"}', '192.168.1.101', 1, 123),
(2, 'zhangsan', '发布失物信息', 'POST /api/lost', '{"title":"丢失身份证一张"}', '192.168.1.101', 1, 456),
(3, 'lisi', '用户登录', 'POST /api/user/login', '{"username":"lisi"}', '192.168.1.102', 1, 98),
(3, 'lisi', '发布招领信息', 'POST /api/found', '{"title":"拾到黑色钱包"}', '192.168.1.102', 1, 389),
(4, 'wangwu', '用户注册', 'POST /api/user/register', '{"username":"wangwu"}', '192.168.1.103', 1, 267),
(1, 'admin', '禁用用户', 'PUT /api/user/status/15', '{"status":0}', '192.168.1.100', 1, 67),
(1, 'admin', '处理举报', 'PUT /api/report/handle/1', '{"status":1}', '192.168.1.100', 1, 145);

-- 更新部分失物状态为已找回
UPDATE `lost_item` SET `status` = 2 WHERE `id` IN (2, 5, 9, 14, 18);

-- 更新部分招领状态为已认领
UPDATE `found_item` SET `status` = 2 WHERE `id` IN (1, 4, 7, 11, 16);
