-- 创建进度表
CREATE TABLE IF NOT EXISTS progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    stage ENUM('design_confirm', 'producing', 'shipping') NOT NULL COMMENT '进度阶段',
    description VARCHAR(500) NOT NULL COMMENT '进度描述',
    image_urls TEXT COMMENT '图片URL，多张图片用逗号分隔',
    logistics_no VARCHAR(50) COMMENT '物流单号（发货阶段）',
    estimated_time DATETIME COMMENT '预计完成/到达时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE,
    INDEX idx_project_id (project_id)
) COMMENT='项目进度表' DEFAULT CHARSET=utf8mb4;

-- 为Supporter表添加查询方法所需的SQL
-- 这个方法会在SupporterMapper.xml中使用

