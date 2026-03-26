package top.frewily.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Follower {
    private Integer id;
    private Integer followerId;      // 关注者 ID
    private Integer followingId;     // 被关注者 ID
    private java.time.LocalDateTime createdAt;  // 关注时间
}
