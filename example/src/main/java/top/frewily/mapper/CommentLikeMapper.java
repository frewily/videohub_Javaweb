package top.frewily.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CommentLikeMapper {
    // 检查当前用户是否点赞
    Boolean existsLike(@Param("userId")Integer userId, @Param("commentId")Integer commentId);

    // 点赞
    void insertLike(@Param("userId")Integer userId, @Param("commentId")Integer commentId);

    // 取消点赞
    Integer deleteLike(@Param("userId")Integer userId, @Param("commentId")Integer commentId);
}
