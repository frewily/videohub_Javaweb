package top.frewily.service;

import com.github.pagehelper.PageInfo;
import top.frewily.pojo.Comment;
import top.frewily.pojo.CommentQueryParam;
import top.frewily.pojo.CommentVO;

import java.util.List;

public interface CommentService {
    // 获取评论列表
    List<CommentVO> getComments(Integer videoId, CommentQueryParam c, Integer currentUserId);

    // 获取评论数量
    Integer countComments(Integer videoId);

    // 添加评论
    CommentVO addComment(Integer videoId, Integer userId, String content, Integer parentId, Integer replyToUserId);

    // 删除评论
    boolean deleteComment(Integer commentId, Integer userId);

    // 点赞
    void likeComment(Integer commentId, Integer userId);

    // 获取点赞数
    Object countLikes(Integer commentId);

    // 取消点赞
    void unlikeComment(Integer userId, Integer commentId);

    // 获取总评论数
    Object count();

    // 获取评论列表(管理员)
    PageInfo<Comment> superGetComments(CommentQueryParam q, String keyword);

    // 删除评论(管理员)
    boolean superDeleteComment(Integer commentId);
}
