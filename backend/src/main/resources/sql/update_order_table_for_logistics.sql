-- 为订单表添加物流信息字段
-- 执行时间: 2025-10-14

ALTER TABLE crowdfunding_order 
ADD COLUMN logistics_no VARCHAR(100) COMMENT '物流单号' AFTER user_address,
ADD COLUMN logistics_status ENUM('pending', 'shipped', 'delivered') DEFAULT 'pending' COMMENT '物流状态：待发货/已发货/已送达' AFTER logistics_no,
ADD COLUMN logistics_company VARCHAR(50) COMMENT '物流公司' AFTER logistics_status,
ADD COLUMN ship_time DATETIME COMMENT '发货时间' AFTER logistics_company;

-- 添加索引
CREATE INDEX idx_logistics_status ON crowdfunding_order(logistics_status);

