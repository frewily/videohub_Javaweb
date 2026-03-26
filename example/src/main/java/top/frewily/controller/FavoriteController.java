package top.frewily.controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.frewily.pojo.PageResult;
import top.frewily.pojo.QueryParam;
import top.frewily.pojo.Result;
import top.frewily.pojo.Video;
import top.frewily.service.FavoriteService;

import java.util.HashMap;
import java.util.Map;


// 日志
@Slf4j
//公共路径
@RequestMapping
@RestController
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    //获取当前用户的收藏列表
    @GetMapping("/user/me/favorites")
    public Result getMyFavorites(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                                 @RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer pageSize,
                                 HttpServletRequest request){
        QueryParam queryParam = new QueryParam();
        queryParam.setPage(page);
        queryParam.setPageSize(pageSize);
        queryParam.setUserId((Integer) request.getAttribute("userId"));
        PageResult<Video> result = favoriteService.getFavoriateVideos(queryParam);
        return Result.success(result);
    }

    //获取指定用户的收藏列表
    @GetMapping("/user/{userId}/favorites")
    public Result getFavorites(@PathVariable Integer userId,
                               @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                               @RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer pageSize){
        QueryParam queryParam = new QueryParam();
        queryParam.setPage(page);
        queryParam.setPageSize(pageSize);
        queryParam.setUserId(userId);
        PageResult<Video> result = favoriteService.getFavoriateVideos(queryParam);
        return Result.success(result);
    }

    //添加收藏
    @PostMapping("/videos/{videoId}/favorite")
    public Result addFavorite(@PathVariable Integer videoId, HttpServletRequest request){
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }

        boolean success = favoriteService.favoriteVideo(videoId, userId);
        if (!success) {
            return Result.warn("该视频已收藏");
        }
        
        // 返回新的收藏数
        Integer favoriteCount = favoriteService.countfavorites(videoId);
        Map<String, Object> data = new HashMap<>();
        data.put("favoriteCount", favoriteCount);
        return Result.success(data);
    }

    //取消收藏
    @PostMapping("/videos/{videoId}/unfavorite")
    public Result removeFavorite(@PathVariable Integer videoId, HttpServletRequest request){
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }

        favoriteService.unfavoriteVideo(videoId, userId);

        // 获取新的收藏数
        Integer favoriteCount = favoriteService.countfavorites(videoId);
        Map<String, Object> data = new HashMap<>();
        data.put("favoriteCount", favoriteCount);

        return Result.success(data);
    }
}
