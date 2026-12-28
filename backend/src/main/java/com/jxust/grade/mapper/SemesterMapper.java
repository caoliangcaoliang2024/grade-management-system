package com.jxust.grade.mapper;

import com.jxust.grade.entity.Semester;

import java.util.List;

/**
 * 学期 Mapper
 */
public interface SemesterMapper {

    List<Semester> list();

    Semester findById(Long id);

    Semester findCurrent();

    int insert(Semester semester);

    int update(Semester semester);

    int deleteById(Long id);

    int clearCurrent();

    int setCurrent(Long id);

    int countTeachingClasses(Long semesterId);
}