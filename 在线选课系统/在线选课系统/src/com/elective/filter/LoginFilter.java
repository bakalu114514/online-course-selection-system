package com.elective.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.elective.entity.User;
import com.elective.util.Flash;
import com.elective.util.WebUtil;

/**
 * 登录与权限控制过滤器（对应实训安排里"登录与会话管理、权限控制与过滤器"）。
 *
 * <p>两件事：</p>
 * <ol>
 *   <li><b>登录拦截</b>：没登录访问任何业务页面，一律跳回登录页。</li>
 *   <li><b>角色控制</b>：学生只能用选课相关功能，教师只能用课程管理功能，越权访问会被拦回自己的首页。</li>
 * </ol>
 */
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String ctx = req.getContextPath();
        String path = req.getServletPath();   // 不含上下文路径，如 /chooseCourse

        // ---------- 1. 放行静态资源与登录相关地址 ----------
        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        // ---------- 2. 登录校验 ----------
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(ctx + "/login.jsp");
            return;
        }

        // ---------- 3. 角色权限校验 ----------
        boolean teacherOnly = path.startsWith("/courseList") || path.startsWith("/addCourse");
        boolean studentOnly = path.startsWith("/choose")
                           || path.startsWith("/viewCourse")
                           || path.startsWith("/cancel");

        if (teacherOnly && !user.isTeacher()) {
            Flash.error(session, "「" + path + "」是教师功能，学生无权访问");
            resp.sendRedirect(ctx + WebUtil.homeUrl(user));
            return;
        }
        if (studentOnly && user.isTeacher()) {
            Flash.error(session, "「" + path + "」是学生功能，教师无权访问");
            resp.sendRedirect(ctx + WebUtil.homeUrl(user));
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需清理
    }

    /** 不需要登录就能访问的地址 */
    private boolean isPublic(String path) {
        if (path == null || path.isEmpty() || "/".equals(path)) {
            return true;
        }
        return "/index.jsp".equals(path)
            || "/login".equals(path)
            || "/login.jsp".equals(path)
            || "/logout".equals(path)
            || "/favicon.ico".equals(path)
            || path.startsWith("/css/")
            || path.startsWith("/js/")
            || path.startsWith("/images/");
    }
}
