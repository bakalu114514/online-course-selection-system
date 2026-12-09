package com.elective.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.elective.entity.Course;
import com.elective.util.DBUtil;

/**
 * 课程表 course 的数据访问对象。
 *
 * <p>所有查询都顺带统计"已选人数"，页面要用它判断是否满员。</p>
 */
public class CourseDao {

    /** 公共查询字段：课程信息 + 已选人数 */
    private static final String BASE_COLUMNS =
            "SELECT c.course_id, c.course_name, c.teacher, c.point, c.time_1, c.time_2, "
          + "       c.location, c.limited, "
          + "       (SELECT COUNT(*) FROM elective e WHERE e.course_id = c.course_id) AS chosen "
          + "  FROM course c ";

    /**
     * 查询全部课程（教师浏览选课结果用）。
     */
    public List<Course> findAllWithCount() {
        return queryList(BASE_COLUMNS + " ORDER BY c.course_id", null);
    }

    /**
     * 查询某学生"还没选过"的全部课程（学生选课页面用）。
     *
     * @param username 学生用户名
     */
    public List<Course> findAvailableForStudent(String username) {
        String sql = BASE_COLUMNS
                   + " WHERE c.course_id NOT IN (SELECT e.course_id FROM elective e WHERE e.username = ?) "
                   + " ORDER BY c.course_id";
        return queryList(sql, username);
    }

    /**
     * 按课程编号查询单门课程（含已选人数）。
     *
     * @return 不存在返回 null
     */
    public Course findById(String courseId) {
        List<Course> list = queryList(BASE_COLUMNS + " WHERE c.course_id = ?", courseId);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 课程编号是否已存在。
     */
    public boolean existsById(String courseId) {
        String sql = "SELECT 1 FROM course WHERE course_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, courseId);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("查询课程编号失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 新增课程（教师添加课程模块用）。
     *
     * @return 影响行数
     */
    public int insert(Course course) {
        String sql = "INSERT INTO course "
                   + "(course_id, course_name, teacher, point, time_1, time_2, location, limited) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, course.getCourseId());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getTeacher());
            ps.setInt(4, course.getPoint());
            ps.setString(5, course.getTime1());
            ps.setString(6, course.getTime2());
            ps.setString(7, course.getLocation());
            ps.setInt(8, course.getLimited());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增课程失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 通用列表查询。
     *
     * @param sql         带 BASE_COLUMNS 的完整 SQL
     * @param stringParam 只支持一个字符串参数，null 表示没有参数
     */
    private List<Course> queryList(String sql, String stringParam) {
        List<Course> list = new ArrayList<Course>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if (stringParam != null) {
                ps.setString(1, stringParam);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询课程列表失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    /** 把结果集当前行映射成 Course 对象 */
    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setCourseId(rs.getString("course_id"));
        c.setCourseName(rs.getString("course_name"));
        c.setTeacher(rs.getString("teacher"));
        c.setPoint(rs.getInt("point"));
        c.setTime1(rs.getString("time_1"));
        c.setTime2(rs.getString("time_2"));
        c.setLocation(rs.getString("location"));
        c.setLimited(rs.getInt("limited"));
        c.setChosenCount(rs.getInt("chosen"));
        return c;
    }
}
