package top.frewily.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import top.frewily.pojo.Video;

import java.util.List;

@Mapper
public interface FavoriteMapper {
    // 获取收藏视频列表
    List<Video> getFavoriteVideos(@Param("userId") Integer userId);

    // 检查是否已收藏
    int isFavorite(@Param("videoId")Integer videoId, @Param("userId")Integer userId);

    // 收藏视频
    void addFavorite(@Param("videoId")Integer videoId, @Param("userId")Integer userId, @Param("favoriteTime") Long favoriteTime);

    // 获取收藏数量
    Integer countfavorites(Integer videoId);

    // 取消收藏
    int deleteFavorite(@Param("videoId")Integer videoId, @Param("userId") Integer userId);
}
