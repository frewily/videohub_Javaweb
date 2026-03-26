package top.frewily.mapper;

import org.apache.ibatis.annotations.*;
import top.frewily.pojo.Report;

import java.util.List;

@Mapper
public interface ReportMapper {

    @Insert("INSERT INTO reports (reporter_id, target_type, target_id, reason, description) " +
            "VALUES (#{reporterId}, #{targetType}, #{targetId}, #{reason}, #{description})")
    int insert(Report report);

    @Select("SELECT r.*, " +
            "u1.username as reporter_username, u1.avatar as reporter_avatar, " +
            "u2.username as handler_username " +
            "FROM reports r " +
            "LEFT JOIN users u1 ON r.reporter_id = u1.id " +
            "LEFT JOIN users u2 ON r.handler_id = u2.id " +
            "WHERE r.id = #{id}")
    Report selectById(Integer id);

    @Select("<script>" +
            "SELECT r.*, " +
            "u1.username as reporter_username, u1.avatar as reporter_avatar, " +
            "u2.username as handler_username " +
            "FROM reports r " +
            "LEFT JOIN users u1 ON r.reporter_id = u1.id " +
            "LEFT JOIN users u2 ON r.handler_id = u2.id " +
            "<where>" +
            "  <if test='status != null and status != \"\"'>" +
            "    AND r.status = #{status}" +
            "  </if>" +
            "  <if test='targetType != null and targetType != \"\"'>" +
            "    AND r.target_type = #{targetType}" +
            "  </if>" +
            "</where>" +
            "ORDER BY r.created_at DESC" +
            "</script>")
    List<Report> selectByCondition(@Param("status") String status,
                                   @Param("targetType") String targetType);

    @Update("UPDATE reports SET status = #{status}, handler_id = #{handlerId}, " +
            "handle_note = #{handleNote}, updated_at = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id,
                     @Param("status") String status,
                     @Param("handlerId") Integer handlerId,
                     @Param("handleNote") String handleNote);

    @Select("SELECT COUNT(*) FROM reports WHERE status = #{status}")
    int countByStatus(String status);
}