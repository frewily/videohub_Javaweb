package top.frewily.mapper;


import org.apache.ibatis.annotations.*;
import top.frewily.pojo.QueryParam;
import top.frewily.pojo.User;
import top.frewily.pojo.UserInfoVO;
import top.frewily.pojo.Video;

import java.util.List;

@Mapper
public interface UserMapper {
    // 注册
    @Options(useGeneratedKeys = true, keyProperty = "id")
    //使用数据库生成的主键，keyproperty 指定往对象中的哪个属性封装主键   主键返回
    @Insert("insert into users (username, email, password) values (#{username}, #{email}, #{password})")
    int register(User user);

    // 根据用户名查询用户
    @Select("select * from users where username = #{username}")
    User findByUsername(@Param("username") String username);

    // 登录
    @Select("select * from users where username = #{username} and password = #{password}")
    User login(User user);

    // 获取用户信息
    @Select("select id, username, email, avatar, description, role, status, video_count, follower_count, following_count, like_count, created_at from users where id = #{userId}")
    UserInfoVO getUserInfo(@Param("userId") Integer userId);

    // 根据 ID 获取用户
    @Select("select id, username, email, avatar, description, role, status from users where id = #{id}")
    User selectById(Integer id);

    // 分页查询
    @Select("select id, username, email, avatar, description, video_count, follower_count, following_count, like_count, created_at from users")
    List<User> list(QueryParam e);

    // 更新用户信息
    void updateUserInfo(UserInfoVO userInfo);

    // 获取视频列表
    @Select("select id, title, description, thumbnail, video_url, created_at from videos where user_id = #{userId}")
    List<Video> getVideoList(@Param("userId") Integer userId);

    // 检查密码
    String CheckPassword(@Param("userId") Integer userId, @Param("oldPassword") String oldPassword);

    // 修改密码
    void updatePassword(@Param("userId") Integer userId, @Param("newPassword") String newPassword);

    // 统计用户数
    Object count();

    // 获取最新用户
    List<User> getRecentUsers(int i);

    // 获取用户列表
    List<UserInfoVO> getUsers(@Param("keyword") String keyword, @Param("role") String role, @Param("status") String status);

    // 统计用户数
    Integer countUsers(@Param("keyword") String keyword, @Param("role")String role, @Param("status")String status);

    // 更新用户
    boolean updateUser(@ Param("userInfo")UserInfoVO userInfo, @ Param("userId")Integer userId);

    // 删除用户
    boolean deleteUser(Integer userId);

    // 更新用户状态
    boolean updateUserStatus(Integer userId, String status);

    // 更新用户角色
    boolean updateUserRole(Integer userId, String role);
}
