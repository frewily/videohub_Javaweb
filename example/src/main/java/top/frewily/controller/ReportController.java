package top.frewily.controller;


import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.frewily.pojo.Report;
import top.frewily.pojo.Result;
import top.frewily.service.ReportService;

import java.util.HashMap;
import java.util.Map;

// 日志
@Slf4j
//公共路径
@RequestMapping
@RestController
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    /**
     * 用户举报接口
     * POST /reports
     */
    @PostMapping("/reports")
    public Result createReport(@RequestBody Report report, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }

        // 参数校验
        if (report.getTargetType() == null || report.getTargetType().isEmpty()) {
            return Result.error("举报类型不能为空");
        }
        if (report.getTargetId() == null) {
            return Result.error("举报对象ID 不能为空");
        }
        if (report.getReason() == null || report.getReason().isEmpty()) {
            return Result.error("举报原因不能为空");
        }

        report.setReporterId(userId);
        report.setStatus("pending");

        int result = reportService.createReport(report);
        if (result > 0) {
            return Result.success("举报成功");
        } else {
            return Result.error("举报失败");
        }
    }
}