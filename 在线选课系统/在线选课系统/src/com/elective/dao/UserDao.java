package com.elective.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.elective.entity.User;
import com.elective.util.DBUtil;

/**
 * 用户表 user 的数据访问对象。
 */
public class UserDao {

    /**
     * 按用户名查询用户（含密码，用于登录校验）。
     *
     * @param username 用户名
     * @return 找到返回 User，找不到返回 null
     */
    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT username, password, realname, role FROM `user` WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getString("username"),
                                rs.getString("password"),
                                rs.getString("realname"),
                                rs.getString("role"));
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 登录校验：用户名 + 密码 + 角色必须同时匹配。
     *
     * @param username 用户名
     * @param password 密码（明文，教学项目不做加密）
     * @param role     '0' 学生 / '1' 教师
     * @return 校验通过返回 User；否则返回 null
     */
    public User login(String username, String password, String role) {
        User user = findByUsername(username);
        if (user == null) {
            return null;
        }
        if (!user.getPassword().equals(password)) {
            return null;
        }
        if (role != null && !role.equals(user.getRole())) {
            // 登录页选了"学生"但账号其实是教师，反之亦然
            return null;
        }
        return user;
    }
}
