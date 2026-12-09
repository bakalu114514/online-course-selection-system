<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("selected") == null) {
        response.sendRedirect(request.getContextPath() + "/viewCourse");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>选课结果一览 - 在线选课系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="topbar">
    <div class="topbar-inner">
        <div class="brand">在线选课系统<span>学生端</span></div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/chooseCourse">学生选课</a>
            <a class="active" href="${pageContext.request.contextPath}/viewCourse">我的课程</a>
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
            <h1>选课结果一览</h1>
            <div class="desc">下列为 <b>${sessionScope.user.realname}</b> 已选择的全部课程。</div>
        </div>
        <div>
            <a class="btn btn-sm" href="${pageContext.request.contextPath}/chooseCourse">继续选课 →</a>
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
            <div class="label">已选课程数</div>
            <div class="value">${selectedCount}<small> 门</small></div>
        </div>
        <div class="stat">
            <div class="label">已获总学分</div>
            <div class="value">${totalPoint}<small> 学分</small></div>
        </div>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${empty selected}">
                <div class="empty">
                    <span class="icon">🗂️</span>
                    你还没有选择任何课程，去
                    <a href="${pageContext.request.contextPath}/chooseCourse">学生选课</a>
                    挑几门吧。
                </div>
            </c:when>
            <c:otherwise>
                <table class="grid">
                    <thead>
                    <tr>
                        <th>序号</th>
                        <th>课程编号</th>
                        <th>课程名称</th>
                        <th>授课教师</th>
                        <th class="center">学分</th>
                        <th>上课时间</th>
                        <th>上课地点</th>
                        <th class="center">选课人数</th>
                        <th class="center">操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="c" items="${selected}" varStatus="st">
                        <tr>
                            <td class="num center">${st.count}</td>
                            <td class="mono">${c.courseId}</td>
                            <td><b>${c.courseName}</b></td>
                            <td>${c.teacher}</td>
                            <td class="num center">${c.point}</td>
                            <td>
                                ${c.time1Text}<br>
                                ${c.time2Text}
                            </td>
                            <td>${c.location}</td>
                            <td class="center"><span class="badge badge-info">${c.chosenCount} / ${c.limited}</span></td>
                            <td class="center">
                                <form method="post"
                                      action="${pageContext.request.contextPath}/cancel"
                                      style="margin:0;"
                                      onsubmit="return confirm('确定要退选《${c.courseName}》吗？退选后名额会释放给其他同学。');">
                                    <input type="hidden" name="courseId" value="${c.courseId}">
                                    <button type="submit" class="btn btn-sm btn-danger-ghost">退选</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr>
                        <td colspan="4" style="text-align:right;font-weight:600;padding:14px;">合计</td>
                        <td class="num center" style="font-weight:700;color:var(--primary);">${totalPoint}</td>
                        <td colspan="4" style="color:var(--text-light);">总学分</td>
                    </tr>
                    </tfoot>
                </table>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="foot-note">
        提示：选课记录保存在数据库 elective 表中，与 user、course 两张表关联。
    </div>
</div>

</body>
</html>
