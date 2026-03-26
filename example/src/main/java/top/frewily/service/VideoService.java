package top.frewily.service;

import top.frewily.pojo.PageResult;
import top.frewily.pojo.QueryParam;
import top.frewily.pojo.Video;
import top.frewily.pojo.VideoQueryParam;

import java.util.List;
import java.util.Map;

public interface VideoService {
    // 获取视频列表
    PageResult<Video> getVideoList(VideoQueryParam videoQueryParam);

    // 获取视频详情
    Video getVideoDetail(Integer videoId);

    // 添加视频
    void addVideo(Video video);

    // 更新视频信息
    void updateVideo(Integer videoId, Integer userId, Map<String, Object> updates);

    // 删除视频
    void deleteVideo(Integer videoId, Integer userId);

    // 获取我的视频
    PageResult<Video> getMyVideos(VideoQueryParam queryParam);

    // 获取指定用户视频列表
    PageResult<Video> getVideos(VideoQueryParam queryParam);

    // 获取推荐视频
    List<Video> getRecommendVideos(Integer page, Integer pageSize);

    // 获取推荐视频总数
    Integer countRecommendVideos();

    // 添加视频播放数
    void addViewCount(Integer videoId);

    // 获取视频播放数
    Integer getViewCount(Integer videoId);

    // 获取视频点赞数
    Object count();

    // 获取视频总播放数
    Object sumViewCount();

    // 获取待审核视频数量
    Object countByStatus(String reviewing);

    // 获取最新视频
    List<Video> getRecentVideos(int i);

    // 获取视频列表(条件查询)
    List<Video> superGetVideoList(VideoQueryParam q, String keyword, String status, String category);

    // 更新视频信息(条件)
    boolean superUpdateVideo(Integer videoId, Map<String, Object> updates);

    // 删除视频(条件)
    boolean superDeleteVideo(Integer videoId);
}
