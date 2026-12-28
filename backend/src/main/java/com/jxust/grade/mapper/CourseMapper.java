package com.jxust.grade.mapper;

import com.jxust.grade.entity.Course;
import com.jxust.grade.vo.CourseVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程 Mapper
 */
public interface CourseMapper {

    List<CourseVO> list(@Param("keyword") String keyword, @Param("collegeId") Long collegeId,
                        @Param("courseType") String courseType, @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword, @Param("collegeId") Long collegeId,
               @Param("courseType") String courseType);

    List<CourseVO> listAll(@Param("keyword") String keyword, @Param("collegeId") Long collegeId);

    Course findById(Long id);

    CourseVO findVOById(Long id);

    int insert(Course course);

    int update(Course course);

    int deleteById(Long id);

    int countTeachingClasses(Long courseId);
}