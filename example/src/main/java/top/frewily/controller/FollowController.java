package top.frewily.controller;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.frewily.pojo.Follower;
import top.frewily.pojo.Result;
import top.frewily.pojo.User;
import top.frewily.pojo.UserInfoVO;
import top.frewily.service.FollowService;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/user")
public class FollowController {


    @Autowired
    private FollowService followService;

    // 关注实现
    @PostMapping("/follow/{userId}")
    public Result follow(@PathVariable Integer userId, HttpServletRequest request) {
        // 从 request 属性中获取 TokenFilter 放入的用户 ID
        Follower f = new Follower();
        // 用户 ID
        f.setFollowerId(userId);
        Integer Id = (Integer) request.getAttribute("userId");
        if (Id.equals(userId)) {
            return Result.error("不能关注自己");
        }
        if (userId != null) {
            // 被关注者 ID
            f.setFollowingId(Id);
        }
        followService.following(f);
        return Result.success("关注成功");
    }

    // 取消关注实现
    @PostMapping("/unfollow/{userId}")
    public Result unfollow(@PathVariable Integer userId, HttpServletRequest request) {
        // 从 request 属性中获取 TokenFilter 放入的用户 ID
        Follower f = new Follower();
        // 用户 ID
        f.setFollowerId(userId);
        Integer Id = (Integer) request.getAttribute("userId");
        if (Id.equals(userId)) {
            return Result.error("不能取消关注自己");
        }
        if (userId != null) {
            // 被关注者 ID
            f.setFollowingId(Id);
        }
        followService.unfollowing(f);
        return Result.success("取关成功");
    }

    // 获取粉丝列表
    @GetMapping("{userId}/followers")
    public Result getFollowers(@PathVariable Integer userId,
                               @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "20") Integer pageSize) {
        List<UserInfoVO> followers = followService.getFollowers(userId, page, pageSize);
        Integer total = followService.getTotal(userId);
        HashMap<String, Object> map = new HashMap<>();
        map.put("followers", followers);
        map.put("total", total);
        return Result.success(map);
    }

    //获取当前用户粉丝列表
    @GetMapping("/me/followers")
    public Result getMyFollowers(@RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "20") Integer pageSize,
                                 HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<UserInfoVO> followers = followService.getFollowers(userId, page, pageSize);
        Integer total = followService.getTotal(userId);
        HashMap<String, Object> map = new HashMap<>();
        map.put("followers", followers);
        map.put("total", total);
        return Result.success(map);
    }


    // 获取关注列表
    @GetMapping("{userId}/following")
    public Result getFollowing(@PathVariable Integer userId,
                               @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "20") Integer pageSize) {
        List<UserInfoVO> following = followService.getFollowing(userId, page, pageSize);
        Integer total = followService.getTotal(userId);
        HashMap<String, Object> map = new HashMap<>();
        map.put("following", following);
        map.put("total", total);
        return Result.success(map);
    }

    //获取当前用户关注列表
    @GetMapping("/me/following")
    public Result getMyFollowing(@RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "20") Integer pageSize,
                                 HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<UserInfoVO> following = followService.getFollowing(userId, page, pageSize);
        Integer total = followService.getTotal(userId);
        HashMap<String, Object> map = new HashMap<>();
        map.put("following", following);
        map.put("total", total);
        return Result.success(map);
    }

    //检查关注状态
    @GetMapping("/follow/status/{userId}")
    public Result checkFollowStatus(@PathVariable Integer userId, HttpServletRequest request) {
        //HttpServletRequest request 是 Servlet API 中的请求对象，用于获取 HTTP 请求的详细信息。
        Integer Id = (Integer) request.getAttribute("userId");
        if (Id.equals(userId)) {
            return Result.error("不能查看自己关注状态");
        }
        if (userId != null) {
            // 被关注者 ID
            Follower f = new Follower();
            f.setFollowerId(userId);
            f.setFollowingId(Id);
            boolean isFollowed = followService.existsFollow(f);
            HashMap<String, Object> map = new HashMap<>();
            map.put("isFollowed", isFollowed);
            return Result.success(map);
        }
        return null;
    }
    //    执行流程:
    //
    //    客户端请求 → TokenFilter(解析 JWT) → 设置 userId → Controller(获取 userId)
    //                ↓                        ↓
    //    验证 Token 有效性        从 request.getAttribute() 获取
    //                ↓                        ↓
    //    将 userId 放入 request     使用这个 ID 进行业务操作

}
