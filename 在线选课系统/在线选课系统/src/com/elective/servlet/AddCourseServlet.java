package com.elective.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.elective.dao.CourseDao;
import com.elective.entity.Course;
import com.elective.util.Flash;
import com.elective.util.TimeUtil;
import com.elective.util.WebUtil;

/**
 * 教师添加课程模块（指导书 2.5）。
 *
 * <p>GET  /addCourse ：显示添加课程表单<br>
 *    POST /addCourse ：逐项校验是否为空/合法 → 课程编号查重 → 写入数据库 → 回到课程浏览页</p>
 */
public class AddCourseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CourseDao courseDao = new CourseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("timeOptions", TimeUtil.allOptions());
        Flash.consume(request);
        request.getRequestDispatcher("/addCourse.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();

        String courseId = WebUtil.trim(request.getParameter("courseId"));
        String courseName = WebUtil.trim(request.getParameter("courseName"));
        String teacher = WebUtil.trim(request.getParameter("teacher"));
        String pointStr = WebUtil.trim(request.getParameter("point"));
        String time1 = WebUtil.trim(request.getParameter("time1"));
        String time2 = WebUtil.trim(request.getParameter("time2"));
        String location = WebUtil.trim(request.getParameter("location"));
        String limitedStr = WebUtil.trim(request.getParameter("limited"));

        // ---------- 1. 逐项校验 ----------
        String error = null;
        if (courseId.isEmpty()) {
            error = "课程编号不能为空";
        } else if (courseId.length() != 6) {
            error = "课程编号必须是 6 位（数据库字段为 char(6)）";
        } else if (courseName.isEmpty()) {
            error = "课程名称不能为空";
        } else if (courseName.length() > 40) {
            error = "课程名称不能超过 40 个字符";
        } else if (teacher.isEmpty()) {
            error = "授课教师姓名不能为空";
        } else if (pointStr.isEmpty()) {
            error = "学分不能为空";
        } else if (!pointStr.matches("\\d{1,2}") || Integer.parseInt(pointStr) <= 0) {
            error = "学分必须是 1~99 之间的整数";
        } else if (time1.isEmpty() || time2.isEmpty()) {
            error = "两次上课时间都必须选择";
        } else if (!TimeUtil.isValid(time1) || !TimeUtil.isValid(time2)) {
            error = "上课时间格式不正确";
        } else if (time1.equals(time2)) {
            error = "两次上课时间不能相同";
        } else if (location.isEmpty()) {
            error = "上课地点不能为空";
        } else if (location.length() > 40) {
            error = "上课地点不能超过 40 个字符";
        } else if (limitedStr.isEmpty()) {
            error = "限选人数不能为空";
        } else if (!limitedStr.matches("\\d{1,4}") || Integer.parseInt(limitedStr) <= 0) {
            error = "限选人数必须是 1~9999 之间的整数";
        }

        // ---------- 2. 课程编号查重 ----------
        if (error == null) {
            try {
                if (courseDao.existsById(courseId)) {
                    error = "课程编号 " + courseId + " 已存在，请更换编号";
                }
            } catch (RuntimeException e) {
                error = e.getMessage();
            }
        }

        // ---------- 3. 写入数据库 ----------
        if (error == null) {
            Course course = new Course();
            course.setCourseId(courseId);
            course.setCourseName(courseName);
            course.setTeacher(teacher);
            course.setPoint(Integer.parseInt(pointStr));
            course.setTime1(time1);
            course.setTime2(time2);
            course.setLocation(location);
            course.setLimited(Integer.parseInt(limitedStr));
            try {
                if (courseDao.insert(course) > 0) {
                    Flash.message(session, "添加课程成功：《" + courseName + "》（" + courseId + "）");
                    response.sendRedirect(request.getContextPath() + "/courseList");
                    return;
                }
                error = "添加课程失败，请稍后重试";
            } catch (RuntimeException e) {
                error = "向数据库提交失败：" + e.getMessage();
            }
        }

        // ---------- 4. 校验失败：回填已填内容，重新显示表单 ----------
        request.setAttribute("error", error);
        request.setAttribute("courseId", courseId);
        request.setAttribute("courseName", courseName);
        request.setAttribute("teacher", teacher);
        request.setAttribute("point", pointStr);
        request.setAttribute("time1", time1);
        request.setAttribute("time2", time2);
        request.setAttribute("location", location);
        request.setAttribute("limited", limitedStr);
        request.setAttribute("timeOptions", TimeUtil.allOptions());
        request.getRequestDispatcher("/addCourse.jsp").forward(request, response);
    }
}
