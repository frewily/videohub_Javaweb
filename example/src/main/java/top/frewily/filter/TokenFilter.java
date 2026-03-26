package top.frewily.filter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.annotation.WebFilter;
import top.frewily.utils.JwtUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
//@WebFilter("/*")//拦截所有请求
//public class TokenFilter implements Filter {
//
//    @Override
//    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
//
//        HttpServletRequest request = (HttpServletRequest) servletRequest;
//        HttpServletResponse response = (HttpServletResponse) servletResponse;
//
//        //1 获取请求路径
//
//        String path = request.getRequestURI();
//        //2 判断请求路径是否为登录路径 如果包含/ login, 则放行
//
//        if (path.contains("/login")) {
//            log.info("登录操作，放行");
//            filterChain.doFilter(request, response);
//            return;
//        }
//        //3 获取请求头中的令牌
//
//        String token = request.getHeader("token");
//        //4 验证令牌是否存在，如果不存在，则返回401
//
//        if (token == null || token.isEmpty()) {
//            log.info("令牌不存在，返回401");
//            response.setStatus(401);
//            return;
//        }
//        //5 验证令牌是否正确，如果正确，则放行，如果错误，则返回401
//
//        if (!JwtUtils.validateToken(token)) {
//            log.info("令牌错误，返回401");
//            response.setStatus(401);
//            return;
//        }
//        filterChain.doFilter(request, response);
//
//    }
//
//
//}
@WebFilter("/*")
public class TokenFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String path = request.getRequestURI();
        System.out.println("===== TokenFilter 执行 ===== 路径: " + path);

        if (path.contains("/login") || path.contains("/register")) {
            System.out.println("===== 登录/注册，放行 =====");
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        System.out.println("===== Authorization 头: " + authHeader);

        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        if (token == null || token.isEmpty()) {
            System.out.println("===== token 为空，返回401 =====");
            response.setStatus(401);
            return;
        }

        System.out.println("===== token: " + token);

        if (!JwtUtils.validateToken(token)) {
            System.out.println("===== token 验证失败 =====");
            response.setStatus(401);
            return;
        }

        Claims claims = JwtUtils.parseToken(token);
        Integer userId = claims.get("id", Integer.class);
        System.out.println("===== 解析出的 userId: " + userId);

        request.setAttribute("userId", userId);

        filterChain.doFilter(request, response);
    }
}