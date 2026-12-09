package com.elective.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.elective.dao.UserDao;
import com.elective.entity.User;
import com.elective.util.WebUtil;

/**
 * 登录模块（指导书 2.1）。
 *
 * <p>GET  /login ：显示登录页<br>
 *    POST /login ：校验用户名、密码是否为空 → 访问数据库比对 → 按角色跳转</p>
 */
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 已经登录过就直接进主页
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            response.sendRedirect(request.getContextPath() + WebUtil.homeUrl(user));
            return;
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = WebUtil.trim(request.getParameter("username"));
        String password = WebUtil.trim(request.getParameter("password"));
        String role = WebUtil.trim(request.getParameter("role"));

        // ---------- 1. 非空校验 ----------
        String error = null;
        if (username.isEmpty()) {
            error = "请输入用户名";
        } else if (password.isEmpty()) {
            error = "请输入密码";
        } else if (!User.ROLE_STUDENT.equals(role) && !User.ROLE_TEACHER.equals(role)) {
            error = "请选择登录角色（学生 / 教师）";
        }

        // ---------- 2. 访问数据库校验 ----------
        User user = null;
        if (error == null) {
            user = userDao.findByUsername(username);
            if (user == null) {
                error = "用户名不存在，请检查后重新输入";
            } else if (!user.getPassword().equals(password)) {
                error = "密码错误，请重新输入";
            } else if (!user.getRole().equals(role)) {
                error = "所选角色与账号不符：该账号是" + user.getRoleName() + "，请选择正确的角色";
            }
        }

        if (error != null) {
            // 校验失败：回填用户名和角色，重新显示登录页
            request.setAttribute("error", error);
            request.setAttribute("username", username);
            request.setAttribute("role", role);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // ---------- 3. 登录成功：重建 session（防会话固定），按角色跳转 ----------
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute("user", user);

        response.sendRedirect(request.getContextPath() + WebUtil.homeUrl(user));
    }
}
