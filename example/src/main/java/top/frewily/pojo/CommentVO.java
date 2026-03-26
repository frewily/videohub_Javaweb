package top.frewily.pojo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CommentVO {
    private Integer id;
    private Integer videoId;
    private String content;
    private Integer likeCount;
    private Boolean isLiked;
    private Date createdAt;

    private User user;
    private Integer replyToUserId;
    private String replyToUsername;

    private List<CommentVO> replies;
}