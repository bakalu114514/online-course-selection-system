package com.elective.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库连接工具类。
 * <p>项目一《在线选课系统》所有 DAO 统一通过本类获取连接。</p>
 */
public final class DBUtil {

    /** JDBC 连接串：四个参数缺一不可，否则会出现乱码 / 时区 / 认证失败 */
    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/elective"
          + "?useUnicode=true&characterEncoding=utf8"
          + "&serverTimezone=Asia/Shanghai"
          + "&useSSL=false&allowPublicKeyRetrieval=true";

    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    static {
        try {
            // MySQL 8 的驱动类名是 com.mysql.cj.jdbc.Driver（不是老的 com.mysql.jdbc.Driver）
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "找不到 MySQL JDBC 驱动，请确认 mysql-connector-j-8.4.0.jar 在 Tomcat/lib 或 WEB-INF/lib 下");
        }
    }

    private DBUtil() {
        // 工具类不允许实例化
    }

    /**
     * 获取数据库连接。
     *
     * @return 一个新的 Connection，用完必须关闭
     * @throws SQLException 连接失败
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * 静默关闭资源（顺序：ResultSet -> Statement -> Connection）。
     */
    public static void close(ResultSet rs, Statement st, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException ignored) { }
        }
        if (st != null) {
            try { st.close(); } catch (SQLException ignored) { }
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) { }
        }
    }

    public static void close(Statement st, Connection conn) {
        close(null, st, conn);
    }

    /** 自检入口：命令行执行 java com.elective.util.DBUtil 可验证连通性 */
    public static void main(String[] args) {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            System.out.println("[OK] 数据库连接成功: " + conn.getMetaData().getDatabaseProductVersion());
            st = conn.createStatement();
            rs = st.executeQuery("SELECT COUNT(*) FROM course");
            if (rs.next()) {
                System.out.println("[OK] course 表共 " + rs.getInt(1) + " 门课程");
            }
        } catch (SQLException e) {
            System.out.println("[FAIL] " + e.getMessage());
        } finally {
            close(rs, st, conn);
        }
    }
}
