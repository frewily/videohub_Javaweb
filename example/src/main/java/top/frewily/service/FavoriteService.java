package top.frewily.service;

import top.frewily.pojo.PageResult;
import top.frewily.pojo.QueryParam;
import top.frewily.pojo.Video;

public interface FavoriteService {
    // 获取收藏的视频
    PageResult<Video> getFavoriateVideos(QueryParam queryParam);

    // 收藏视频，返回操作结果：true=收藏成功，false=已收藏
    boolean favoriteVideo(Integer videoId, Integer userId);

    // 获取收藏数量
    Integer countfavorites(Integer videoId);

    // 取消收藏
    void unfavoriteVideo(Integer videoId, Integer userId);
}
