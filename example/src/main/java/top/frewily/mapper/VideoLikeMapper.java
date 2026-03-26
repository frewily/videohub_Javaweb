package top.frewily.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface VideoLikeMapper {

    // 检查是否已经点赞
    boolean isLiked(@Param("videoId")Integer videoId, @Param("userId")Integer userId);

    // 插入点赞记录
    void insertLike(@Param("userId")Integer userId, @Param("videoId")Integer videoId, Long likeTime);

    // 删除点赞记录
    int deleteLike(@Param("userId")Integer userId, @Param("videoId")Integer videoId);
}
