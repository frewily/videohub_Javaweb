package top.frewily.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.frewily.mapper.FavoriteMapper;
import top.frewily.mapper.VideoMapper;
import top.frewily.pojo.PageResult;
import top.frewily.pojo.QueryParam;
import top.frewily.pojo.Video;
import top.frewily.service.FavoriteService;

import java.util.List;


@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private VideoMapper videoMapper;

    @Override
    public PageResult<Video> getFavoriateVideos(QueryParam queryParam) {
        // 设置分页参数
        PageHelper.startPage(queryParam.getPage(), queryParam.getPageSize());
        // 查询收藏视频列表
        List<Video> videoList = favoriteMapper.getFavoriteVideos(queryParam.getUserId());
        // 解析查询结果并封装
        Page<Video> page = (Page<Video>) videoList;
        return new PageResult<>(page.getTotal(), page.getResult());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean favoriteVideo(Integer videoId, Integer userId) {
        //判断视频是否存在
        if (videoMapper.getById(videoId) == null) {
            throw new RuntimeException("视频不存在");
        }

        //判断是否已收藏
        if (favoriteMapper.isFavorite(videoId, userId) == 1) {
            return false; // 已收藏，不抛异常，返回false
        }

        //获取收藏时间
        Long collectTime = System.currentTimeMillis();

        //添加收藏
        favoriteMapper.addFavorite(videoId, userId, collectTime);

        //更新视频收藏数
        videoMapper.incrementFavoriteCount(videoId);
        
        return true; // 成功收藏
    }

    @Override
    public Integer countfavorites(Integer videoId) {
        return favoriteMapper.countfavorites(videoId);
    }

    @Override
    public void unfavoriteVideo(Integer videoId, Integer userId) {
        int deleted = favoriteMapper.deleteFavorite(videoId, userId);

        if (deleted > 0) {
            videoMapper.decrementFavoriteCount(videoId);
        }
    }


}
