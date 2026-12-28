package com.jxust.grade.mapper;

import com.jxust.grade.entity.Major;
import com.jxust.grade.vo.MajorVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 专业 Mapper
 */
public interface MajorMapper {

    List<MajorVO> list(@Param("collegeId") Long collegeId);

    Major findById(Long id);

    int insert(Major major);

    int update(Major major);

    int deleteById(Long id);

    int countClasses(Long majorId);
}