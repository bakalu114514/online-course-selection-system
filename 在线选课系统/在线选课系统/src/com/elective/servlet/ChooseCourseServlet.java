package com.elective.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.elective.dao.CourseDao;
import com.elective.entity.Course;
import com.elective.entity.User;
import com.elective.util.Flash;

/**
 * 学生选课模块（指导书 2.2）。
 *
 * <p>列出该学生"还没选过"的全部课程，由页面上的"选课"按钮发起真正的选课动作。
 * 已满员的课程按钮显示为不可用状态。</p>
 */
public class ChooseCourseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CourseDao courseDao = new CourseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        List<Course> courses = courseDao.findAvailableForStudent(user.getUsername());

        request.setAttribute("courses", courses);
        Flash.consume(request);
        request.getRequestDispatcher("/chooseCourse.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
