package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.dto.ScoreDto;
import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.entity.Score;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.EnrollmentMapper;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.StatMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.util.ScoreUtil;
import com.jxust.grade.vo.RosterVO;
import com.jxust.grade.vo.TeachingClassVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 教师端服务：我的教学班、成绩录入与提交、成绩分析
 */
@Service
public class TeacherService {

    private final TeachingClassMapper teachingClassMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final ScoreMapper scoreMapper;
    private final StatMapper statMapper;

    public TeacherService(TeachingClassMapper teachingClassMapper, EnrollmentMapper enrollmentMapper,
                          ScoreMapper scoreMapper, StatMapper statMapper) {
        this.teachingClassMapper = teachingClassMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.scoreMapper = scoreMapper;
        this.statMapper = statMapper;
    }

    public Map<String, Object> dashboard(Long teacherId) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("overview", statMapper.teacherOverview(teacherId));
        List<TeachingClassVO> classes = teachingClassMapper.list(null, teacherId, null, null, null, null, 0, 100);
        res.put("classes", classes);
        return res;
    }

    /**
     * 我的教学班列表（含成绩录入进度统计）
     */
    public PageResult<Map<String, Object>> listClasses(Long teacherId, Long semesterId, String keyword,
                                                       Integer status, int page, int size) {
        int offset = (Math.max(page, 1) - 1) * size;
        List<TeachingClassVO> list = teachingClassMapper.list(semesterId, teacherId, null, keyword, status, null, offset, size);
        long total = teachingClassMapper.count(semesterId, teacherId, null, keyword, status, null);

        List<Map<String, Object>> rows = new ArrayList<>();
        for (TeachingClassVO vo : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("info", vo);
            item.put("counts", buildCounts(vo));
            rows.add(item);
        }
        return PageResult.of(total, rows);
    }

    private Map<String, Object> buildCounts(TeachingClassVO vo) {
        int total = vo.getEnrolledCount() == null ? 0 : vo.getEnrolledCount();
        int draft = 0, pending = 0, approved = 0, rejected = 0, entered = 0;
        List<Map<String, Object>> groups = scoreMapper.countGroupByStatus(vo.getId());
        for (Map<String, Object> g : groups) {
            int st = ((Number) g.get("status")).intValue();
            int cnt = ((Number) g.get("cnt")).intValue();
            int full = g.get("fullCnt") == null ? 0 : ((Number) g.get("fullCnt")).intValue();
            switch (st) {
                case 0 -> draft += cnt;
                case 1 -> pending += cnt;
                case 2 -> approved += cnt;
                case 3 -> rejected += cnt;
                default -> { }
            }
            entered += full;
        }
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("total", total);
        counts.put("entered", entered);
        counts.put("notEntered", Math.max(0, total - entered));
        counts.put("draft", draft);
        counts.put("pending", pending);
        counts.put("approved", approved);
        counts.put("rejected", rejected);
        return counts;
    }

    private TeachingClass requireOwnClass(Long teacherId, Long teachingClassId) {
        TeachingClass tc = teachingClassMapper.findById(teachingClassId);
        if (tc == null) {
            throw new BusinessException("教学班不存在");
        }
        if (!tc.getTeacherId().equals(teacherId)) {
            throw new BusinessException(403, "无权操作该教学班");
        }
        return tc;
    }

    public List<RosterVO> roster(Long teacherId, Long teachingClassId) {
        requireOwnClass(teacherId, teachingClassId);
        return enrollmentMapper.listRoster(teachingClassId);
    }

    /**
     * 保存成绩草稿（可部分保存，仅草稿/已驳回状态可修改）
     */
    @Transactional
    public int saveScores(Long teacherId, ScoreDto.ScoreSave req) {
        requireOwnClass(teacherId, req.teachingClassId());
        LocalDateTime now = LocalDateTime.now();
        int updated = 0;
        for (ScoreDto.ScoreItem item : req.items()) {
            Score score = null;
            if (item.scoreId() != null) {
                score = scoreMapper.findById(item.scoreId());
            } else if (item.enrollmentId() != null) {
                score = scoreMapper.findByEnrollmentId(item.enrollmentId());
            }
            if (score == null) {
                throw new BusinessException("成绩记录不存在，请刷新页面后重试");
            }
            Enrollment enrollment = enrollmentMapper.findById(score.getEnrollmentId());
            if (enrollment == null || !enrollment.getTeachingClassId().equals(req.teachingClassId())) {
                throw new BusinessException("成绩记录与教学班不匹配");
            }
            if (score.getStatus() == null || (score.getStatus() != 0 && score.getStatus() != 3)) {
                throw new BusinessException("学生 " + item.enrollmentId() + " 的成绩已提交审核或已通过，不能修改");
            }
            BigDecimal total = ScoreUtil.calcTotal(item.usualScore(), item.examScore());
            BigDecimal gp = ScoreUtil.calcGradePoint(total);

            Score update = new Score();
            update.setId(score.getId());
            update.setUsualScore(item.usualScore());
            update.setExamScore(item.examScore());
            update.setTotalScore(total);
            update.setGradePoint(gp);
            update.setInputBy(teacherId);
            update.setInputTime(now);
            if (scoreMapper.updateScore(update) == 0) {
                throw new BusinessException("成绩已被提交或审核，保存失败，请刷新后重试");
            }
            updated++;
        }
        return updated;
    }

    /**
     * 提交教学班成绩进入审核流程
     */
    @Transactional
    public int submit(Long teacherId, Long teachingClassId) {
        requireOwnClass(teacherId, teachingClassId);
        List<RosterVO> roster = enrollmentMapper.listRoster(teachingClassId);
        if (roster.isEmpty()) {
            throw new BusinessException("该教学班暂无选课学生，无法提交成绩");
        }
        int approved = 0, pending = 0, editable = 0, incomplete = 0;
        for (RosterVO r : roster) {
            int st = r.getStatus() == null ? 0 : r.getStatus();
            if (st == 2) {
                approved++;
            } else if (st == 1) {
                pending++;
            } else {
                editable++;
                if (r.getUsualScore() == null || r.getExamScore() == null) {
                    incomplete++;
                }
            }
        }
        if (pending > 0) {
            throw new BusinessException("该教学班有 " + pending + " 条成绩正在审核中，请等待管理员审核完成后再操作");
        }
        if (editable == 0) {
            throw new BusinessException(approved > 0 ? "该教学班成绩已全部审核通过，无需重复提交" : "没有可提交的成绩");
        }
        if (incomplete > 0) {
            throw new BusinessException("尚有 " + incomplete + " 名学生的平时或期末成绩未录入，请全部录入后再提交审核");
        }
        return scoreMapper.submitByTeachingClass(teachingClassId, teacherId, LocalDateTime.now());
    }

    /**
     * 教学班成绩分析（基于已审核通过的成绩）
     */
    public Map<String, Object> analysis(Long teacherId, Long teachingClassId) {
        requireOwnClass(teacherId, teachingClassId);
        Map<String, Object> summary = statMapper.tcScoreSummary(teachingClassId);
        if (summary == null) {
            summary = new HashMap<>();
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("summary", summary);
        res.put("distribution", statMapper.tcScoreDistribution(teachingClassId));
        return res;
    }
}