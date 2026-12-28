package com.jxust.grade.mapper;

import com.jxust.grade.entity.College;

import java.util.List;

/**
 * 学院 Mapper
 */
public interface CollegeMapper {

    List<College> list();

    College findById(Long id);

    int insert(College college);

    int update(College college);

    int deleteById(Long id);

    int countMajors(Long collegeId);

    int countCourses(Long collegeId);
}