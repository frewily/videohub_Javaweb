package top.frewily.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import top.frewily.pojo.Comment;
import top.frewily.pojo.CommentVO;

import java.util.List;

@Mapper
public interface CommentMapper {
    // 获取一级评论
    List<CommentVO> selectByVideoId(@Param("videoId")Integer videoId, @Param("sortBy")String sortBy);

    // 获取回复
    List<CommentVO> selectReplies(Integer id);

    // 获取评论数量
    Integer countByVideoId(Integer videoId);

    // 添加评论
    void insertComment(Comment comment);

    // 获取评论详情
    CommentVO selectById(Integer id);

    // 删除评论
    boolean deleteComment(@Param("commentId")Integer commentId, @Param("userId")Integer userId);

    // 点赞
    void incrementLikeCount(Integer commentId);

    // 获取点赞数
    Object countLikes(Integer commentId);

    // 取消点赞
    void decrementLikeCount(Integer commentId);

    // 获取总评论数
    Object count();

    // 获取所有评论(管理员)
    List<Comment> selectAllComments(String keyword);

    // 删除评论(管理员)
    boolean superDeleteComment(Integer commentId);
}
