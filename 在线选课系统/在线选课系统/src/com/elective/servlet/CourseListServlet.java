package com.elective.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.elective.dao.CourseDao;
import com.elective.entity.Course;
import com.elective.util.Flash;

/**
 * 教师浏览课程选择结果模块（指导书 2.4）。
 *
 * <p>列出所有课程的基本情况，以及每门课当前的选课人数。</p>
 */
public class CourseListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CourseDao courseDao = new CourseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Course> courses = courseDao.findAllWithCount();

        int totalCourse = courses.size();
        int totalChosen = 0;
        for (Course c : courses) {
            totalChosen += c.getChosenCount();
        }

        request.setAttribute("courses", courses);
        request.setAttribute("totalCourse", totalCourse);
        request.setAttribute("totalChosen", totalChosen);
        Flash.consume(request);
        request.getRequestDispatcher("/courseList.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
