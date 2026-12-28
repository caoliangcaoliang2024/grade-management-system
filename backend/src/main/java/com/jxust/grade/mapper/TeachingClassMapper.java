package com.jxust.grade.mapper;

import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.vo.AvailableCourseVO;
import com.jxust.grade.vo.TeachingClassVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教学班（开课） Mapper
 */
public interface TeachingClassMapper {

    List<TeachingClassVO> list(@Param("semesterId") Long semesterId, @Param("teacherId") Long teacherId,
                               @Param("courseId") Long courseId, @Param("keyword") String keyword,
                               @Param("status") Integer status, @Param("collegeId") Long collegeId,
                               @Param("offset") int offset, @Param("size") int size);

    long count(@Param("semesterId") Long semesterId, @Param("teacherId") Long teacherId,
               @Param("courseId") Long courseId, @Param("keyword") String keyword,
               @Param("status") Integer status, @Param("collegeId") Long collegeId);

    TeachingClassVO findVOById(Long id);

    TeachingClass findById(Long id);

    int insert(TeachingClass teachingClass);

    int update(TeachingClass teachingClass);

    int deleteById(Long id);

    int countEnrollments(Long teachingClassId);

    List<AvailableCourseVO> listAvailable(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId,
                                          @Param("keyword") String keyword);
}