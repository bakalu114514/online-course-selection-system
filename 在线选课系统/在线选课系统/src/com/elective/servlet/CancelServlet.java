package com.elective.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.elective.dao.ElectiveDao;
import com.elective.entity.ChooseResult;
import com.elective.entity.User;
import com.elective.util.Flash;
import com.elective.util.WebUtil;

/**
 * 学生退选（扩展功能）。
 *
 * <p>在"我的课程"页面点击"退选"按钮后提交到这里，
 * 处理完统一回到"我的课程"页面并显示结果提示。</p>
 */
public class CancelServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ElectiveDao electiveDao = new ElectiveDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        String courseId = WebUtil.trim(request.getParameter("courseId"));
        String ctx = request.getContextPath();

        if (courseId.isEmpty()) {
            Flash.error(session, "请选择要退选的课程");
            response.sendRedirect(ctx + "/viewCourse");
            return;
        }

        ChooseResult result = electiveDao.cancel(user.getUsername(), courseId);

        if (result.isSuccess()) {
            Flash.message(session, result.getMessage());
        } else {
            Flash.error(session, result.getMessage());
        }
        response.sendRedirect(ctx + "/viewCourse");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 退选只允许 POST，直接访问 GET 就退回我的课程
        response.sendRedirect(request.getContextPath() + "/viewCourse");
    }
}
