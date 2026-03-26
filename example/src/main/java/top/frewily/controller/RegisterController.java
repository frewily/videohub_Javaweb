package top.frewily.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.frewily.pojo.Result;
import top.frewily.pojo.User;
import top.frewily.service.UserService;

// 日志
@Slf4j
//公共路径
@RequestMapping("/user")
@RestController
public class RegisterController {

    @Autowired
    private UserService userService;

    //用户注册
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        log.info("用户注册：{}", user);
        Result r = userService.register(user);
        return Result.success(r);
    }

}
