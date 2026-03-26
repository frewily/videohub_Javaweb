package top.frewily.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 令牌操作工具类
 */
public class JwtUtils {

    // JWT 签名密钥
    private static final String SECRET_KEY = "itcast";

    // 令牌过期时间：12 小时（以毫秒为单位）
    private static final long EXPIRATION_TIME = 12 * 60 * 60 * 1000;

    /**
     * 生成 JWT 令牌
     * 
     * @param claims 自定义声明数据
     * @return 生成的 JWT 令牌字符串
     */
    public static String generateToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + EXPIRATION_TIME);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    /**
     * 生成 JWT 令牌（简化版）
     * 
     * @param id 用户 ID
     * @param username 用户名
     * @return 生成的 JWT 令牌字符串
     */
    public static String generateToken(Integer id, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        claims.put("username", username);
        return generateToken(claims);
    }

    /**
     * 解析 JWT 令牌
     * 
     * @param token JWT 令牌字符串
     * @return Claims 对象，包含令牌中的声明数据
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从令牌中获取指定声明的值
     * 
     * @param token JWT 令牌字符串
     * @param key 声明的键
     * @return 声明的值
     */
    public static Object getClaimValue(String token, String key) {
        Claims claims = parseToken(token);
        return claims.get(key);
    }

    /**
     * 验证令牌是否有效
     * 
     * @param token JWT 令牌字符串
     * @return true 表示令牌有效，false 表示令牌无效或已过期
     */
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
