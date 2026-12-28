package com.jxust.grade.mapper;

import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.vo.EnrollmentVO;
import com.jxust.grade.vo.RosterVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 选课记录 Mapper
 */
public interface EnrollmentMapper {

    int insert(Enrollment enrollment);

    Enrollment findById(Long id);

    Enrollment findByStudentAndTc(@Param("studentId") Long studentId, @Param("teachingClassId") Long teachingClassId);

    List<EnrollmentVO> listByStudent(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    List<RosterVO> listRoster(Long teachingClassId);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("dropTime") LocalDateTime dropTime);

    int countSameCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId,
                        @Param("semesterId") Long semesterId);

    int countPassedCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    int countActiveByTc(Long teachingClassId);
}