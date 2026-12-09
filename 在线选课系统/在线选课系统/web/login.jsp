<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="com.elective.entity.User" %>
<%
    // 已登录的用户不必再看登录页，直接按角色进入主页
    Object sessionUser = session.getAttribute("user");
    if (sessionUser instanceof User) {
        User u = (User) sessionUser;
        response.sendRedirect(request.getContextPath() + (u.isTeacher() ? "/courseList" : "/chooseCourse"));
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 - 在线选课系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="login-wrap">
    <div class="login-card">
        <h1 class="login-title">在线选课系统</h1>
        <p class="login-sub">Online Course Selection System</p>

        <c:if test="${param.logout == '1'}">
            <div class="alert alert-ok">您已安全退出，可重新登录。</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="off">
            <div class="form-item">
                <label for="username">用户名</label>
                <input type="text" id="username" name="username" value="${username}"
                       placeholder="请输入用户名" maxlength="20" autofocus>
            </div>

            <div class="form-item">
                <label for="password">密码</label>
                <input type="password" id="password" name="password"
                       placeholder="请输入密码" maxlength="20">
            </div>

            <div class="form-item">
                <label>登录角色</label>
                <div class="role-group">
                    <label class="role-option">
                        <input type="radio" name="role" value="0"
                               <c:if test="${role != '1'}">checked</c:if>>
                        <span>学生</span>
                    </label>
                    <label class="role-option">
                        <input type="radio" name="role" value="1"
                               <c:if test="${role == '1'}">checked</c:if>>
                        <span>教师</span>
                    </label>
                </div>
            </div>

            <button type="submit" class="btn" id="loginBtn">登 录</button>
        </form>

        <div class="demo-accounts">
            <b>测试账号（密码均为 123456）</b>
            <div class="quick-fill">
                <span class="qf-label">学生</span>
                <button type="button" class="chip chip-student"
                        onclick="fillLogin('20240150101','0')">张三</button>
                <button type="button" class="chip chip-student"
                        onclick="fillLogin('20240150102','0')">李四</button>
                <button type="button" class="chip chip-student"
                        onclick="fillLogin('20240150103','0')">王五<span class="chip-tag">看满员</span></button>
            </div>
            <div class="quick-fill">
                <span class="qf-label">教师</span>
                <button type="button" class="chip chip-teacher"
                        onclick="fillLogin('admin','1')">王老师</button>
                <button type="button" class="chip chip-teacher"
                        onclick="fillLogin('teacher1','1')">李老师</button>
            </div>
            <div class="qf-hint">点姓名自动填入用户名、密码并选好角色，再点「登 录」即可</div>
        </div>
    </div>
</div>

<script>
    /**
     * 一键填入测试账号（仅用于课程演示，正式系统不应内置账号）。
     * @param username 用户名
     * @param role     '0' 学生  '1' 教师
     */
    function fillLogin(username, role) {
        document.getElementById('username').value = username;
        document.getElementById('password').value = '123456';
        var radios = document.getElementsByName('role');
        for (var i = 0; i < radios.length; i++) {
            radios[i].checked = (radios[i].value === role);
        }
        document.getElementById('loginBtn').focus();
    }
</script>

</body>
</html>
