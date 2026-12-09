package com.elective.util;

import com.elective.entity.User;

/**
 * 与 Web 层相关的小工具方法。
 */
public final class WebUtil {

    private WebUtil() {
    }

    /**
     * 根据角色返回登录后的首页地址（相对于上下文路径）。
     * <p>学生 → /chooseCourse　教师 → /courseList</p>
     */
    public static String homeUrl(User user) {
        if (user == null) {
            return "/login.jsp";
        }
        return user.isTeacher() ? "/courseList" : "/chooseCourse";
    }

    /** 字符串是否为空（null、空串、纯空格都算空） */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** 安全 trim，null 返回空串 */
    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
