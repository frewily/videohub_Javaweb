package top.frewily.controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.frewily.pojo.Result;
import top.frewily.service.VideoLikeService;

import java.util.HashMap;
import java.util.Map;


// 日志
@Slf4j
//公共路径
@RequestMapping("/videos")
@RestController
//封装了 RequestBody 和 Controller

public class VideoLikeController {

    @Autowired
    private VideoLikeService videoLikeService;

    //点赞视频
    @PostMapping("/{videoId}/like")
    public Result likeVideo(@PathVariable Integer videoId, HttpServletRequest request) {
        log.info("点赞视频 - videoId:{}", videoId);

        // 从 request 属性中获取 TokenFilter 放入的用户 ID
        Integer userId = (Integer) request.getAttribute("userId");
        videoLikeService.likeVideo(videoId, userId);

        // 返回新的点赞数
        Integer likeCount = videoLikeService.countLikes(videoId);
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", likeCount);
        return Result.success(data);
    }

    //取消点赞
    @PostMapping("/{videoId}/unlike")
    public Result unlikeVideo(@PathVariable Integer videoId, HttpServletRequest request) {
        log.info("取消点赞 - videoId:{}", videoId);

        // 从 request 获取用户 ID
        Integer userId = (Integer) request.getAttribute("userId");
        videoLikeService.unlike(videoId, userId);

        // 获取新的点赞数
        Integer likeCount = videoLikeService.countLikes(videoId);
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", likeCount);
        return Result.success(data);
    }

    // 检查是否已点赞
    @GetMapping("/videos/{videoId}/like/status")
    public Result checkLikeStatus(@PathVariable Integer videoId, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        boolean isLiked = false;
        if (userId != null) {
            isLiked = videoLikeService.isLiked(userId, videoId);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("isLiked", isLiked);
        return Result.success(data);
    }
}
