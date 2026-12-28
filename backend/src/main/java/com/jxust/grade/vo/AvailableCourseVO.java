package com.jxust.grade.vo;

import java.io.Serializable;
import java.math.BigDecimal;

public class AvailableCourseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long teachingClassId;
    private Long courseId;
    private String tcName;
    private String courseNo;
    private String courseName;
    private BigDecimal credit;
    private String courseType;
    private String teacherName;
    private Integer capacity;
    private Integer enrolledCount;
    private Integer scheduleDay;
    private Integer startSection;
    private Integer endSection;
    private Integer startWeek;
    private Integer endWeek;
    private String location;
    private Boolean enrolled;
    private Boolean full;
    private Boolean conflict;
    private Boolean sameCourse;
    private String conflictWith;

    public Long getTeachingClassId() { return teachingClassId; }
    public void setTeachingClassId(Long teachingClassId) { this.teachingClassId = teachingClassId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getTcName() { return tcName; }
    public void setTcName(String tcName) { this.tcName = tcName; }
    public String getCourseNo() { return courseNo; }
    public void setCourseNo(String courseNo) { this.courseNo = courseNo; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }
    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(Integer enrolledCount) { this.enrolledCount = enrolledCount; }
    public Integer getScheduleDay() { return scheduleDay; }
    public void setScheduleDay(Integer scheduleDay) { this.scheduleDay = scheduleDay; }
    public Integer getStartSection() { return startSection; }
    public void setStartSection(Integer startSection) { this.startSection = startSection; }
    public Integer getEndSection() { return endSection; }
    public void setEndSection(Integer endSection) { this.endSection = endSection; }
    public Integer getStartWeek() { return startWeek; }
    public void setStartWeek(Integer startWeek) { this.startWeek = startWeek; }
    public Integer getEndWeek() { return endWeek; }
    public void setEndWeek(Integer endWeek) { this.endWeek = endWeek; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Boolean getEnrolled() { return enrolled; }
    public void setEnrolled(Boolean enrolled) { this.enrolled = enrolled; }
    public Boolean getFull() { return full; }
    public void setFull(Boolean full) { this.full = full; }
    public Boolean getConflict() { return conflict; }
    public void setConflict(Boolean conflict) { this.conflict = conflict; }
    public Boolean getSameCourse() { return sameCourse; }
    public void setSameCourse(Boolean sameCourse) { this.sameCourse = sameCourse; }
    public String getConflictWith() { return conflictWith; }
    public void setConflictWith(String conflictWith) { this.conflictWith = conflictWith; }

    public String getScheduleText() {
        String[] days = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        if (scheduleDay == null || scheduleDay < 1 || scheduleDay > 7) return "";
        String week = (startWeek == null ? 1 : startWeek) + "-" + (endWeek == null ? 16 : endWeek) + "周";
        return "第" + week + " " + days[scheduleDay] + " 第" + startSection + "-" + endSection + "节";
    }

}
