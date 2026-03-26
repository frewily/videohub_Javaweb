package top.frewily.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.frewily.mapper.CommentLikeMapper;
import top.frewily.mapper.CommentMapper;
import top.frewily.mapper.VideoMapper;
import top.frewily.pojo.Comment;
import top.frewily.pojo.CommentQueryParam;
import top.frewily.pojo.CommentVO;
import top.frewily.pojo.PageResult;
import top.frewily.service.CommentService;

import java.util.List;


@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    // 获取评论列表
    @Override
    public List<CommentVO> getComments(Integer videoId, CommentQueryParam c, Integer currentUserId) {

        PageHelper.startPage(c.getPage(), c.getPageSize());

        // 获取一级评论
        String sortBy = c.getSortBy();
        List<CommentVO> comments = commentMapper.selectByVideoId(videoId, sortBy);

        // 为每个评论获取回复
        for (CommentVO comment : comments) {
            List<CommentVO> replies = commentMapper.selectReplies(comment.getId());
            comment.setReplies(replies);

            // 检查当前用户是否点赞
            if (currentUserId != null) {
                comment.setIsLiked(commentLikeMapper.existsLike(currentUserId, comment.getId())); // 参数顺序已匹配
            }
        }

        return comments;
    }

    @Override
    public Integer countComments(Integer videoId) {
        return commentMapper.countByVideoId(videoId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO addComment(Integer videoId, Integer userId, String content, Integer parentId, Integer replyToUserId) {
        // 检查视频是否存在
        if (videoMapper.getById(videoId) == null) {
            throw new RuntimeException("视频不存在");
        }

        Comment comment = new Comment();
        comment.setVideoId(videoId);
        comment.setUserId(userId);
        comment.setContent(content.trim());
        comment.setParentId(parentId);
        comment.setReplyToUserId(replyToUserId);

        commentMapper.insertComment(comment);

        // 更新视频评论数
        videoMapper.incrementCommentCount(videoId);

        // 返回评论详情
        return commentMapper.selectById(comment.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Integer commentId, Integer userId) {
        return commentMapper.deleteComment(commentId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Integer commentId, Integer userId) {
        if (commentLikeMapper.existsLike(userId, commentId)) {
            return;
        }

        commentLikeMapper.insertLike(userId, commentId);
        commentMapper.incrementLikeCount(commentId);
    }

    @Override
    public Object countLikes(Integer commentId) {
        return commentMapper.countLikes(commentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeComment(Integer userId, Integer commentId) {
        Integer deleted = commentLikeMapper.deleteLike(userId, commentId);

        if (deleted > 0) {
            commentMapper.decrementLikeCount(commentId);
        }
    }

    @Override
    public Object count() {
        return commentMapper.count();
    }

    @Override
    public PageInfo<Comment> superGetComments(CommentQueryParam q, String keyword) {
        PageHelper.startPage(q.getPage(), q.getPageSize());
        List<Comment> comments = commentMapper.selectAllComments(keyword);
        return new PageInfo<>(comments);
    }

    @Override
    public boolean superDeleteComment(Integer commentId) {
        return commentMapper.superDeleteComment(commentId);
    }

}
