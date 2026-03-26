package top.frewily.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import top.frewily.pojo.QueryParam;
import top.frewily.pojo.Video;
import top.frewily.pojo.VideoQueryParam;

import java.util.List;
import java.util.Map;

@Mapper
public interface VideoMapper {

    // 获取视频列表
    List<Video> list(VideoQueryParam v);

    // 获取视频详情
    Video getById(@Param("videoId") Integer videoId);

    // 添加视频
    void addVideo(Video video);

    // 更新视频信息
    void updateVideo(Video video);

    // 删除视频
    void deleteVideo(@Param("videoId") Integer videoId);

    // 获取我的视频
    List<Video> getMyVideos(VideoQueryParam queryParam);

    // 获取指定用户视频列表
    List<Video> getVideos(VideoQueryParam queryParam);

    // 获取最热视频列表
    List<Video> selectByViewCount();

    // 获取推荐视频总数
    Integer countRecommendVideos();

    //更新点赞数据
    void incrementLikeCount(Integer videoId);

    // 获取点赞数
    Integer countLikes(Integer videoId);

    // 减少点赞数
    void decrementLikeCount(Integer videoId);

    // 更新收藏数据
    void incrementFavoriteCount(Integer videoId);

    // 减少收藏数
    void decrementFavoriteCount(Integer videoId);

    // 增加播放数
    void incrementViewCount(Integer videoId);

    // 获取播放数
    Integer countViewCount(Integer videoId);

    //更新视频评论数
    void incrementCommentCount(Integer videoId);

    // 获取视频评论数
    Object count();

    // 获取视频播放数
    Object sumViewCount();

    // 获取待审核视频数量
    Object countByStatus(String reviewing);

    // 获取最新视频
    List<Video> getRecentVideos(int i);

    //获取视频列表(条件查询)
    List<Video> superGetVideoList(String keyword, String status, String category);

    //更新视频信息(条件)
    boolean superUpdateVideo(Integer videoId, Map<String, Object> updates);

    // 删除视频
    boolean superDeleteVideo(Integer videoId);
}
