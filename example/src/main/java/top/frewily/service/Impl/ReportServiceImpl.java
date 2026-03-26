package top.frewily.service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.frewily.mapper.CommentMapper;
import top.frewily.mapper.ReportMapper;
import top.frewily.mapper.UserMapper;
import top.frewily.mapper.VideoMapper;
import top.frewily.pojo.Report;
import top.frewily.pojo.User;
import top.frewily.pojo.Video;
import top.frewily.service.ReportService;

import java.util.List;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public int createReport(Report report) {
        return reportMapper.insert(report);
    }

    @Override
    public Report getById(Integer id) {
        Report report = reportMapper.selectById(id);
        if (report != null) {
            fillTargetTitle(report);
        }
        return report;
    }

    @Override
    public PageInfo<Report> getReports(Integer page, Integer pageSize, String status, String targetType) {
        PageHelper.startPage(page, pageSize);
        List<Report> reports = reportMapper.selectByCondition(status, targetType);

        // 填充被举报对象的标题
        for (Report report : reports) {
            fillTargetTitle(report);
        }

        return new PageInfo<>(reports);
    }

    @Override
    public boolean handleReport(Integer id, String status, Integer handlerId, String handleNote) {
        return reportMapper.updateStatus(id, status, handlerId, handleNote) > 0;
    }

    @Override
    public boolean handleReport(Integer id, String status, Integer handlerId, String handleNote, String action) {
        // 1. 更新举报状态
        boolean updated = reportMapper.updateStatus(id, status, handlerId, handleNote) > 0;
        if (!updated) {
            return false;
        }

        // 2. 根据 action 执行相应的处理动作
        if (action != null && !action.isEmpty()) {
            Report report = reportMapper.selectById(id);
            if (report != null) {
                switch (action) {
                    case "delete":
                        // 删除被举报的对象
                        deleteTarget(report.getTargetType(), report.getTargetId());
                        break;
                    case "warn":
                        // 警告被举报对象的所有者（TODO: 实现警告逻辑）
                        log.warn("警告用户 - targetType:{}, targetId:{}", report.getTargetType(), report.getTargetId());
                        break;
                    case "ignore":
                        // 忽略，不做任何操作
                        log.info("忽略处理 - reportId:{}", id);
                        break;
                    default:
                        log.warn("未知的处理动作：{}", action);
                }
            }
        }

        return true;
    }

    /**
     * 删除被举报的对象
     */
    private void deleteTarget(String targetType, Integer targetId) {
        if (targetId == null || targetType == null) {
            return;
        }

        try {
            if ("video".equals(targetType)) {
                // 删除视频
                videoMapper.superDeleteVideo(targetId);
                log.info("已删除违规视频 - videoId:{}", targetId);
            } else if ("comment".equals(targetType)) {
                // 删除评论
                commentMapper.superDeleteComment(targetId);
                log.info("已删除违规评论 - commentId:{}", targetId);
            } else if ("user".equals(targetType)) {
                // 禁用用户
                userMapper.updateUserStatus(targetId, "banned");
                log.info("已禁用违规用户 - userId:{}", targetId);
            }
        } catch (Exception e) {
            log.error("删除目标失败 - targetType:{}, targetId:{}", targetType, targetId, e);
            throw new RuntimeException("处理举报时删除目标失败", e);
        }
    }

    @Override
    public int countByStatus(String status) {
        return reportMapper.countByStatus(status);
    }

    private void fillTargetTitle(Report report) {
        if ("video".equals(report.getTargetType())) {
            Video video = videoMapper.getById(report.getTargetId());
            if (video != null) {
                report.setTargetTitle(video.getTitle());
            }
        } else if ("comment".equals(report.getTargetType())) {
            top.frewily.pojo.CommentVO comment = commentMapper.selectById(report.getTargetId());
            if (comment != null) {
                report.setTargetTitle(comment.getContent().substring(0, Math.min(50, comment.getContent().length())));
            }
        } else if ("user".equals(report.getTargetType())) {
            User user = userMapper.selectById(report.getTargetId());
            if (user != null) {
                report.setTargetTitle(user.getUsername());
            }
        }
    }
}
