package top.frewily.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.frewily.mapper.VideoLikeMapper;
import top.frewily.mapper.VideoMapper;
import top.frewily.service.VideoLikeService;


@Service
public class VideoLikeServiceImpl implements VideoLikeService {

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private VideoLikeMapper videoLikeMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeVideo(Integer videoId, Integer userId) {
        //检查视频是否存在
        if (videoMapper.getById(videoId) == null) {
            throw new RuntimeException("视频不存在");
        }
        // 检查是否已经点赞，如果是则取消点赞
        if (videoLikeMapper.isLiked(videoId, userId)) {
            unlike(videoId, userId);
            return;
        }
        //获取点赞时的时间
        long likeTime = System.currentTimeMillis();

        // 插入点赞记录
        videoLikeMapper.insertLike(userId, videoId, likeTime);

        // 更新视频点赞数
        videoMapper.incrementLikeCount(videoId);
    }

    @Override
    public Integer countLikes(Integer videoId) {
        return videoMapper.countLikes(videoId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Integer videoId, Integer userId) {
        int deleted = videoLikeMapper.deleteLike(userId, videoId);

        if (deleted > 0) {
            videoMapper.decrementLikeCount(videoId);
        }
    }

    @Override
    public boolean isLiked(Integer userId, Integer videoId) {
        return videoLikeMapper.isLiked(videoId, userId);
    }
}
