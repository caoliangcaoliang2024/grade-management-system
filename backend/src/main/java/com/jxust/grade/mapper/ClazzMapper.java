package com.jxust.grade.mapper;

import com.jxust.grade.entity.Clazz;
import com.jxust.grade.vo.ClassVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 行政班 Mapper
 */
public interface ClazzMapper {

    List<ClassVO> list(@Param("majorId") Long majorId, @Param("collegeId") Long collegeId,
                       @Param("keyword") String keyword);

    Clazz findById(Long id);

    int insert(Clazz clazz);

    int update(Clazz clazz);

    int deleteById(Long id);

    int countStudents(Long classId);
}