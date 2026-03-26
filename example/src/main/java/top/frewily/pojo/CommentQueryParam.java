package top.frewily.pojo;

import lombok.Data;

@Data
public class CommentQueryParam {
    private Integer page = 1; // 页码，默认为 1
    private Integer pageSize = 20; // 每页记录数，默认为 12
    private String sortBy = "latest"; // 排序字段，默认为 latest
}
