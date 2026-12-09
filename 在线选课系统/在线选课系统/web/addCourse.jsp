<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("timeOptions") == null) {
        response.sendRedirect(request.getContextPath() + "/addCourse");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>添加新课程 - 在线选课系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="topbar">
    <div class="topbar-inner">
        <div class="brand">在线选课系统<span>教师端</span></div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/courseList">课程选课情况</a>
            <a class="active" href="${pageContext.request.contextPath}/addCourse">添加新课程</a>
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
            <h1>添加新课程</h1>
            <div class="desc">带 <span style="color:#dc2626">*</span> 的为必填项，全部校验通过后才会写入数据库。</div>
        </div>
        <div>
            <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/courseList">← 返回课程列表</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>

    <div class="card">
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/addCourse" autocomplete="off">
                <div class="form-grid">

                    <div class="form-item">
                        <label for="courseId">课程编号<span class="req">*</span></label>
                        <input type="text" id="courseId" name="courseId" value="${courseId}"
                               maxlength="6" placeholder="6 位，如 C00007">
                        <span class="hint">数据库字段为 char(6)，必须恰好 6 位且不能与已有课程重复</span>
                    </div>

                    <div class="form-item">
                        <label for="courseName">课程名称<span class="req">*</span></label>
                        <input type="text" id="courseName" name="courseName" value="${courseName}"
                               maxlength="40" placeholder="如 Java程序设计">
                    </div>

                    <div class="form-item">
                        <label for="teacher">授课教师<span class="req">*</span></label>
                        <input type="text" id="teacher" name="teacher" value="${teacher}"
                               maxlength="40" placeholder="如 王老师">
                    </div>

                    <div class="form-item">
                        <label for="point">学分<span class="req">*</span></label>
                        <input type="text" id="point" name="point" value="${point}"
                               maxlength="2" placeholder="1 ~ 99 的整数">
                    </div>

                    <div class="form-item">
                        <label for="time1">第一次上课时间<span class="req">*</span></label>
                        <select id="time1" name="time1">
                            <option value="">— 请选择 —</option>
                            <c:forEach var="opt" items="${timeOptions}">
                                <option value="${opt[0]}" <c:if test="${time1 == opt[0]}">selected</c:if>>${opt[1]}</option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-item">
                        <label for="time2">第二次上课时间<span class="req">*</span></label>
                        <select id="time2" name="time2">
                            <option value="">— 请选择 —</option>
                            <c:forEach var="opt" items="${timeOptions}">
                                <option value="${opt[0]}" <c:if test="${time2 == opt[0]}">selected</c:if>>${opt[1]}</option>
                            </c:forEach>
                        </select>
                        <span class="hint">一周两次课，两次时间不能相同</span>
                    </div>

                    <div class="form-item">
                        <label for="location">上课地点<span class="req">*</span></label>
                        <input type="text" id="location" name="location" value="${location}"
                               maxlength="40" placeholder="如 教学楼A101">
                    </div>

                    <div class="form-item">
                        <label for="limited">限选人数<span class="req">*</span></label>
                        <input type="text" id="limited" name="limited" value="${limited}"
                               maxlength="4" placeholder="1 ~ 9999 的整数">
                        <span class="hint">选课人数达到该值后，学生端"选课"按钮会变为不可用</span>
                    </div>

                </div>

                <div class="form-actions">
                    <button type="submit" class="btn">提交</button>
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/courseList">取消</a>
                </div>
            </form>
        </div>
    </div>

    <div class="foot-note">
        提交后会回到"课程选课情况"页面，并在页面顶部显示添加结果。
    </div>
</div>

</body>
</html>
