package top.frewily.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.frewily.mapper.VideoMapper;
import top.frewily.pojo.PageResult;
import top.frewily.pojo.QueryParam;
import top.frewily.pojo.Video;
import top.frewily.pojo.VideoQueryParam;
import top.frewily.service.VideoService;

import java.util.List;
import java.util.Map;

@Service
public class VideoServiceImpl implements VideoService {

    @Autowired
    private VideoMapper videoMapper;

    @Override
    public PageResult<Video> getVideoList(VideoQueryParam v) {
        //1 设置分页参数
        PageHelper.startPage(v.getPage(), v.getPageSize());
        //2 查询视频列表
        List<Video> videoList = videoMapper.list(v);
        //3 解析查询结果并封装
        Page<Video> p = (Page<Video>) videoList;
        return new PageResult<Video>(p.getTotal(), p.getResult());
    }

    @Override
    public Video getVideoDetail(Integer videoId) {
        return videoMapper.getById(videoId);
    }

    @Override
    public void addVideo(Video video) {
        videoMapper.addVideo(video);
    }

    @Override
    @Transactional
    public void updateVideo(Integer videoId, Integer userId, Map<String, Object> updates) {
        // 1. 检查视频是否存在
        Video video = videoMapper.getById(videoId);
        if (video == null) {
            throw new RuntimeException("视频不存在");
        }
        
        // 2. 检查是否为作者
        if (!video.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权修改此视频");
        }
        
        // 3. 更新字段
        if (updates.containsKey("title")) {
            String title = (String) updates.get("title");
            if (title != null && (title.length() < 5 || title.length() > 80)) {
                throw new RuntimeException("标题长度必须在 5-80 字符之间");
            }
            video.setTitle(title);
        }
        
        if (updates.containsKey("category")) {
            video.setCategory((String) updates.get("category"));
        }
        
        if (updates.containsKey("description")) {
            String description = (String) updates.get("description");
            if (description != null && description.length() > 500) {
                throw new RuntimeException("简介不能超过 500 字");
            }
            video.setDescription(description);
        }
        
        // 4. 执行更新
        videoMapper.updateVideo(video);
    }

    @Override
    @Transactional
    public void deleteVideo(Integer videoId, Integer userId) {
        // 1. 检查视频是否存在
        Video video = videoMapper.getById(videoId);
        if (video == null) {
            throw new RuntimeException("视频不存在");
        }

        // 2. 检查是否为作者
        if (!video.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权修改此视频");
        }
        // 3. 删除视频
        videoMapper.deleteVideo(videoId);
    }

    @Override
    public PageResult<Video> getMyVideos(VideoQueryParam queryParam) {
        // 设置分页参数
        PageHelper.startPage(queryParam.getPage(), queryParam.getPageSize());
        // 查询我的视频列表
        List<Video> videoList = videoMapper.getMyVideos(queryParam);
        // 解析查询结果并封装
        Page<Video> page = (Page<Video>) videoList;
        return new PageResult<>(page.getTotal(), page.getResult());
    }

    @Override
    public PageResult<Video> getVideos(VideoQueryParam queryParam) {
        // 设置分页参数
        PageHelper.startPage(queryParam.getPage(), queryParam.getPageSize());
        // 查询视频列表
        List<Video> videoList = videoMapper.getVideos(queryParam);
        // 解析查询结果并封装
        Page<Video> page = (Page<Video>) videoList;
        return new PageResult<>(page.getTotal(), page.getResult());
    }

    @Override
    public List<Video> getRecommendVideos(Integer page, Integer pageSize) {
        // 设置分页参数
        PageHelper.startPage(page, pageSize);
        return videoMapper.selectByViewCount();
    }

    @Override
    public Integer countRecommendVideos() {
        return videoMapper.countRecommendVideos();
    }

    @Override
    public void addViewCount(Integer videoId) {
        videoMapper.incrementViewCount(videoId);
    }

    @Override
    public Integer getViewCount(Integer videoId) {
        return videoMapper.countViewCount(videoId);
    }

    @Override
    public Object count() {
        return videoMapper.count();
    }

    @Override
    public Object sumViewCount() {
        return videoMapper.sumViewCount();
    }

    @Override
    public Object countByStatus(String reviewing) {
        return videoMapper.countByStatus(reviewing);
    }

    @Override
    public List<Video> getRecentVideos(int i) {
        return videoMapper.getRecentVideos(i);
    }

    @Override
    public List<Video> superGetVideoList(VideoQueryParam q, String keyword, String status, String category) {
        PageHelper.startPage(q.getPage(), q.getPageSize());
        return videoMapper.superGetVideoList(keyword, status, category);
    }

    @Override
    public boolean superUpdateVideo(Integer videoId, Map<String, Object> updates) {
        return videoMapper.superUpdateVideo(videoId, updates);
    }

    @Override
    public boolean superDeleteVideo(Integer videoId) {
        return videoMapper.superDeleteVideo(videoId);
    }

}
