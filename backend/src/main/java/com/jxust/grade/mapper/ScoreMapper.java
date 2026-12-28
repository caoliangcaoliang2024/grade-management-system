package com.jxust.grade.mapper;

import com.jxust.grade.entity.Score;
import com.jxust.grade.vo.ScoreVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 成绩 Mapper
 */
public interface ScoreMapper {

    int insert(Score score);

    Score findByEnrollmentId(Long enrollmentId);

    Score findById(Long id);

    /** 保存草稿成绩（仅草稿/已驳回状态可修改） */
    int updateScore(Score score);

    /** 将某教学班所有 草稿/已驳回 成绩提交审核 */
    int submitByTeachingClass(@Param("teachingClassId") Long teachingClassId,
                              @Param("teacherId") Long teacherId,
                              @Param("now") LocalDateTime now);

    /** 批量审核（通过 / 驳回） */
    int auditBatch(@Param("ids") List<Long> ids, @Param("status") Integer status,
                   @Param("auditBy") Long auditBy, @Param("auditTime") LocalDateTime auditTime,
                   @Param("remark") String remark);

    List<ScoreVO> listForAudit(@Param("semesterId") Long semesterId, @Param("teachingClassId") Long teachingClassId,
                               @Param("status") Integer status, @Param("keyword") String keyword,
                               @Param("teacherId") Long teacherId, @Param("collegeId") Long collegeId,
                               @Param("offset") int offset, @Param("size") int size);

    long countForAudit(@Param("semesterId") Long semesterId, @Param("teachingClassId") Long teachingClassId,
                       @Param("status") Integer status, @Param("keyword") String keyword,
                       @Param("teacherId") Long teacherId, @Param("collegeId") Long collegeId);

    List<Map<String, Object>> countGroupByStatus(@Param("teachingClassId") Long teachingClassId);

    int countByStatus(@Param("status") Integer status);
}