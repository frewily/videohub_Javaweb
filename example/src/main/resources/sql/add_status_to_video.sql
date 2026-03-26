-- 为 video 表添加 status 字段
ALTER TABLE `video` 
ADD COLUMN `status` VARCHAR(20) DEFAULT 'published' COMMENT '视频状态：published-已发布/reviewing-审核中/draft-草稿/rejected-审核拒绝' 
AFTER `create_at`;

-- 为 status 字段添加索引（可选，优化按状态查询的性能）
ALTER TABLE `video` 
ADD INDEX idx_status (`status`);
