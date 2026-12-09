<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // 直接访问本页而没有经过 Servlet 准备数据时，跳回 Servlet
    if (request.getAttribute("courses") == null) {
        response.sendRedirect(request.getContextPath() + "/chooseCourse");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学生选课 - 在线选课系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="topbar">
    <div class="topbar-inner">
        <div class="brand">在线选课系统<span>学生端</span></div>
        <nav class="nav">
            <a class="active" href="${pageContext.request.contextPath}/chooseCourse">学生选课</a>
            <a href="${pageContext.request.contextPath}/viewCourse">我的课程</a>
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
            <h1>学生选课</h1>
            <div class="desc">下面列出你还未选择的课程。已满员的课程无法选课。</div>
        </div>
        <div>
            <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/viewCourse">查看我已选的课程 →</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <c:if test="${not empty msg}">
        <div class="alert alert-ok">${msg}</div>
    </c:if>

    <div class="card">
        <c:choose>
            <c:when test="${empty courses}">
                <div class="empty">
                    <span class="icon">📚</span>
                    已经没有可选的新课程了，去
                    <a href="${pageContext.request.contextPath}/viewCourse">我的课程</a>
                    看看已选结果吧。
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
                        <th class="center">操作</th>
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
                            <td class="center">
                                <c:choose>
                                    <c:when test="${c.full}">
                                        <span class="badge badge-full">${c.chosenCount} / ${c.limited}　已满</span>
                                    </c:when>
                                    <c:when test="${c.remainCount <= 3}">
                                        <span class="badge badge-warn">${c.chosenCount} / ${c.limited}　剩 ${c.remainCount}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-ok">${c.chosenCount} / ${c.limited}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="center">
                                <c:choose>
                                    <c:when test="${c.full}">
                                        <button type="button" class="btn btn-sm" disabled
                                                title="选课人数已达上限">已满员</button>
                                    </c:when>
                                    <c:otherwise>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/choose"
                                              style="margin:0;">
                                            <input type="hidden" name="courseId" value="${c.courseId}">
                                            <button type="submit" class="btn btn-sm">选课</button>
                                        </form>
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
        提示：选课成功后会自动跳到"我的课程"页面；若选课失败，本页顶部会显示失败原因。
    </div>
</div>

</body>
</html>
