package top.frewily.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.frewily.mapper.FavoriteMapper;
import top.frewily.mapper.VideoLikeMapper;
import top.frewily.pojo.PageResult;
import top.frewily.pojo.Result;
import top.frewily.pojo.Video;
import top.frewily.pojo.VideoQueryParam;
import top.frewily.service.VideoService;
import top.frewily.utils.AliyunOSSOperator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 日志
@Slf4j
//公共路径
@RequestMapping("/videos")
@RestController
//封装了 RequestBody 和 Controller

public class VideoController {

    @Autowired
    private VideoService videoService;

    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

    @Autowired
    private VideoLikeMapper videoLikeMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    // 获取视频列表
    @GetMapping
    public Result getVideoList(VideoQueryParam videoQueryParam) {
        PageResult<Video> result = videoService.getVideoList(videoQueryParam);
        return Result.success(result);
    }

    //获取推荐视频
    @GetMapping("/recommend")
    public Result getRecommendVideos(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                                     @RequestParam(value = "pageSize", required = false, defaultValue = "12") Integer pageSize) {
        log.info("获取推荐视频 - page:{}, pageSize:{}", page, pageSize);
        List<Video> videos = videoService.getRecommendVideos(page, pageSize);
        Integer total = videoService.countRecommendVideos();

        Map<String, Object> data = new HashMap<>();
        data.put("rows", videos);
        data.put("total", total);
        return Result.success(data);
    }

    // 获取视频详情
    @GetMapping("/{videoId}")
    public Result getVideoDetail(@PathVariable Integer videoId, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        // 获取视频详情
        Video video = videoService.getVideoDetail(videoId);

        // 检查当前用户是否已点赞和收藏
        if (userId != null) {
            boolean isLiked = videoLikeMapper.isLiked(videoId, userId);
            int isFavorited = favoriteMapper.isFavorite(videoId, userId);

            video.setIsLiked(isLiked);
            video.setIsFavorited(isFavorited > 0);
        } else {
            video.setIsLiked(false);
            video.setIsFavorited(false);
        }

        return Result.success(video);
    }

    // 添加视频
    @PostMapping("/upload")
    public Result addVideo(@RequestParam("title") String title,
                           @RequestParam(value = "description", required = false) String description,
                           @RequestParam(value = "cover", required = false) MultipartFile coverFile,
                           @RequestParam(value = "video", required = false) MultipartFile videoFile,
                           @RequestParam(value = "duration", required = false) Integer duration,
                           @RequestParam(value = "category", required = false) String category,
                           @RequestParam(value = "tags", required = false) String tags,
                           HttpServletRequest request) throws Exception {
        log.info("添加视频 - title:{}, duration:{}, category:{}", title, duration, category);
        
        Video video = new Video();
        video.setTitle(title);
        video.setDescription(description);
        video.setDuration(duration);
        video.setCategory(category);
        video.setTags(tags);
        
        // 从 request 属性中获取 TokenFilter 放入的用户 ID
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId != null) {
            video.setAuthorId(userId);
        }
        
        // 设置视频状态为审核中
        video.setStatus("reviewing");
        
        // 处理封面文件上传到 OSS
        if (!coverFile.isEmpty()) {
            String coverUrl = aliyunOSSOperator.upload(coverFile.getBytes(), coverFile.getOriginalFilename());
            video.setCover(coverUrl);
            log.info("封面上传成功：{}", coverUrl);
        }
        
        // 处理视频文件上传到 OSS
        if (!videoFile.isEmpty()) {
            String filePath = aliyunOSSOperator.upload(videoFile.getBytes(), videoFile.getOriginalFilename());
            // 生成完整的 OSS URL
            String ossUrl = "https://java-ai-2026-2-20.oss-cn-beijing.aliyuncs.com/" + filePath;
            // 清理 URL 中的非法字符并替换为自定义域名
            String videoUrl = ossUrl.replace("`", "").trim()
                                    .replace("https://java-ai-2026-2-20.oss-cn-beijing.aliyuncs.com", "https://video.frewily.top");
            video.setVideoUrl(videoUrl);
            log.info("视频上传成功：{}", videoUrl);
        }
        
