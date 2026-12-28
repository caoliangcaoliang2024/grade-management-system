package com.jxust.grade.mapper;

import com.jxust.grade.entity.Student;
import com.jxust.grade.vo.StudentVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生 Mapper
 */
public interface StudentMapper {

    List<StudentVO> list(@Param("keyword") String keyword, @Param("classId") Long classId,
                         @Param("majorId") Long majorId, @Param("collegeId") Long collegeId,
                         @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword, @Param("classId") Long classId,
               @Param("majorId") Long majorId, @Param("collegeId") Long collegeId);

    StudentVO findVOById(Long id);

    Student findById(Long id);

    Student findByUserId(Long userId);

    Student findByStudentNo(String studentNo);

    int insert(Student student);

    int update(Student student);

    int deleteById(Long id);

    long countEnrollments(Long studentId);
}