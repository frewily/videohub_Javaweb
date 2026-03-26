package top.frewily.service;

import top.frewily.pojo.Follower;
import top.frewily.pojo.UserInfoVO;

import java.util.List;

public interface FollowService {
    //关注
    void following(Follower f);
    //取消关注
    void unfollowing(Follower f);
    //获取粉丝列表
    List<UserInfoVO> getFollowers(Integer userId, Integer page, Integer pageSize);
    //获取粉丝总数
    Integer getTotal(Integer userId);
    //获取关注列表
    List<UserInfoVO> getFollowing(Integer userId, Integer page, Integer pageSize);
    //判断是否已关注
    boolean existsFollow(Follower f);
}
