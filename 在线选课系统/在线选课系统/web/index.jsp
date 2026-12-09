<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="com.elective.entity.User" %>
<%
    // 首页只做分流：已登录按角色进主页，未登录进登录页
    Object sessionUser = session.getAttribute("user");
    if (sessionUser instanceof User) {
        User u = (User) sessionUser;
        response.sendRedirect(request.getContextPath() + (u.isTeacher() ? "/courseList" : "/chooseCourse"));
    } else {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }
%>
