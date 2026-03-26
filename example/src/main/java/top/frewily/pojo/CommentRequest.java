package top.frewily.pojo;


import lombok.Data;

@Data
public class CommentRequest {
    private String content;
    private Integer parentId;
    private Integer replyToUserId;
}

/*
视频页面
    │
    ├── 一级评论1 (parent_id = NULL)
    │       │
    │       ├── 回复1 (parent_id = 一级评论1.id)
    │       │       │
    │       │       └── 回复的回复 (parent_id = 回复1.id)
    │       │
    │       └── 回复2 (parent_id = 一级评论1.id)
    │
    └── 一级评论2 (parent_id = NULL)
            │
            └── 回复 (parent_id = 一级评论2.id)



            -- 用户5在视频10下发表评论
            INSERT INTO comments (video_id, user_id, content, parent_id)
            VALUES (10, 5, '这个视频太棒了！', NULL);

            -- 用户3回复用户5的评论（评论ID=1）
            INSERT INTO comments (video_id, user_id, content, parent_id, reply_to_user_id)
            VALUES (10, 3, '同意！', 1, 5);

            -- 用户5回复用户3的回复（评论ID=2）
            INSERT INTO comments (video_id, user_id, content, parent_id, reply_to_user_id)
            VALUES (10, 5, '谢谢认同！', 2, 3);
 */