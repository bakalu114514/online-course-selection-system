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
 * 选课动作（学生点击"选课"按钮后提交到这里）。
 *
 * <p>按指导书 4.3：选课成功后显示选课结果一览页面；
 * 若选课失败，回到选课页面并显示提示信息。</p>
 */
public class ChooseServlet extends HttpServlet {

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
            Flash.error(session, "请选择要选的课程");
            response.sendRedirect(ctx + "/chooseCourse");
            return;
        }

        ChooseResult result = electiveDao.choose(user.getUsername(), courseId);

        if (result.isSuccess()) {
            Flash.message(session, result.getMessage());
            response.sendRedirect(ctx + "/viewCourse");
        } else {
            Flash.error(session, result.getMessage());
            response.sendRedirect(ctx + "/chooseCourse");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 选课只允许 POST，直接访问 GET 就退回选课页
        response.sendRedirect(request.getContextPath() + "/chooseCourse");
    }
}
