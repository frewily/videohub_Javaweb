-- 修复 video 表缺失的字段
-- 使用方法：在 MySQL 客户端或数据库管理工具中执行此脚本

-- 检查并添加 view_count 字段
-- 如果字段已存在会报错，可以忽略错误继续执行后续语句
ALTER TABLE video ADD COLUMN view_count INT DEFAULT 0 COMMENT '播放量';

-- 检查并添加 like_count 字段
ALTER TABLE video ADD COLUMN like_count INT DEFAULT 0 COMMENT '点赞数';

-- 检查并添加 favorite_count 字段
ALTER TABLE video ADD COLUMN favorite_count INT DEFAULT 0 COMMENT '收藏数';

-- 检查并添加 comment_count 字段
ALTER TABLE video ADD COLUMN comment_count INT DEFAULT 0 COMMENT '评论数';

-- 验证字段是否添加成功
DESC video;
