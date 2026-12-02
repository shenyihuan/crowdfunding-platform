-- ========================================
-- 毕业季文创众筹平台 - 数据库设计
-- ========================================
-- 数据库：crowdfunding_db
-- 字符集：utf8mb4
-- 排序规则：utf8mb4_unicode_ci
-- ========================================

-- 创建数据库
DROP DATABASE IF EXISTS crowdfunding_db;
CREATE DATABASE crowdfunding_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE crowdfunding_db;

-- ========================================
-- 1. 用户表（user）
-- ========================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（学号/工号）',
  `password` VARCHAR(64) NOT NULL COMMENT '密码（MD5加密）',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `role` ENUM('student', 'department', 'admin') DEFAULT 'student' COMMENT '角色：student-学生，department-院系代表，admin-管理员',
  `department` VARCHAR(100) COMMENT '院系',
  `grade` VARCHAR(20) COMMENT '年级',
  `phone` VARCHAR(20) COMMENT '手机号',
  `address` VARCHAR(255) COMMENT '收货地址',
  `status` ENUM('active', 'disabled') DEFAULT 'active' COMMENT '状态：active-正常，disabled-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_username (`username`),
  INDEX idx_department (`department`),
  INDEX idx_role (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================
-- 2. 项目表（project）
-- ========================================
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '项目ID',
  `title` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `description` TEXT COMMENT '项目描述',
  `design_img` VARCHAR(255) COMMENT '设计图URL',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价（元）',
  `target_amount` DECIMAL(12,2) NOT NULL COMMENT '目标金额（元）',
  `current_amount` DECIMAL(12,2) DEFAULT 0 COMMENT '当前已筹金额（元）',
  `min_supporters` INT NOT NULL COMMENT '最低成团人数',
  `current_supporters` INT DEFAULT 0 COMMENT '当前支持人数',
  `status` ENUM('pending', 'crowdfunding', 'success', 'failed', 'producing', 'shipped') DEFAULT 'pending' COMMENT '状态：pending-待审核，crowdfunding-众筹中，success-成功，failed-失败，producing-制作中，shipped-已发货',
  `start_time` DATETIME COMMENT '众筹开始时间',
  `end_time` DATETIME COMMENT '众筹结束时间',
  `creator_id` BIGINT NOT NULL COMMENT '发起人ID',
  `department` VARCHAR(100) COMMENT '所属院系',
  `grade` VARCHAR(20) COMMENT '适用年级',
  `audit_reason` VARCHAR(500) COMMENT '审核意见',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`creator_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT,
  INDEX idx_status (`status`),
  INDEX idx_department (`department`),
  INDEX idx_creator (`creator_id`),
  INDEX idx_end_time (`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- ========================================
-- 3. 支持者表（supporter）
-- ========================================
DROP TABLE IF EXISTS `supporter`;
CREATE TABLE `supporter` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '支持记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `project_id` BIGINT NOT NULL COMMENT '项目ID',
  `quantity` INT NOT NULL COMMENT '支持数量',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额（元）',
  `payment_status` ENUM('unpaid', 'paid', 'refunding', 'refunded') DEFAULT 'unpaid' COMMENT '支付状态：unpaid-待支付，paid-已支付，refunding-退款中，refunded-已退款',
  `support_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '支持时间',
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT,
  FOREIGN KEY (`project_id`) REFERENCES `project`(`id`) ON DELETE RESTRICT,
  UNIQUE KEY uk_user_project (`user_id`, `project_id`) COMMENT '同一用户对同一项目只能支持一次',
  INDEX idx_project (`project_id`),
  INDEX idx_payment_status (`payment_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支持者表';

-- ========================================
-- 4. 进度表（progress）
-- ========================================
DROP TABLE IF EXISTS `progress`;
CREATE TABLE `progress` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '进度ID',
  `project_id` BIGINT NOT NULL COMMENT '项目ID',
  `stage` ENUM('design_confirm', 'producing', 'shipping') NOT NULL COMMENT '进度阶段：design_confirm-设计稿确认，producing-生产中，shipping-发货',
  `description` TEXT COMMENT '进度描述',
  `logistics_no` VARCHAR(50) COMMENT '物流单号',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`project_id`) REFERENCES `project`(`id`) ON DELETE CASCADE,
  INDEX idx_project (`project_id`),
  INDEX idx_stage (`stage`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='进度表';

-- ========================================
-- 5. 订单表（orders）
-- ========================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `project_id` BIGINT NOT NULL COMMENT '项目ID',
  `quantity` INT NOT NULL COMMENT '数量',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额（元）',
  `status` ENUM('unpaid', 'paid', 'refunding', 'refunded') DEFAULT 'unpaid' COMMENT '订单状态：unpaid-待支付，paid-已支付，refunding-退款中，refunded-已退款',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT,
  FOREIGN KEY (`project_id`) REFERENCES `project`(`id`) ON DELETE RESTRICT,
  INDEX idx_user (`user_id`),
  INDEX idx_project (`project_id`),
  INDEX idx_order_no (`order_no`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ========================================
-- 6. 消息表（message）
-- ========================================
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
  `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
  `type` VARCHAR(50) NOT NULL COMMENT '消息类型：audit_pass-审核通过，audit_reject-审核驳回，crowdfunding_success-众筹成功，crowdfunding_fail-众筹失败，progress_update-进度更新，shipping-发货通知',
  `title` VARCHAR(100) NOT NULL COMMENT '消息标题',
  `content` TEXT COMMENT '消息内容',
  `related_id` BIGINT COMMENT '关联ID（如项目ID）',
  `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  INDEX idx_user_read (`user_id`, `is_read`),
  INDEX idx_type (`type`),
  INDEX idx_create_time (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ========================================
-- 7. 院系表（department）- 可选
-- ========================================
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '院系ID',
  `name` VARCHAR(100) NOT NULL UNIQUE COMMENT '院系名称',
  `code` VARCHAR(20) NOT NULL UNIQUE COMMENT '院系代码',
  `status` ENUM('active', 'inactive') DEFAULT 'active' COMMENT '状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_code (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院系表';

-- ========================================
-- 8. 系统配置表（system_config）- 可选
-- ========================================
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
  `config_key` VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
  `config_value` VARCHAR(500) NOT NULL COMMENT '配置值',
  `description` VARCHAR(200) COMMENT '配置描述',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_key (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ========================================
-- 插入示例数据
-- ========================================

-- 1. 插入院系数据
INSERT INTO `department` (`name`, `code`) VALUES
('信息技术与工程学院', 'IT'),
('经济与金融学院', 'EF'),
('管理学院', 'MG'),
('外国语学院', 'FL'),
('艺术设计学院', 'AD');

-- 2. 插入管理员账号（密码：admin123，MD5加密）
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `department`, `phone`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'admin', NULL, '13800138000');

-- 3. 插入测试学生账号（密码：123456，MD5加密）
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `department`, `grade`, `phone`, `address`) VALUES
('202200000001', 'e10adc3949ba59abbe56e057f20f883e', '示例学生', 'student', '示例学院', '2022级', '13800000000', '示例地址'),
('202200000002', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'student', '信息技术与工程学院', '2022级', '13812345679', '广东省广州市'),
('202200000003', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'student', '经济与金融学院', '2022级', '13812345680', '广东省广州市');

-- 4. 插入院系代表账号（密码：123456，MD5加密）
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `department`, `phone`) VALUES
('dept001', 'e10adc3949ba59abbe56e057f20f883e', '王老师', 'department', '信息技术与工程学院', '13912345678');

-- 5. 插入示例项目
INSERT INTO `project` (`title`, `description`, `design_img`, `unit_price`, `target_amount`, `min_supporters`, `status`, `start_time`, `end_time`, `creator_id`, `department`, `grade`) VALUES
('2024届计科班级纪念册', '记录我们四年的青春时光，精美设计，高清印刷，永久珍藏。', '/uploads/album.jpg', 58.00, 1740.00, 30, 'crowdfunding', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 4, '信息技术与工程学院', '2024级'),
('信工学院毕业文化衫', '学院定制款，高品质面料，创意设计，纪念我们的青春。', '/uploads/tshirt.jpg', 88.00, 4400.00, 50, 'crowdfunding', NOW(), DATE_ADD(NOW(), INTERVAL 25 DAY), 4, '信息技术与工程学院', '2024级');

-- 6. 插入支持记录
INSERT INTO `supporter` (`user_id`, `project_id`, `quantity`, `amount`, `payment_status`) VALUES
(2, 1, 2, 116.00, 'paid'),
(3, 1, 1, 58.00, 'paid'),
(2, 2, 3, 264.00, 'paid');

-- 7. 更新项目筹款信息
UPDATE `project` SET `current_amount` = 174.00, `current_supporters` = 2 WHERE `id` = 1;
UPDATE `project` SET `current_amount` = 264.00, `current_supporters` = 1 WHERE `id` = 2;

-- 8. 插入订单数据
INSERT INTO `orders` (`order_no`, `user_id`, `project_id`, `quantity`, `total_amount`, `status`) VALUES
('ORD202510101001', 2, 1, 2, 116.00, 'paid'),
('ORD202510101002', 3, 1, 1, 58.00, 'paid'),
('ORD202510101003', 2, 2, 3, 264.00, 'paid');

-- 9. 插入系统配置
INSERT INTO `system_config` (`config_key`, `config_value`, `description`) VALUES
('min_supporters_range', '10-500', '最低成团人数范围'),
('crowdfunding_days_range', '15-30', '众筹周期范围（天）'),
('unit_price_min', '10', '单价最低限制（元）'),
('unit_price_max', '1000', '单价最高限制（元）'),
('support_quantity_max', '100', '单次支持数量上限');

-- ========================================
-- 视图定义（可选）
-- ========================================

-- 项目详情视图（包含发起人信息）
DROP VIEW IF EXISTS v_project_detail;
CREATE VIEW v_project_detail AS
SELECT 
    p.*,
    u.real_name AS creator_name,
    u.department AS creator_department,
    ROUND((p.current_amount / p.target_amount) * 100, 2) AS progress_rate,
    TIMESTAMPDIFF(DAY, NOW(), p.end_time) AS remaining_days
FROM project p
LEFT JOIN user u ON p.creator_id = u.id;

-- 用户支持统计视图
DROP VIEW IF EXISTS v_user_support_stats;
CREATE VIEW v_user_support_stats AS
SELECT 
    u.id AS user_id,
    u.real_name,
    u.department,
    COUNT(s.id) AS support_count,
    IFNULL(SUM(s.amount), 0) AS total_amount
FROM user u
LEFT JOIN supporter s ON u.id = s.user_id
GROUP BY u.id, u.real_name, u.department;

-- 项目统计视图
DROP VIEW IF EXISTS v_project_stats;
CREATE VIEW v_project_stats AS
SELECT 
    p.id AS project_id,
    p.title,
    p.status,
    p.current_supporters,
    p.min_supporters,
    p.current_amount,
    p.target_amount,
    ROUND((p.current_amount / p.target_amount) * 100, 2) AS progress_rate,
    CASE 
        WHEN p.current_supporters >= p.min_supporters THEN '已达成'
        ELSE '未达成'
    END AS team_status
FROM project p;

-- ========================================
-- 存储过程（可选）
-- ========================================

-- 1. 支持项目的存储过程（包含事务处理）
DELIMITER //
DROP PROCEDURE IF EXISTS sp_support_project;
CREATE PROCEDURE sp_support_project(
    IN p_user_id BIGINT,
    IN p_project_id BIGINT,
    IN p_quantity INT,
    IN p_amount DECIMAL(10,2),
    OUT p_result INT,
    OUT p_message VARCHAR(200)
)
BEGIN
    DECLARE v_project_status VARCHAR(20);
    DECLARE v_order_no VARCHAR(50);
    
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result = 0;
        SET p_message = '支持失败，系统错误';
    END;
    
    START TRANSACTION;
    
    -- 检查项目状态
    SELECT status INTO v_project_status FROM project WHERE id = p_project_id;
    
    IF v_project_status != 'crowdfunding' THEN
        SET p_result = 0;
        SET p_message = '项目不在众筹中';
        ROLLBACK;
    ELSE
        -- 插入支持记录
        INSERT INTO supporter (user_id, project_id, quantity, amount, payment_status)
        VALUES (p_user_id, p_project_id, p_quantity, p_amount, 'paid');
        
        -- 更新项目筹款信息
        UPDATE project 
        SET current_amount = current_amount + p_amount,
            current_supporters = current_supporters + 1
        WHERE id = p_project_id;
        
        -- 生成订单号
        SET v_order_no = CONCAT('ORD', DATE_FORMAT(NOW(), '%Y%m%d%H%i%s'), LPAD(p_user_id, 6, '0'));
        
        -- 创建订单
        INSERT INTO orders (order_no, user_id, project_id, quantity, total_amount, status)
        VALUES (v_order_no, p_user_id, p_project_id, p_quantity, p_amount, 'paid');
        
        COMMIT;
        SET p_result = 1;
        SET p_message = '支持成功';
    END IF;
END //
DELIMITER ;

-- 2. 检查众筹状态的存储过程
DELIMITER //
DROP PROCEDURE IF EXISTS sp_check_crowdfunding_status;
CREATE PROCEDURE sp_check_crowdfunding_status()
BEGIN
    -- 检查并更新众筹成功的项目
    UPDATE project 
    SET status = 'success'
    WHERE status = 'crowdfunding' 
    AND current_supporters >= min_supporters;
    
    -- 检查并更新众筹失败的项目（到期且未达成团）
    UPDATE project 
    SET status = 'failed'
    WHERE status = 'crowdfunding' 
    AND end_time < NOW()
    AND current_supporters < min_supporters;
    
    -- 对失败项目的订单进行退款处理
    UPDATE orders o
    INNER JOIN project p ON o.project_id = p.id
    SET o.status = 'refunded'
    WHERE p.status = 'failed' AND o.status = 'paid';
    
    UPDATE supporter s
    INNER JOIN project p ON s.project_id = p.id
    SET s.payment_status = 'refunded'
    WHERE p.status = 'failed' AND s.payment_status = 'paid';
END //
DELIMITER ;

-- ========================================
-- 触发器（可选）
-- ========================================

-- 1. 支持后自动检查是否达成成团条件
DELIMITER //
DROP TRIGGER IF EXISTS trg_after_support_insert;
CREATE TRIGGER trg_after_support_insert
AFTER INSERT ON supporter
FOR EACH ROW
BEGIN
    DECLARE v_current_supporters INT;
    DECLARE v_min_supporters INT;
    
    -- 获取当前支持人数和最低成团人数
    SELECT current_supporters, min_supporters 
    INTO v_current_supporters, v_min_supporters
    FROM project 
    WHERE id = NEW.project_id;
    
    -- 如果达到成团条件，自动更新状态为成功
    IF v_current_supporters >= v_min_supporters THEN
        UPDATE project 
        SET status = 'success' 
        WHERE id = NEW.project_id AND status = 'crowdfunding';
    END IF;
END //
DELIMITER ;

-- 2. 项目状态变更时发送消息通知
DELIMITER //
DROP TRIGGER IF EXISTS trg_after_project_status_update;
CREATE TRIGGER trg_after_project_status_update
AFTER UPDATE ON project
FOR EACH ROW
BEGIN
    -- 如果状态从众筹中变为成功，通知所有支持者
    IF OLD.status = 'crowdfunding' AND NEW.status = 'success' THEN
        INSERT INTO message (user_id, type, title, content, related_id)
        SELECT 
            s.user_id,
            'crowdfunding_success',
            '众筹成功通知',
            CONCAT('您支持的项目《', NEW.title, '》众筹成功！'),
            NEW.id
        FROM supporter s
        WHERE s.project_id = NEW.id;
        
        -- 通知发起人
        INSERT INTO message (user_id, type, title, content, related_id)
        VALUES (
            NEW.creator_id,
            'crowdfunding_success',
            '众筹成功通知',
            CONCAT('您发起的项目《', NEW.title, '》众筹成功！'),
            NEW.id
        );
    END IF;
    
    -- 如果状态从众筹中变为失败，通知所有支持者
    IF OLD.status = 'crowdfunding' AND NEW.status = 'failed' THEN
        INSERT INTO message (user_id, type, title, content, related_id)
        SELECT 
            s.user_id,
            'crowdfunding_fail',
            '众筹失败通知',
            CONCAT('很遗憾，您支持的项目《', NEW.title, '》众筹失败，款项将自动退回。'),
            NEW.id
        FROM supporter s
        WHERE s.project_id = NEW.id;
        
        -- 通知发起人
        INSERT INTO message (user_id, type, title, content, related_id)
        VALUES (
            NEW.creator_id,
            'crowdfunding_fail',
            '众筹失败通知',
            CONCAT('很遗憾，您发起的项目《', NEW.title, '》众筹失败。'),
            NEW.id
        );
    END IF;
    
    -- 如果状态从待审核变为众筹中，通知发起人
    IF OLD.status = 'pending' AND NEW.status = 'crowdfunding' THEN
        INSERT INTO message (user_id, type, title, content, related_id)
        VALUES (
            NEW.creator_id,
            'audit_pass',
            '审核通过通知',
            CONCAT('您的项目《', NEW.title, '》审核已通过，正式进入众筹阶段！'),
            NEW.id
        );
    END IF;
END //
DELIMITER ;

-- ========================================
-- 索引优化建议
-- ========================================
-- 以下索引已在建表时创建，此处仅作说明：
-- 1. user表：username(唯一索引)、department、role
-- 2. project表：status、department、creator_id、end_time
-- 3. supporter表：user_project联合唯一索引、project_id、payment_status
-- 4. progress表：project_id、stage
-- 5. orders表：user_id、project_id、order_no(唯一)、status
-- 6. message表：user_id+is_read组合索引、type、create_time

-- ========================================
-- 性能优化建议
-- ========================================
-- 1. 定期清理历史消息（已读且创建超过30天）
-- 2. 对大表（orders、supporter）按时间分区
-- 3. 使用Redis缓存热门项目数据
-- 4. 定期分析慢查询并优化
-- 5. 定期备份数据库

-- ========================================
-- 数据字典说明
-- ========================================
/*
用户角色(role)：
- student：学生
- department：院系代表（发起人）
- admin：管理员

用户状态(status)：
- active：正常
- disabled：禁用

项目状态(status)：
- pending：待审核
- crowdfunding：众筹中
- success：众筹成功
- failed：众筹失败
- producing：制作中
- shipped：已发货

支付状态(payment_status)：
- unpaid：待支付
- paid：已支付
- refunding：退款中
- refunded：已退款

进度阶段(stage)：
- design_confirm：设计稿确认
- producing：生产中
- shipping：发货

消息类型(type)：
- audit_pass：审核通过
- audit_reject：审核驳回
- crowdfunding_success：众筹成功
- crowdfunding_fail：众筹失败
- progress_update：进度更新
- shipping：发货通知
*/

-- ========================================
-- 常用查询示例
-- ========================================

-- 1. 查询用户支持的所有项目
-- SELECT p.*, s.quantity, s.amount, s.support_time
-- FROM project p
-- INNER JOIN supporter s ON p.id = s.project_id
-- WHERE s.user_id = ?;

-- 2. 查询项目的所有支持者
-- SELECT u.real_name, u.department, s.quantity, s.amount, s.support_time
-- FROM user u
-- INNER JOIN supporter s ON u.id = s.user_id
-- WHERE s.project_id = ?;

-- 3. 查询众筹中的项目（按进度排序）
-- SELECT *, ROUND((current_amount / target_amount) * 100, 2) AS progress_rate
-- FROM project
-- WHERE status = 'crowdfunding'
-- ORDER BY progress_rate DESC;

-- 4. 查询用户未读消息数
-- SELECT COUNT(*) AS unread_count
-- FROM message
-- WHERE user_id = ? AND is_read = 0;

-- 5. 统计各院系众筹成功率
-- SELECT 
--     department,
--     COUNT(*) AS total_projects,
--     SUM(CASE WHEN status = 'success' THEN 1 ELSE 0 END) AS success_count,
--     ROUND(SUM(CASE WHEN status = 'success' THEN 1 ELSE 0 END) / COUNT(*) * 100, 2) AS success_rate
-- FROM project
-- WHERE status IN ('success', 'failed')
-- GROUP BY department;

-- ========================================
-- 结束
-- ========================================

