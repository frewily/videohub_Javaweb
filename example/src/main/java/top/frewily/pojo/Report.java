package top.frewily.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class Report {
    private Integer id;
    private Integer reporterId;      // 举报人ID
    private String targetType;       // 举报对象类型：video/comment/user
    private Integer targetId;        // 举报对象ID
    private String reason;           // 举报原因
    private String description;      // 详细描述
    private String status;           // 处理状态：pending/processed/rejected
    private Integer handlerId;       // 处理人ID
    private String handleNote;       // 处理说明
    private Date createdAt;          // 举报时间
    private Date updatedAt;          // 更新时间

    // 关联字段（非数据库字段）
    private User reporter;           // 举报人信息

    private String targetTitle;      // 被举报对象的标题/名称

    private User handler;            // 处理人信息
}