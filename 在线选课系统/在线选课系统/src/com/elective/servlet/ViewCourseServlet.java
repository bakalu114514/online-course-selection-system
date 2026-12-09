package com.elective.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.elective.dao.ElectiveDao;
import com.elective.entity.Course;
import com.elective.entity.User;
import com.elective.util.Flash;

/**
 * 学生选课结果浏览模块（指导书 2.3）。
 *
 * <p>列出当前学生已选的课程以及总学分。</p>
 */
public class ViewCourseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ElectiveDao electiveDao = new ElectiveDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");

        List<Course> selected = electiveDao.findSelectedByStudent(user.getUsername());
        int totalPoint = electiveDao.sumPointByStudent(user.getUsername());

        request.setAttribute("selected", selected);
        request.setAttribute("selectedCount", selected.size());
        request.setAttribute("totalPoint", totalPoint);
        Flash.consume(request);
        request.getRequestDispatcher("/viewCourse.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
