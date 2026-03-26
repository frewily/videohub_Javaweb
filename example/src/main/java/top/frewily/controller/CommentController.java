package top.frewily.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.frewily.pojo.CommentQueryParam;
import top.frewily.pojo.CommentRequest;
import top.frewily.pojo.CommentVO;
import top.frewily.pojo.Result;
import top.frewily.service.CommentService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 日志
@Slf4j
//公共路径
@RequestMapping("/videos")
@RestController
public class CommentController {

    @Autowired
    private CommentService commentService;

    //获取评论列表
    @RequestMapping("/{videoId}/comments")
    public Result getComments(CommentQueryParam c,
                              @PathVariable Integer videoId,
                              HttpServletRequest request) {
        log.info("获取评论列表 - videoId:{}", videoId);
        Integer currentUserId = (Integer) request.getAttribute("userId");

        List<CommentVO> comments = commentService.getComments(videoId, c, currentUserId);
        Integer total = commentService.countComments(videoId);

        Map<String, Object> data = new HashMap<>();
        data.put("rows", comments);
        data.put("total", total);
        return Result.success(data);
    }

    //发表评论
    @PostMapping("/{videoId}/comments")
    public Result addComment(@PathVariable Integer videoId,
                             @RequestBody CommentRequest commentRequest,
                             HttpServletRequest request) {
        log.info("发表评论 - videoId:{}, content:{}", videoId, commentRequest.getContent());
        Integer userId = (Integer) request.getAttribute("userId");
        if(userId == null){
            return Result.error("请先登录");
        }
        if (commentRequest.getContent() == null || commentRequest.getContent().trim().isEmpty()) {
            return Result.error("评论内容不能为空");
        }

        if (commentRequest.getContent().length() > 500) {
            return Result.error("评论内容不能超过500字");
        }
        CommentVO comment = commentService.addComment(
                videoId,
                userId,
                commentRequest.getContent(),
                commentRequest.getParentId(),
                commentRequest.getReplyToUserId()
        );

        return Result.success(comment);
    }

    //删除评论
    @DeleteMapping("/{videoId}/comments/{commentId}")
    public Result deleteComment(@PathVariable Integer videoId,
                                @PathVariable Integer commentId,
                                HttpServletRequest request) {
        log.info("删除评论 - videoId:{}, commentId:{}", videoId, commentId);
        Integer userId = (Integer) request.getAttribute("userId");
        if(userId == null){
            return Result.error("请先登录");
        }
        boolean success = commentService.deleteComment(commentId, userId);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("无权删除此评论");
        }
    }

    //点赞
    @PostMapping("/{videoId}/comments/{commentId}/like")
    public Result likeComment(@PathVariable Integer videoId,
                              @PathVariable Integer commentId,
                              HttpServletRequest request) {
        log.info("点赞评论 - videoId:{}, commentId:{}", videoId, commentId);
        Integer userId = (Integer) request.getAttribute("userId");
        if(userId == null){
            return Result.error("请先登录");
        }
        commentService.likeComment(commentId, userId);

        // 返回点赞数
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", commentService.countLikes(commentId));
        return Result.success(data);
    }

    // 取消点赞评论
    @PostMapping("/{videoId}/comments/{commentId}/unlike")
    public Result unlikeComment(
            @PathVariable Integer videoId,
            @PathVariable Integer commentId,
            HttpServletRequest request) {

        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }

        commentService.unlikeComment(userId, commentId);

        Long likeCount = (Long) commentService.countLikes(commentId);
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", likeCount);
        return Result.success(data);
    }

    //回复评论
    @PostMapping("/{videoId}/comments/{commentId}/reply")
    public Result replyComment(@PathVariable Integer videoId,
                               @PathVariable Integer commentId,
                               @RequestBody CommentRequest commentRequest,
                               HttpServletRequest request) {
        log.info("回复评论 - videoId:{}, commentId:{}", videoId, commentId);
        Integer userId = (Integer) request.getAttribute("userId");
        if(userId == null){
            return Result.error("请先登录");
        }

        CommentVO comment = commentService.addComment(
                videoId,
                userId,
                commentRequest.getContent(),
                commentId,
                commentRequest.getReplyToUserId()
        );
        return Result.success(comment);
    }
}