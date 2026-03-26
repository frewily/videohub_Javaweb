package top.frewily.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.frewily.pojo.LoginInfo;
import top.frewily.pojo.Result;
import top.frewily.pojo.User;
import top.frewily.service.UserService;

// 日志
@Slf4j
//公共路径
@RequestMapping("/user")
@RestController
public class LoginController {

    @Autowired
    private UserService userService;

    //用户登录
    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        LoginInfo loginInfo = userService.login(user);
        if(loginInfo != null){
            return Result.success(loginInfo);
        }
        else{
            return Result.error("用户名或密码错误");
        }
    }
}
