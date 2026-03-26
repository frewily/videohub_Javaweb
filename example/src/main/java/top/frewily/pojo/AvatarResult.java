package top.frewily.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 头像上传结果封装
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvatarResult {
    private String avatar; // 头像 URL
}
