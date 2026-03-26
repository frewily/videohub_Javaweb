package top.frewily.mapper;


import org.apache.ibatis.annotations.*;
import top.frewily.pojo.Follower;
import top.frewily.pojo.UserInfoVO;

import java.util.List;

@Mapper
public interface FollowMapper {
    // 关注
    @Insert("insert into follows(follower_id, following_id,created_at) values(#{followerId}, #{followingId},#{createAt})")
    void following(Follower f);

    // 判断是否已关注
    //    @Select("select * from follows where follower_id = #{followerId} and following_id = #{followingId}")
    //    boolean existsFollow(Integer followerId, Integer followingId);
    @Select("SELECT COUNT(*) > 0 FROM follows WHERE follower_id = #{followerId} AND following_id = #{followingId}")
    boolean existsFollow(@Param("followerId") Integer followerId, @Param("followingId") Integer followingId);
    //使用 @Param  显式指定参数名，MyBatis 直接用 #{followerId} 和 #{followingId}
    //没有 @Param，MyBatis 无法区分参数  Java 编译后默认不保留参数名（变成 arg0, arg1）

    // select *浪费性能（查了所有字段）SELECT COUNT(*)只返回一个数字，效率高
    //SELECT COUNT(*) > 0  条件判断，返回布尔值
    //MyBatis 自动映射：把 SQL 的布尔结果映射到 Java 的 boolean 返回值


    // 取消关注
    @Delete("delete from follows where follower_id = #{followerId} AND following_id = #{followingId}")
    void unfollowing(Follower f);

    // 获取粉丝列表（使用 PageHelper 分页）
    @Select("SELECT u.id, u.username, u.avatar, u.description " +
            "FROM users u " +
            "INNER JOIN follows f ON u.id = f.follower_id " +
            "WHERE f.following_id = #{userId} " +
            "ORDER BY f.created_at DESC")
    List<UserInfoVO> selectFollowers(@Param("userId") Integer userId);

    // 统计粉丝数
    @Select("SELECT COUNT(*) FROM follows WHERE following_id = #{userId}")
    Integer getTotal(@Param("userId") Integer userId);


    // 获取关注列表（使用 PageHelper 分页）
    @Select("SELECT u.id, u.username, u.avatar, u.description " +
            "FROM users u " +
            "INNER JOIN follows f ON u.id = f.following_id " +
            "WHERE f.follower_id = #{userId} " +
            "ORDER BY f.created_at DESC")
    List<UserInfoVO> selectFollowing(@Param("userId") Integer userId);

}
