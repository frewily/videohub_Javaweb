package top.frewily.pojo;


import lombok.Data;

@Data
public class QueryParam {
    private Integer page = 1; // 页码，默认为 1
    private Integer pageSize = 10; // 每页记录数，默认为 10
    private Integer userId;
}
