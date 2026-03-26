package top.frewily.controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.frewily.pojo.*;
import top.frewily.service.UserService;
import top.frewily.service.VideoService;

import java.util.List;
import java.util.Objects;

// 日志
@Slf4j
//公共路径
@RequestMapping("/user")
@RestController
//封装了RequestBody和Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private VideoService videoService;

    //分页查询
    @GetMapping("/list")
    public Result page(QueryParam e) {//默认值
        log.info("分页查询：{}", e);
        PageResult<User> pageResult = userService.page(e);
        return Result.success(pageResult);
    }

    // 获取当前登录用户信息
    @GetMapping("/info")
    public Result info(HttpServletRequest request) {
        // 从请求头获取当前用户ID（通过拦截器/过滤器解析token后存入）
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        UserInfoVO userInfo = userService.getUserInfo(userId);
        return Result.success(userInfo);
    }

    // 获取指定用户信息
    @GetMapping("/{userId}")
    public Result getUserInfo(@PathVariable Integer userId) {
        UserInfoVO userInfo = userService.getUserInfo(userId);
        return Result.success(userInfo);
    }

    // 修改用户信息
    @PutMapping("/info")
    public Result updateUserInfo(@RequestBody UserInfoVO userInfo) {
        log.info("修改用户信息：{}", userInfo);
        boolean success = userService.updateUserInfo(userInfo);
        if (success) {
            return Result.success();
        } else {
            return Result.error("修改失败");
        }
    }

    // 获取用户视频列表
    @GetMapping("/me/videos")
    public Result getMyVideos(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                              @RequestParam(value = "pageSize", required = false, defaultValue = "12") Integer pageSize,
                              @RequestParam(value = "status", required = false) String status,
                              HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        VideoQueryParam queryParam = new VideoQueryParam();
        queryParam.setPage(page);
        queryParam.setPageSize(pageSize);
        queryParam.setAuthorId(userId);
        queryParam.setStatus(status);
        
        PageResult<Video> result = videoService.getMyVideos(queryParam);
        return Result.success(result);
    }

    //获取指定用户的视频列表
    @GetMapping("/{userId}/videos")
    public Result getVideos(@PathVariable Integer userId,
                           @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                           @RequestParam(value = "pageSize", required = false, defaultValue = "12") Integer pageSize,
                           @RequestParam(value = "status", required = false) String status) {
        VideoQueryParam queryParam = new VideoQueryParam();
        queryParam.setPage(page);
        queryParam.setPageSize(pageSize);
        queryParam.setAuthorId(userId);
        queryParam.setStatus(status);
        PageResult<Video> result = videoService.getVideos(queryParam);
        return Result.success(result);
    }

    //更新用户头像
    @PostMapping("/avatar")
    public Result updateAvatar(@RequestParam("avatar") MultipartFile avatar, HttpServletRequest request) {
        // 从请求头获取当前用户ID
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        log.info("更新用户头像，userId: {}, fileName: {}", userId, avatar.getOriginalFilename());
        
        String avatarUrl = userService.updateAvatar(userId, avatar);
        return Result.success(new AvatarResult(avatarUrl));
    }
    //MultipartFile 是 Spring Framework 提供的一个接口类，专门用于处理 HTTP 文件上传。
    //这里的作用是接收前端通过 multipart/form-data 表单上传的文件数据。

    //更改用户密码
    @PutMapping("/password")
    public Result updatePassword(@PathVariable String oldPassword,
                                 @PathVariable String newPassword,
                                 HttpServletRequest request) {
        // 从请求头获取当前用户ID
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }

        //检查旧密码是否正确
        boolean success = userService.CheckPassword(userId, oldPassword);
        if (!success) {
            return Result.error("旧密码错误");
        }

        //检查新密码是否与旧密码相同
        if(Objects.equals(oldPassword, newPassword)){
            return Result.error("新密码不能与旧密码相同");
        }

        //更新密码
        userService.updatePassword(userId, newPassword);
        return Result.success();

    }

    //退出登录
    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        // 从请求头获取当前用户ID
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        // 删除用户登录信息
        request.getSession().removeAttribute("userId");
        return Result.success();
    }
}
