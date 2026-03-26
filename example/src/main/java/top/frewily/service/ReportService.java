package top.frewily.service;

import com.github.pagehelper.PageInfo;
import top.frewily.pojo.Report;

public interface ReportService {
    
    /**
     * 创建举报
     */
    int createReport(Report report);
    
    /**
     * 根据 ID 获取举报详情
     */
    Report getById(Integer id);
    
    /**
     * 分页查询举报列表
     */
    PageInfo<Report> getReports(Integer page, Integer pageSize, String status, String targetType);
    
    /**
     * 处理举报
     */
    boolean handleReport(Integer id, String status, Integer handlerId, String handleNote);
    
    /**
     * 处理举报（支持处理动作）
     */
    boolean handleReport(Integer id, String status, Integer handlerId, String handleNote, String action);
    
    /**
     * 根据状态统计举报数量
     */
    int countByStatus(String status);
}
