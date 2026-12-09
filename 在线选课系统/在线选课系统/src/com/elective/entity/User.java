package com.elective.entity;

import java.io.Serializable;

/**
 * 用户实体，对应数据库 user 表。
 * <p>role 字段：'0' 表示学生，'1' 表示教师。</p>
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色常量：学生 */
    public static final String ROLE_STUDENT = "0";
    /** 角色常量：教师 */
    public static final String ROLE_TEACHER = "1";

    private String username;
    private String password;
    private String realname;
    private String role;

    public User() {
    }

    public User(String username, String password, String realname, String role) {
        this.username = username;
        this.password = password;
        this.realname = realname;
        this.role = role;
    }

    /** 是否教师 */
    public boolean isTeacher() {
        return ROLE_TEACHER.equals(role);
    }

    /** 是否学生 */
    public boolean isStudent() {
        return ROLE_STUDENT.equals(role);
    }

    /** 角色中文名，供页面显示 */
    public String getRoleName() {
        return isTeacher() ? "教师" : "学生";
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealname() {
        return realname;
    }

    public void setRealname(String realname) {
        this.realname = realname;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User{username='" + username + "', realname='" + realname + "', role='" + role + "'}";
    }
}
