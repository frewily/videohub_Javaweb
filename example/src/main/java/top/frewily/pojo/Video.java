package top.frewily.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Video {
    private Integer id;
    private String title;
    private String description;
    private String videoUrl;
    private String cover;
    private Integer duration;
    private String category;
    private String tags;
    private Integer viewCount;
    private Integer likeCount;
    private Integer favoriteCount;
    private Integer commentCount;
    private Integer authorId;
    private Date createAt;
    private String status; // 视频状态：published/reviewing/draft/rejected
    private Author author;
    private Boolean isLiked;
    private Boolean isFavorited;
}