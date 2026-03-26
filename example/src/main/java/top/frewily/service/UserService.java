package top.frewily.service;

import org.springframework.web.multipart.MultipartFile;
import top.frewily.pojo.*;

import java.util.List;

public interface UserService {

    // 分页查询
    Result register(User user);

    // 用户注册
    PageResult<User> page(QueryParam e);

    // 用户登录
    LoginInfo login(User user);

    // 获取当前登录用户信息
    UserInfoVO getUserInfo(Integer userId);

    // 修改用户信息
    boolean updateUserInfo(UserInfoVO userInfo);

    // 更新用户头像
    String updateAvatar(Integer userId, MultipartFile avatar);

    // 检查密码
    boolean CheckPassword(Integer userId, String oldPassword);

    // 更新密码
    void updatePassword(Integer userId, String newPassword);

    // 获取用户数量
    Object count();

    // 获取最新用户
    List<User> getRecentUsers(int i);

    // 获取用户列表
    List<UserInfoVO> getUsers(Integer page, Integer pageSize, String keyword, String role, String status);

    // 获取指定用户数量
    Integer countUsers(String keyword, String role, String status);

    // 修改用户信息
    boolean updateUser(UserInfoVO userInfo, Integer userId);

    // 删除用户
    boolean deleteUser(Integer userId);

    // 修改用户状态
    boolean updateUserStatus(Integer userId, String status);

    // 修改用户角色
    boolean updateUserRole(Integer userId, String role);
}
