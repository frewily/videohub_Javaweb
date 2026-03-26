package top.frewily.service;

public interface VideoLikeService {
    // 点赞视频
    void likeVideo(Integer videoId, Integer userId);

    // 获取点赞数
    Integer countLikes(Integer videoId);

    // 取消点赞
    void unlike(Integer videoId, Integer userId);

    // 检查是否已经点赞
    boolean isLiked(Integer userId, Integer videoId);
}
