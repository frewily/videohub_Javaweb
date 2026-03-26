package top.frewily.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoQueryParam {
    private Integer page = 1; // 页码，默认为 1
    private Integer pageSize = 12; // 每页记录数，默认为 12
    private String sortBy = "latest"; // 排序字段，默认为 latest
    private Integer authorId; // 作者 ID，用于获取我的视频
    private String status; // 状态筛选：published/reviewing/draft/rejected
    private String category;// 分类筛选
    private String keyword;// 关键词筛选
}
