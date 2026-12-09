# 在线选课系统

《Java Web应用开发课程设计》**项目一：在线选课系统**

技术栈：**JSP + Servlet + JavaBean/DAO + MySQL**，不使用任何第三方框架（仅 JSTL 标签库）。

---

## 小组成员与分工

> 提交前请把下面的「待填写」替换成实际信息

| 姓名 | 学号 | 负责部分 |
| --- | --- | --- |
| 待填写 | 待填写 | 前端（视图层）：6 个 JSP 页面 + CSS |
| 待填写 | 待填写 | 后端（数据层）：数据库设计、SQL、JDBC |
| 待填写 | 待填写 | 中间逻辑（控制层）：Servlet、Filter、会话与权限 |

---

## 一、运行环境

| 项目 | 版本要求 | 说明 |
| --- | --- | --- |
| 操作系统 | Windows | — |
| JDK | 8 或以上 | 本项目在 JDK 21 下开发、编译 |
| **Tomcat** | **必须 9.x** | ⚠️ Tomcat 10/11 把 `javax.servlet` 改成了 `jakarta.servlet`，本项目**无法运行** |
| MySQL | 5.7 / 8.x | 本项目在 MySQL 8.0.29 下测试 |
| MySQL 驱动 | Connector/J 8.x | 需单独放置（见下文第 2 步） |
| 浏览器 | 任意现代浏览器 | Chrome / Edge 均可 |

> JSTL 标签库已包含在 `web/WEB-INF/lib/jstl-1.2.jar`，不用另外下载。
> 页面已经编译好放在 `web/WEB-INF/classes`，**直接部署即可运行，不需要重新编译**。

---

## 二、运行步骤（4 步）

### 第 1 步：建数据库

在本目录打开命令行，执行：

```bash
mysql -u root -p < sql/schema.sql
```

执行后会创建数据库 `elective`、三张表（`user` / `course` / `elective`）以及初始测试数据。

> 如果有图形工具（Navicat / Workbench / HeidiSQL），直接运行 `sql/schema.sql` 这个文件也可以。

### 第 2 步：放置 JDBC 驱动

把 `mysql-connector-j-8.x.x.jar` 复制到 **Tomcat 的 lib 目录**，例如：

```
D:\apache-tomcat-9.0.xx\lib\mysql-connector-j-8.4.0.jar
```

> 也可以放到 `web/WEB-INF/lib/` 下，效果一样。

### 第 3 步：部署项目

把 **`web` 目录整个复制**到 Tomcat 的 `webapps` 下，并**改名为 `elective`**：

```
Tomcat\webapps\elective\
├─ WEB-INF\
├─ css\
├─ login.jsp
├─ index.jsp
├─ chooseCourse.jsp
├─ viewCourse.jsp
├─ courseList.jsp
└─ addCourse.jsp
```

⚠️ 目录名必须是 `elective`，否则访问地址会不同。

### 第 4 步：启动并访问

双击 Tomcat 的 `bin\startup.bat` 启动服务器，浏览器打开：

```
http://localhost:8080/elective/
```

会自动跳到登录页。

---

## 三、数据库连接配置在哪里改

如果本机 MySQL 的密码不是 `123456`，或者端口不是 `3306`，请修改
**`src/com/elective/util/DBUtil.java`** 里的这两个常量：

```java
private static final String USER     = "root";
private static final String PASSWORD = "123456";
```

**改完必须重新编译**（class 文件不能直接编辑）。两种方式：

**方式一（推荐，Windows）**：在项目根目录执行

```powershell
powershell -ExecutionPolicy Bypass -File tools\build.ps1
```

脚本会自动编译 `src` 下所有 Java 文件到 `web/WEB-INF/classes`，并把 `web` 部署到
`%CATALINA_HOME%\webapps\elective`。运行前需要先设置好 `JAVA_HOME` 和 `CATALINA_HOME` 环境变量。

**方式二（手动）**：用 IDE（IDEA / Eclipse）打开项目，把 `Tomcat\lib\servlet-api.jar`
加入编译依赖，编译后输出到 `web/WEB-INF/classes`。

> 数据库连接串里的 `serverTimezone=Asia/Shanghai`、`characterEncoding=utf8`、
> `allowPublicKeyRetrieval=true` 这三个参数不能删，否则会分别出现时区报错、中文乱码、MySQL 8 认证失败。

---

## 四、测试账号（密码全部是 `123456`）

| 账号 | 姓名 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | 王老师 | 教师 | 查看所有课程与选课人数、添加课程 |
| `teacher1` | 李老师 | 教师 | 同上 |
| `20240150101` | 张三 | 学生 | 已选 2 门课 |
| `20240150102` | 李四 | 学生 | 已选 1 门课 |
| `20240150103` | 王五 | 学生 | 一门未选，用于演示「满员课程按钮不可用」 |

> 课程 `C00001 Java程序设计` 的限选人数特意设为 **2** 人，且已有 2 人选，用于演示指导书 4.2 节
> 「选课人数达到上限时按钮显示未激活状态」。用 `20240150103` 登录即可看到灰色「已满员」按钮。

