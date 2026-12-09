package com.elective.entity;

import java.io.Serializable;

import com.elective.util.TimeUtil;

/**
 * 课程实体，对应数据库 course 表。
 * <p>chosenCount 不是数据库字段，而是查询时用 elective 表统计出来的"已选人数"。</p>
 */
public class Course implements Serializable {

    private static final long serialVersionUID = 1L;

    private String courseId;    // 课程编号 char(6)
    private String courseName;  // 课程名称
    private String teacher;     // 授课教师姓名
    private int point;          // 学分
    private String time1;       // 第一次上课时间，两位数字编码
    private String time2;       // 第二次上课时间，两位数字编码
    private String location;    // 上课地点
    private int limited;        // 限选人数
    private int chosenCount;    // 已选人数（统计值）

    public Course() {
    }

    /** 是否已经选满（已选人数达到限选人数） */
    public boolean isFull() {
        return chosenCount >= limited;
    }

    /** 剩余名额 */
    public int getRemainCount() {
        int remain = limited - chosenCount;
        return remain > 0 ? remain : 0;
    }

    /** 第一次上课时间的中文描述 */
    public String getTime1Text() {
        return TimeUtil.decode(time1);
    }

    /** 第二次上课时间的中文描述 */
    public String getTime2Text() {
        return TimeUtil.decode(time2);
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public int getPoint() {
        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }

    public String getTime1() {
        return time1;
    }

    public void setTime1(String time1) {
        this.time1 = time1;
    }

    public String getTime2() {
        return time2;
    }

    public void setTime2(String time2) {
        this.time2 = time2;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getLimited() {
        return limited;
    }

    public void setLimited(int limited) {
        this.limited = limited;
    }

    public int getChosenCount() {
        return chosenCount;
    }

    public void setChosenCount(int chosenCount) {
        this.chosenCount = chosenCount;
    }

    @Override
    public String toString() {
        return "Course{" + courseId + ", " + courseName + ", " + teacher
                + ", " + point + "学分, " + chosenCount + "/" + limited + "}";
    }
}
