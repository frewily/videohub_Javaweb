package top.frewily.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class Comment {
    private Integer id;
    private Integer videoId;
    private Integer userId;
    private Integer parentId;
    private Integer replyToUserId;
    private String content;
    private Integer likeCount;
    private Integer status;
    private Date createdAt;
    private Date updatedAt;
    private Boolean isLiked;
    // 添加这些关联字段（非数据库字段）
    private String username;      // 评论用户名
    private String avatar;        // 评论用户头像
    private String videoTitle;    // 视频标题
}