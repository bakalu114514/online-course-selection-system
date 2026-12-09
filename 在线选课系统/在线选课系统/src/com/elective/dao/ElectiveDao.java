package com.elective.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.elective.entity.ChooseResult;
import com.elective.entity.Course;
import com.elective.util.DBUtil;
import com.elective.util.TimeUtil;

/**
 * 选课表 elective 的数据访问对象。
 *
 * <p>核心方法是 {@link #choose(String, String)}：它用一个事务完成
 * "锁定课程行 → 校验是否已选 → 校验人数上限 → 校验时间冲突 → 插入选课记录"，
 * 保证并发选课时不会超选。</p>
 */
public class ElectiveDao {

    /**
     * 查询某学生已选的全部课程（学生选课结果浏览用）。
     *
     * @param username 学生用户名
     */
    public List<Course> findSelectedByStudent(String username) {
        String sql =
                "SELECT c.course_id, c.course_name, c.teacher, c.point, c.time_1, c.time_2, "
              + "       c.location, c.limited, "
              + "       (SELECT COUNT(*) FROM elective e2 WHERE e2.course_id = c.course_id) AS chosen "
              + "  FROM course c "
              + "  JOIN elective e ON e.course_id = c.course_id "
              + " WHERE e.username = ? "
              + " ORDER BY c.course_id";
        List<Course> list = new ArrayList<Course>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            while (rs.next()) {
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
                list.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询已选课程失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    /**
     * 统计某学生已选课程的总学分。
     */
    public int sumPointByStudent(String username) {
        String sql = "SELECT IFNULL(SUM(c.point), 0) "
                   + "  FROM course c JOIN elective e ON e.course_id = c.course_id "
                   + " WHERE e.username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计总学分失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 学生选课（事务 + 行锁，防止并发超选）。
     *
     * @param username 学生用户名
     * @param courseId 课程编号
     * @return 成功返回 ok(...)，失败返回 fail(原因)
     */
    public ChooseResult choose(String username, String courseId) {
        Connection conn = null;
        PreparedStatement lockPs = null;
        PreparedStatement checkPs = null;
        PreparedStatement insertPs = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1) 锁定这门课的记录，拿到限选人数和上课时间
            lockPs = conn.prepareStatement(
                    "SELECT course_name, limited, time_1, time_2 FROM course WHERE course_id = ? FOR UPDATE");
            lockPs.setString(1, courseId);
            rs = lockPs.executeQuery();
            if (!rs.next()) {
                conn.rollback();
                return ChooseResult.fail("课程不存在：" + courseId);
            }
            String courseName = rs.getString("course_name");
            int limited = rs.getInt("limited");
            String newTime1 = rs.getString("time_1");
            String newTime2 = rs.getString("time_2");
            rs.close();
            rs = null;

            // 2) 是否已经选过这门课
            checkPs = conn.prepareStatement(
                    "SELECT 1 FROM elective WHERE username = ? AND course_id = ?");
            checkPs.setString(1, username);
            checkPs.setString(2, courseId);
            rs = checkPs.executeQuery();
            if (rs.next()) {
                conn.rollback();
                return ChooseResult.fail("你已经选过《" + courseName + "》，不能重复选课");
            }
            rs.close();
            rs = null;
            checkPs.close();
            checkPs = null;

            // 3) 是否已满员
            checkPs = conn.prepareStatement(
                    "SELECT COUNT(*) FROM elective WHERE course_id = ?");
            checkPs.setString(1, courseId);
            rs = checkPs.executeQuery();
            int chosen = rs.next() ? rs.getInt(1) : 0;
            rs.close();
            rs = null;
            checkPs.close();
            checkPs = null;
            if (chosen >= limited) {
                conn.rollback();
                return ChooseResult.fail("《" + courseName + "》选课人数已满（" + chosen
                        + "/" + limited + "），无法选课");
            }

            // 4) 上课时间是否与本学期已选课程冲突
            checkPs = conn.prepareStatement(
                    "SELECT c.course_name, c.time_1, c.time_2 "
                  + "  FROM course c JOIN elective e ON e.course_id = c.course_id "
                  + " WHERE e.username = ?");
            checkPs.setString(1, username);
            rs = checkPs.executeQuery();
            while (rs.next()) {
                String existName = rs.getString("course_name");
                String existTime1 = rs.getString("time_1");
                String existTime2 = rs.getString("time_2");
                if (isTimeConflict(newTime1, newTime2, existTime1, existTime2)) {
                    conn.rollback();
                    return ChooseResult.fail("上课时间与已选课程《" + existName + "》冲突（"
                            + TimeUtil.decode(newTime1) + " / " + TimeUtil.decode(newTime2)
                            + "），无法选课");
                }
            }
            rs.close();
            rs = null;
            checkPs.close();
            checkPs = null;

            // 5) 写入选课记录并提交
            insertPs = conn.prepareStatement(
                    "INSERT INTO elective (username, course_id) VALUES (?, ?)");
            insertPs.setString(1, username);
            insertPs.setString(2, courseId);
            insertPs.executeUpdate();
            conn.commit();
            return ChooseResult.ok("选课成功：《" + courseName + "》");

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignore) { }
            }
            return ChooseResult.fail("选课失败（数据库错误）：" + e.getMessage());
        } finally {
            DBUtil.close(rs, lockPs, null);
            DBUtil.close(checkPs, null);
            DBUtil.close(insertPs, null);
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignore) { }
                try { conn.close(); } catch (SQLException ignore) { }
            }
        }
    }

    /**
     * 退选（扩展功能）。
     *
     * <p>用一个事务完成"确认确实选过这门课 → 删除选课记录"，
     * 并把课程名带回到提示消息里。</p>
     *
     * @param username 学生用户名
     * @param courseId 课程编号
     * @return 成功返回 ok(...)，失败返回 fail(原因)
     */
    public ChooseResult cancel(String username, String courseId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1) 确认这门课确实在"我的选课"里，同时取课程名
            ps = conn.prepareStatement(
                    "SELECT c.course_name "
                  + "  FROM course c JOIN elective e ON e.course_id = c.course_id "
                  + " WHERE e.username = ? AND e.course_id = ?");
            ps.setString(1, username);
            ps.setString(2, courseId);
            rs = ps.executeQuery();
            if (!rs.next()) {
                conn.rollback();
                return ChooseResult.fail("你并没有选过这门课程，无法退选");
            }
            String courseName = rs.getString("course_name");
            rs.close();
            rs = null;
            ps.close();
            ps = null;

            // 2) 删除选课记录
            ps = conn.prepareStatement(
                    "DELETE FROM elective WHERE username = ? AND course_id = ?");
            ps.setString(1, username);
            ps.setString(2, courseId);
            int rows = ps.executeUpdate();
            conn.commit();

            if (rows > 0) {
                return ChooseResult.ok("退选成功：《" + courseName + "》已从你的课表中移除");
            }
            return ChooseResult.fail("退选失败，请稍后重试");

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignore) { }
            }
            return ChooseResult.fail("退选失败（数据库错误）：" + e.getMessage());
        } finally {
            DBUtil.close(rs, ps, null);
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignore) { }
                try { conn.close(); } catch (SQLException ignore) { }
            }
        }
    }

    /**
     * 判断两门课的上课时间是否冲突。
     * <p>只要第一次或第二次上课时间编码相同，就算冲突。</p>
     */
    private boolean isTimeConflict(String t1a, String t2a, String t1b, String t2b) {
        return t1a != null && t1a.equals(t1b)
            || t2a != null && t2a.equals(t2b)
            || t1a != null && t1a.equals(t2b)
            || t2a != null && t2a.equals(t1b);
    }
}