---

## 五、功能模块（对应指导书第二部分 项目一）

| # | 模块 | 页面 | 控制器 |
| --- | --- | --- | --- |
| 1 | 登录（选择角色，按角色跳转） | `login.jsp` | `LoginServlet` |
| 2 | 学生选课（只列出未选课程，满员按钮置灰） | `chooseCourse.jsp` | `ChooseCourseServlet` + `ChooseServlet` |
| 3 | 学生选课结果浏览（含总学分） | `viewCourse.jsp` | `ViewCourseServlet` |
| 4 | 教师查看所有课程选择结果 | `courseList.jsp` | `CourseListServlet` |
| 5 | 教师添加课程（7 项校验） | `addCourse.jsp` | `AddCourseServlet` |
| + | 学生退选（扩展功能） | `viewCourse.jsp` 内按钮 | `CancelServlet` |
| + | 登录拦截与角色权限控制（扩展） | — | `LoginFilter` |

---

## 六、数据库设计

数据库名 `elective`，字符集 `utf8mb4`。

**user（用户表）**

| 字段 | 类型 | 主键 | 说明 |
| --- | --- | --- | --- |
| username | varchar(20) | ✅ | 登录用户名 |
| password | varchar(20) | | 登录密码 |
| realname | varchar(20) | | 真实姓名 |
| role | char(1) | | `0` 学生　`1` 教师（带 CHECK 约束） |

**course（课程表）**

| 字段 | 类型 | 主键 | 说明 |
| --- | --- | --- | --- |
| course_id | char(6) | ✅ | 课程编号 |
| course_name | varchar(40) | | 课程名称 |
| teacher | varchar(40) | | 授课教师 |
| point | int | | 学分 |
| time_1 | char(2) | | 第一次上课时间（两位编码） |
| time_2 | char(2) | | 第二次上课时间（两位编码） |
| location | varchar(40) | | 上课地点 |
| limited | int | | 限选人数 |

**elective（选课表）**

| 字段 | 类型 | 主键 | 说明 |
| --- | --- | --- | --- |
| username | varchar(20) | ✅（联合） | 选课学生，外键 → user，级联删除 |
| course_id | char(6) | ✅（联合） | 课程编号，外键 → course，级联删除 |

> `time_1` / `time_2` 编码规则（指导书 3.3 节）：十位 1~5 表示周一~周五，个位 1~5 表示第 1~5 大节。
> 例如 `"31"` 表示周三第 1 大节（8:05~9:50）。

> `elective` 表用 `(username, course_id)` 作**联合主键**，因此同一学生重复选同一门课在数据库层面就不可能。

---

## 七、目录结构

```
在线选课系统\
├─ README.md                  本文档
├─ sql\
│   └─ schema.sql             建库建表 + 初始数据
├─ src\
│   └─ com\elective\
│       ├─ entity\            实体类（User / Course / ChooseResult）
│       ├─ dao\               数据访问（UserDao / CourseDao / ElectiveDao）
│       ├─ servlet\           控制器（8 个 Servlet）
│       ├─ filter\            LoginFilter（登录与角色权限）
│       └─ util\              DBUtil / TimeUtil / Flash / WebUtil
├─ web\                       ← 部署时把这个目录复制到 Tomcat\webapps 并改名 elective
│   ├─ WEB-INF\
│   │   ├─ web.xml            Servlet 与 Filter 映射、编码、会话配置
│   │   ├─ lib\jstl-1.2.jar   JSTL 标签库
│   │   └─ classes\           已编译的 class（可直接运行）
│   ├─ css\style.css          全站样式（自写，未用框架）
│   ├─ login.jsp              登录页
│   ├─ index.jsp              首页分流
│   ├─ chooseCourse.jsp       学生选课
│   ├─ viewCourse.jsp         选课结果一览
│   ├─ courseList.jsp         教师浏览选课结果
│   └─ addCourse.jsp          教师添加课程
└─ tools\
    └─ build.ps1              一键编译 + 部署脚本（可选）
```

---

## 八、常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 页面 404 | `web` 目录没复制到 `webapps`，或没改名成 `elective` | 见第 3 步 |
| 报 `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JDBC 驱动没放 | 见第 2 步 |
| 报 `Unknown database 'elective'` | 数据库没建 | 见第 1 步 |
| 报 `The server time zone value ... is unrecognized` | 连接串缺时区参数 | 检查 `DBUtil.java` 里的 URL |
| 报 `Access denied for user 'root'` | 密码不对 | 改 `DBUtil.java` 的 PASSWORD 并重新编译 |
| 中文变问号 | 编码不一致 | 确认数据库是 `utf8mb4`、Tomcat `server.xml` 的 Connector 有 `URIEncoding="UTF-8"` |
| 启动报 `javax.servlet` 找不到 | 用了 Tomcat 10+ | 换 Tomcat 9.x |
