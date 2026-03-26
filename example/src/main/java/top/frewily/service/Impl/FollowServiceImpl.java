package top.frewily.service.Impl;

import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.frewily.mapper.FollowMapper;
import top.frewily.pojo.Follower;
import top.frewily.pojo.UserInfoVO;
import top.frewily.service.FollowService;

import java.util.List;

@Service
@Slf4j
public class FollowServiceImpl implements FollowService {


    @Autowired
    private FollowMapper followMapper;

    @Override
    public void following(Follower f) {
        // 检查是否已关注
        if (followMapper.existsFollow(f.getFollowerId(), f.getFollowingId())){
            return;
        }
        //设置关注的时间
        f.setCreatedAt(java.time.LocalDateTime.now());
        log.info("添加关注关系：{}", f);
        followMapper.following(f);
    }

    @Override
    public void unfollowing(Follower f) {
        log.info("取消关注关系：{}", f);
        followMapper.unfollowing(f);
    }

    @Override
    public List<UserInfoVO> getFollowers(Integer userId, Integer page, Integer pageSize) {
        // 使用 PageHelper 分页
        PageHelper.startPage(page, pageSize);
        return followMapper.selectFollowers(userId);
    }

    @Override
    public Integer getTotal(Integer userId) {
        return followMapper.getTotal(userId);
    }

    @Override
    public List<UserInfoVO> getFollowing(Integer userId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        return followMapper.selectFollowing(userId);
    }

    @Override
    public boolean existsFollow(Follower f) {
        return followMapper.existsFollow(f.getFollowerId(), f.getFollowingId());
    }
}
