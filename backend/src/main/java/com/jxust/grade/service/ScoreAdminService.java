package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.dto.ScoreDto;
import com.jxust.grade.entity.Score;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.vo.ScoreVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩审核服务（管理员）
 */
@Service
public class ScoreAdminService {

    private final ScoreMapper scoreMapper;

    public ScoreAdminService(ScoreMapper scoreMapper) {
        this.scoreMapper = scoreMapper;
    }

    public PageResult<ScoreVO> listScores(Long semesterId, Long teachingClassId, Integer status, String keyword,
                                          Long teacherId, Long collegeId, int page, int size) {
        int offset = (Math.max(page, 1) - 1) * size;
        List<ScoreVO> list = scoreMapper.listForAudit(semesterId, teachingClassId, status, keyword,
                teacherId, collegeId, offset, size);
        long total = scoreMapper.countForAudit(semesterId, teachingClassId, status, keyword, teacherId, collegeId);
        return PageResult.of(total, list);
    }

    public List<ScoreVO> listAllScores(Long semesterId, Long teachingClassId, Integer status, String keyword,
                                       Long teacherId, Long collegeId) {
        return scoreMapper.listForAudit(semesterId, teachingClassId, status, keyword, teacherId, collegeId, 0, 100000);
    }

    @Transactional
    public int audit(ScoreDto.AuditRequest req, Long adminUserId) {
        boolean approve = Boolean.TRUE.equals(req.approve());
        String remark = req.remark() == null ? null : req.remark().trim();
        if (!approve && (remark == null || remark.isEmpty())) {
            throw new BusinessException("驳回成绩时必须填写驳回原因");
        }
        List<Long> validIds = new ArrayList<>();
        for (Long id : req.scoreIds()) {
            Score score = scoreMapper.findById(id);
            if (score == null) {
                throw new BusinessException("成绩记录不存在，ID=" + id);
            }
            if (score.getStatus() == null || score.getStatus() != 1) {
                throw new BusinessException("仅“待审核”状态的成绩可以审核，请刷新页面后重试");
            }
            validIds.add(id);
        }
        if (validIds.isEmpty()) {
            throw new BusinessException("请选择要审核的成绩");
        }
        return scoreMapper.auditBatch(validIds, approve ? 2 : 3, adminUserId, LocalDateTime.now(),
                approve ? (remark == null || remark.isEmpty() ? "审核通过" : remark) : remark);
    }

    public static String statusText(Integer status) {
        if (status == null) {
            return "未录入";
        }
        return switch (status) {
            case 0 -> "草稿(未提交)";
            case 1 -> "待审核";
            case 2 -> "已通过";
            case 3 -> "已驳回";
            default -> "未知";
        };
    }
}