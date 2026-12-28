package com.jxust.grade.mapper;

import com.jxust.grade.entity.Teacher;
import com.jxust.grade.vo.TeacherVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教师 Mapper
 */
public interface TeacherMapper {

    List<TeacherVO> list(@Param("keyword") String keyword, @Param("collegeId") Long collegeId);

    Teacher findById(Long id);

    Teacher findByUserId(Long userId);

    Teacher findByTeacherNo(String teacherNo);

    int insert(Teacher teacher);

    int update(Teacher teacher);

    int deleteById(Long id);

    int countTeachingClasses(Long teacherId);

    int countByCollege(Long collegeId);
}