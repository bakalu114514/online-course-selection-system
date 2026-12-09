<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("courses") == null) {
        response.sendRedirect(request.getContextPath() + "/courseList");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>课程选课情况 - 在线选课系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="topbar">
    <div class="topbar-inner">
        <div class="brand">在线选课系统<span>教师端</span></div>
        <nav class="nav">
            <a class="active" href="${pageContext.request.contextPath}/courseList">课程选课情况</a>
            <a href="${pageContext.request.contextPath}/addCourse">添加新课程</a>
        </nav>
        <div class="userbox">
            <span><b>${sessionScope.user.realname}</b>（${sessionScope.user.username}）</span>
            <a class="logout" href="${pageContext.request.contextPath}/logout">退出</a>
        </div>
    </div>
</div>

<div class="container">
    <div class="page-head">
        <div>
            <h1>课程选课情况</h1>
            <div class="desc">全部课程的基本信息与当前选课人数。</div>
        </div>
        <div>
            <a class="btn btn-sm" href="${pageContext.request.contextPath}/addCourse">＋ 添加新课程</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <c:if test="${not empty msg}">
        <div class="alert alert-ok">${msg}</div>
    </c:if>

    <div class="stats">
        <div class="stat">
            <div class="label">课程总数</div>
            <div class="value">${totalCourse}<small> 门</small></div>
        </div>
        <div class="stat">
            <div class="label">选课总人次</div>
            <div class="value">${totalChosen}<small> 次</small></div>
        </div>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${empty courses}">
                <div class="empty">
                    <span class="icon">📋</span>
                    系统里还没有课程，先
                    <a href="${pageContext.request.contextPath}/addCourse">添加一门课程</a>。
                </div>
            </c:when>
            <c:otherwise>
                <table class="grid">
                    <thead>
                    <tr>
                        <th>课程编号</th>
                        <th>课程名称</th>
                        <th>授课教师</th>
                        <th class="center">学分</th>
                        <th>上课时间</th>
                        <th>上课地点</th>
                        <th class="center">已选/限选</th>
                        <th class="center">状态</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="c" items="${courses}">
                        <tr>
                            <td class="mono">${c.courseId}</td>
                            <td><b>${c.courseName}</b></td>
                            <td>${c.teacher}</td>
                            <td class="num center">${c.point}</td>
                            <td>
                                ${c.time1Text}<br>
                                ${c.time2Text}
                            </td>
                            <td>${c.location}</td>
                            <td class="center num">${c.chosenCount} / ${c.limited}</td>
                            <td class="center">
                                <c:choose>
                                    <c:when test="${c.full}">
                                        <span class="badge badge-full">已满员</span>
                                    </c:when>
                                    <c:when test="${c.chosenCount == 0}">
                                        <span class="badge badge-warn">无人选</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-ok">可选　剩 ${c.remainCount}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="foot-note">
        "已选/限选"中的已选人数由 elective 表实时统计得出；点击右上角"添加新课程"可新增课程。
    </div>
</div>

</body>
</html>
