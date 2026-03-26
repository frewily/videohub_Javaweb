-- 视频表
CREATE TABLE IF NOT EXISTS `video` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '视频 ID',
    `title` VARCHAR(255) NOT NULL COMMENT '视频标题',
    `description` TEXT COMMENT '视频描述',
    `video_url` VARCHAR(512) NOT NULL COMMENT '视频文件 URL',
    `cover` VARCHAR(512) COMMENT '封面图片 URL',
    `duration` INT COMMENT '视频时长 (秒)',
    `category` VARCHAR(50) COMMENT '分类',
    `tags` VARCHAR(255) COMMENT '标签，多个标签用逗号分隔',
    `view_count` INT DEFAULT 0 COMMENT '播放量',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `favorite_count` INT DEFAULT 0 COMMENT '收藏数',
    `comment_count` INT DEFAULT 0 COMMENT '评论数',
    `author_id` INT NOT NULL COMMENT '作者 ID',
    `create_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `status` VARCHAR(20) DEFAULT 'published' COMMENT '视频状态：published-已发布/reviewing-审核中/draft-草稿/rejected-审核拒绝',
    INDEX idx_category (`category`),
    INDEX idx_author_id (`author_id`),
    INDEX idx_create_at (`create_at`),
    INDEX idx_view_count (`view_count`),
    INDEX idx_like_count (`like_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频表';