        videoService.addVideo(video);

        Map<String, Object> data = new HashMap<>();
        data.put("id", video.getId());
        return Result.success(data);
    }

    // 修改视频
    @PutMapping("/{videoId}")
    public Result updateVideo(@PathVariable Integer videoId,
                              @RequestBody Map<String, Object> updates,
                              HttpServletRequest request) {
        log.info("更新视频 - videoId:{}, updates:{}", videoId, updates);
        
        // 从 request 属性中获取 TokenFilter 放入的用户 ID
        Integer userId = (Integer) request.getAttribute("userId");
        
        videoService.updateVideo(videoId, userId, updates);
        return Result.success();
    }

    // 删除视频
    @DeleteMapping("/{videoId}")
    public Result deleteVideo(@PathVariable Integer videoId, HttpServletRequest request) {
        log.info("删除视频 - videoId:{}", videoId);

        // 从 request 属性中获取 TokenFilter 放入的用户 ID
        Integer userId = (Integer) request.getAttribute("userId");

        videoService.deleteVideo(videoId, userId);
        return Result.success();
    }

    // 获取我的视频
    @GetMapping("/my")
    public Result getMyVideos(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                              @RequestParam(value = "pageSize", required = false, defaultValue = "12") Integer pageSize,
                              @RequestParam(value = "status", required = false) String status,
                              HttpServletRequest request) {
        log.info("获取我的视频 - page:{}, pageSize:{}, status:{}", page, pageSize, status);
        
        // 从 request 属性中获取 TokenFilter 放入的用户 ID
        Integer userId = (Integer) request.getAttribute("userId");
        
        VideoQueryParam queryParam = new VideoQueryParam();
        queryParam.setPage(page);
        queryParam.setPageSize(pageSize);
        queryParam.setAuthorId(userId);
        queryParam.setStatus(status);
        
        PageResult<Video> result = videoService.getMyVideos(queryParam);
        return Result.success(result);
    }

    //获取分类视频
    @GetMapping("/category/{category}")
    public Result getCategoryVideos(@PathVariable String category,
                                    @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                                    @RequestParam(value = "pageSize", required = false, defaultValue = "12") Integer pageSize) {
        //@PathVariable的位置在URL 路径中（{} 占位符）来源于路径本身
        //@RequestParam的位置在URL ？后面的参数（key=value）来源于路径中问号后面的参数
        log.info("获取分类视频 - category:{}, page:{}, pageSize:{}", category, page, pageSize);

        VideoQueryParam queryParam = new VideoQueryParam();
        queryParam.setPage(page);
        queryParam.setPageSize(pageSize);
        queryParam.setCategory(category);
        PageResult<Video> result = videoService.getVideos(queryParam);
        return Result.success(result);
    }

    //搜索视频
    @GetMapping("/search")
    public Result searchVideos(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                               @RequestParam(value = "pageSize", required = false, defaultValue = "12") Integer pageSize,
                               @RequestParam(value = "keyword") String keyword,
                               @RequestParam(value = "sortBy", required = false,defaultValue = "relevance") String sortBy){
        log.info("搜索视频 - keyword:{}, page:{}, pageSize:{}, sortBy:{}", keyword, page, pageSize, sortBy);
        VideoQueryParam queryParam = new VideoQueryParam();
        queryParam.setPage(page);
        queryParam.setPageSize(pageSize);
        queryParam.setKeyword(keyword);
        queryParam.setSortBy(sortBy);
        PageResult<Video> result = videoService.getVideos(queryParam);
        return Result.success(result);
    }

    //增加播放量
    @PostMapping("/{videoId}/view")
    public Result addViewCount(@PathVariable Integer videoId) {
        log.info("增加播放量 - videoId:{}", videoId);
        videoService.addViewCount(videoId);

        //获取总播放量
        Integer viewCount = videoService.getViewCount(videoId);
        Map<String, Object> data = new HashMap<>();
        data.put("viewCount", viewCount);
        return Result.success(data);
    }


}
