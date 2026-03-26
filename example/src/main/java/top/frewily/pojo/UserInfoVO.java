package top.frewily.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户信息视图对象（不返回敏感数据如密码）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVO {
    private Integer id;
    private String username;
    private String email;
    private String avatar;
    private String description;
    private String role;  // user 或 admin
    private String status;  // 用户状态：active/inactive
    private Integer videoCount;
    private Integer followerCount;
    private Integer followingCount;
    private Integer likeCount;
    private Boolean isFollowed;
    private LocalDateTime createdAt;
}
