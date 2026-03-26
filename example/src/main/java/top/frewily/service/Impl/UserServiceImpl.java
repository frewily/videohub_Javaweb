package top.frewily.service.Impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import top.frewily.mapper.UserMapper;
import top.frewily.pojo.*;
import top.frewily.service.UserService;
import top.frewily.utils.AliyunOSSOperator;
import top.frewily.utils.JwtUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result register(User user) {
        //判断信息是否符合要求，符合要求则返回成功，不符合要求则返回错误信息
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return Result.error("用户名不能为空");
        }else if (user.getEmail() == null || user.getEmail().isEmpty()) {
            return Result.error("邮箱不能为空");
        }else if (user.getPassword() == null || user.getPassword().isEmpty()) {
            return Result.error("密码不能为空");
        }else if (user.getPassword().length() < 6) {
            return Result.error("密码长度不能小于 6");
        }else if (user.getPassword().length() > 20) {
            return Result.error("密码长度不能大于 20");
        }else if (user.getUsername().length() < 3) {
            return Result.error("用户名长度不能小于 3");
        }else if (user.getUsername().length() > 20) {
            return Result.error("用户名长度不能大于 20");
        }
        
        // 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }
        
        // 调用 Mapper 执行插入操作
        int rows = userMapper.register(user);
        return rows > 0 ? Result.success("注册成功") : Result.error("注册失败");
    }

    @Override
    public PageResult<User> page(QueryParam e) {
        //1 设置分页参数
        PageHelper.startPage(e.getPage(), e.getPageSize());
        //2 查询总记录数
        List<User> empList = userMapper.list(e);
        //3 解析查询结果并封装
        Page<User> p = (Page<User>) empList;
        return new PageResult<User>(p.getTotal(), p.getResult());
    }

    @Override
    public LoginInfo login(User user) {
        User u = userMapper.login(user);
        // 登录失败，返回 null
        if (u == null) {
            return null;
        }
            
        // 生成 JWT 令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", u.getId());
        claims.put("username", u.getUsername());
        claims.put("role", u.getRole());
        String jwt = JwtUtils.generateToken(claims);
        return new LoginInfo(u.getId(), u.getUsername(), u.getUsername(), jwt, u.getRole());
    }

    @Override
    public UserInfoVO getUserInfo(Integer userId) {
        return userMapper.getUserInfo(userId);
    }

    @Override
    public boolean updateUserInfo(UserInfoVO userInfo) {
        userMapper.updateUserInfo(userInfo);
        return true;
    }

    @Override
    public String updateAvatar(Integer userId, MultipartFile avatar) {
        // 1. 校验文件是否为空
        if (avatar == null || avatar.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        
        // 2. 校验文件大小（5MB = 5 * 1024 * 1024 bytes）
        long maxSize = 5 * 1024 * 1024;
        if (avatar.getSize() > maxSize) {
            throw new RuntimeException("文件大小超过 5MB 限制");
        }
        
        // 3. 校验文件格式（支持 jpg/png/gif）
        String originalFilename = avatar.getOriginalFilename();
        if (originalFilename == null || !originalFilename.matches(".*\\.(jpg|jpeg|png|gif)$")) {
            throw new RuntimeException("文件格式不支持，仅支持 jpg/png/gif 格式");
        }
        
        try {
            // 4. 上传到阿里云 OSS
            byte[] content = avatar.getBytes();
            String avatarUrl = aliyunOSSOperator.upload(content, originalFilename);
            
            // 5. 更新数据库中的用户头像
            UserInfoVO userInfo = new UserInfoVO();
            userInfo.setId(userId);
            userInfo.setAvatar(avatarUrl);
            userMapper.updateUserInfo(userInfo);
            
            return avatarUrl;
        } catch (Exception e) {
            throw new RuntimeException("头像上传失败：" + e.getMessage());
        }
    }

    @Override
    public boolean CheckPassword(Integer userId, String oldPassword) {
        String password =userMapper.CheckPassword(userId, oldPassword);
        return Objects.equals(password, oldPassword);
    }

    @Override
    public void updatePassword(Integer userId, String newPassword) {
        userMapper.updatePassword(userId, newPassword);
    }

    @Override
    public Object count() {
        return userMapper.count();
    }

    @Override
    public List<User> getRecentUsers(int i) {
        return userMapper.getRecentUsers(i);
    }

    @Override
    public List<UserInfoVO> getUsers(Integer page, Integer pageSize, String keyword, String role, String status) {
        PageHelper.startPage(page, pageSize);
        return userMapper.getUsers(keyword, role, status);
    }

    @Override
    public Integer countUsers(String keyword, String role, String status) {
        return userMapper.countUsers(keyword, role, status);
    }

    @Override
    public boolean updateUser(UserInfoVO userInfo, Integer userId) {
        return userMapper.updateUser(userInfo, userId);
    }

    @Override
    public boolean deleteUser(Integer userId) {
        return userMapper.deleteUser(userId);
    }

    @Override
    public boolean updateUserStatus(Integer userId, String status) {
        return userMapper.updateUserStatus(userId, status);
    }

    @Override
    public boolean updateUserRole(Integer userId, String role) {
        return userMapper.updateUserRole(userId, role);
    }

}
