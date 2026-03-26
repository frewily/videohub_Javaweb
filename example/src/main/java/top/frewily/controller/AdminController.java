package top.frewily.controller;


import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.frewily.pojo.*;
import top.frewily.service.CommentService;
import top.frewily.service.ReportService;
import top.frewily.service.UserService;
import top.frewily.service.VideoService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 日志
@Slf4j
//公共路径
@RequestMapping("/admin")
@RestController
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private VideoService videoService;

    @Autowired
    private CommentService commentService;
    
    @Autowired
    private ReportService reportService;


    // 统计数据
    @GetMapping("/stats")
    public Result getStats() {
        // 统计数据
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userService.count());
        stats.put("videoCount", videoService.count());
        stats.put("totalViews", videoService.sumViewCount());
        stats.put("commentCount", commentService.count());
        stats.put("pendingVideos", videoService.countByStatus("reviewing"));

        // 最新用户（5个）
        List<User> recentUsers = userService.getRecentUsers(5);

        // 最新视频（5个）
        List<Video> recentVideos = videoService.getRecentVideos(5);

        Map<String, Object> data = new HashMap<>();
        data.put("stats", stats);
        data.put("recentUsers", recentUsers);
        data.put("recentVideos", recentVideos);

        return Result.success(data);
    }

    // 获取用户列表
    @GetMapping("/users")
    public Result getUsers(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                           @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                           @RequestParam(value = "keyword", required = false) String keyword,
                           @RequestParam(value = "role", required = false) String role,
                           @RequestParam(value = "status", required = false) String status) {
        List<UserInfoVO> users = userService.getUsers(page, pageSize, keyword, role, status);
        Integer total = userService.countUsers(keyword, role, status);
        Map<String, Object> data = new HashMap<>();
        data.put("users", users);
        data.put("total", total);
        return Result.success(data);
    }

    //获取用户详情
    @GetMapping("/users/{userId}")
    public Result getUserDetail(@RequestParam(value = "userId") Integer userId) {
        UserInfoVO user = userService.getUserInfo(userId);
        return Result.success(user);
    }

    // 更新用户信息
    @PutMapping("/users/{userId}")
    public Result updateUser(@RequestBody UserInfoVO userInfo, @PathVariable Integer userId) {
        boolean success = userService.updateUser(userInfo, userId);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    // 删除用户
    @DeleteMapping("/users/{userId}")
    public Result deleteUser(@PathVariable Integer userId) {
        boolean success = userService.deleteUser(userId);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    //设置用户状态
    @PutMapping("/users/{userId}/status")
    public Result setUserStatus(@PathVariable Integer userId,
                                @RequestBody Map<String, String> body) {
        String status = body.get("status");
        log.info("设置用户状态 - userId:{}, status:{}", userId, status);
        if (status == null || status.isEmpty()) {
            return Result.error("状态不能为空");
        }
        boolean success = userService.updateUserStatus(userId, status);
        if (success) {
            return Result.success("设置成功");
        } else {
            return Result.error("设置失败");
        }
    }

    //设置用户角色
    @PutMapping("/users/{userId}/role")
    public Result setUserRole(@PathVariable Integer userId, @RequestParam String role) {
        boolean success = userService.updateUserRole(userId, role);
        if (success) {
            return Result.success("设置成功");
        } else {
            return Result.error("设置失败");
        }
    }

    // 获取视频列表
    @GetMapping("/videos")
    public Result getVideoList(VideoQueryParam q,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "status", required = false) String status,
                               @RequestParam(value = "category", required = false) String category){
        List<Video> videos = videoService.superGetVideoList(q, keyword, status, category);
        //用日志记录查询到的视频信息
        log.info("查询视频列表 - videos:{}", videos);
        Long count = (Long) videoService.count();
        Integer total = count.intValue();
        Map<String, Object> data = new HashMap<>();
        data.put("rows", videos);
        data.put("total", total);
        return Result.success(data);
    }

    // 获取视频详情
    @GetMapping("/videos/{videoId}")
    public Result getVideoDetail(@PathVariable Integer videoId) {
        Video video = videoService.getVideoDetail(videoId);
        return Result.success(video);
    }

    // 更新视频信息
    @PutMapping("/videos/{videoId}")
    public Result updateVideo(@PathVariable Integer videoId, @RequestBody Map<String, Object> updates) {
        log.info("更新视频 - videoId:{}, updates:{}", videoId, updates);
        boolean success = videoService.superUpdateVideo(videoId, updates);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    // 删除视频
    @DeleteMapping("/videos/{videoId}")
    public Result deleteVideo(@PathVariable Integer videoId) {
        log.info("删除视频 - videoId:{}", videoId);
        boolean success = videoService.superDeleteVideo(videoId);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    // 设置视频状态
    @PutMapping("/videos/{videoId}/status")
    public Result setVideoStatus(@PathVariable Integer videoId,
                                 @RequestParam(value = "status") String status){
        log.info("设置视频状态 - videoId:{}, status:{}", videoId, status);
        boolean success = videoService.superUpdateVideo(videoId, Map.of("status", status));
        if (success) {
            return Result.success("设置成功");
        } else {
            return Result.error("设置失败");
        }
    }

    // 获取评论列表
    @GetMapping("/comments")
    public Result getCommentList(CommentQueryParam q,
                                 @RequestParam(value = "keyword", required = false) String keyword) {
        PageInfo<Comment> pageInfo = commentService.superGetComments(q,keyword);
        log.info("查询评论列表 - pageInfo:{}", pageInfo);

        Map<String, Object> data = new HashMap<>();
        data.put("rows", pageInfo.getList());
        data.put("total", pageInfo.getTotal());
        return Result.success(data);
    }

    // 删除评论
    @DeleteMapping("/comments/{commentId}")
    public Result deleteComment(@PathVariable Integer commentId) {
        log.info("删除评论 - commentId:{}", commentId);
        boolean success = commentService.superDeleteComment(commentId);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 获取举报列表
     * GET /admin/reports
     */
    @GetMapping("/reports")
    public Result getReports(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        
        log.info("获取举报列表 - page:{}, pageSize:{}, status:{}, type:{}", page, pageSize, status, type);
        
        PageInfo<Report> pageInfo = reportService.getReports(page, pageSize, status, type);

        Map<String, Object> data = new HashMap<>();
        data.put("rows", pageInfo.getList());
        data.put("total", pageInfo.getTotal());
        return Result.success(data);
    }

    /**
     * 处理举报
     * PUT /admin/reports/{reportId}
     */
    @PutMapping("/reports/{reportId}")
    public Result handleReport(
            @PathVariable Integer reportId,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        
        log.info("处理举报 - reportId:{}, body:{}", reportId, body);
        
        Integer handlerId = (Integer) request.getAttribute("userId");
        if (handlerId == null) {
            return Result.error("请先登录");
        }

        String status = body.get("status");
        String action = body.get("action");
        String note = body.get("note");

        // 参数校验
        if (status == null || status.isEmpty()) {
            return Result.error("处理状态不能为空");
        }
        if (!"processed".equals(status) && !"rejected".equals(status)) {
            return Result.error("处理状态必须是 processed 或 rejected");
        }

        // 处理举报
        boolean success = reportService.handleReport(reportId, status, handlerId, note, action);
        if (!success) {
            return Result.error("处理失败");
        }

        return Result.success("处理成功");
    }
}