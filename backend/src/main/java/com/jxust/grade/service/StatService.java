package com.jxust.grade.service;

import com.jxust.grade.entity.Semester;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.StatMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计分析服务（管理员看板）
 */
@Service
public class StatService {

    private final StatMapper statMapper;
    private final ScoreMapper scoreMapper;
    private final SemesterMapper semesterMapper;

    public StatService(StatMapper statMapper, ScoreMapper scoreMapper, SemesterMapper semesterMapper) {
        this.statMapper = statMapper;
        this.scoreMapper = scoreMapper;
        this.semesterMapper = semesterMapper;
    }

    public Map<String, Object> adminDashboard() {
        Semester current = semesterMapper.findCurrent();
        Long currentId = current == null ? null : current.getId();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("counts", statMapper.overviewCounts());
        res.put("overall", statMapper.scoreOverview(null));
        res.put("currentSemester", current);
        res.put("currentOverview", statMapper.scoreOverview(currentId));
        res.put("pendingAudit", scoreMapper.countByStatus(1));
        res.put("rejectedCount", scoreMapper.countByStatus(3));
        res.put("collegeStats", statMapper.collegeStats(null));
        res.put("distribution", statMapper.scoreDistribution(currentId));
        res.put("trend", statMapper.semesterTrend());
        res.put("topCourses", statMapper.topCourses(8));
        return res;
    }

    public List<Map<String, Object>> collegeStats(Long semesterId) {
        return statMapper.collegeStats(semesterId);
    }

    public List<Map<String, Object>> scoreDistribution(Long semesterId) {
        return statMapper.scoreDistribution(semesterId);
    }

    public List<Map<String, Object>> semesterTrend() {
        return statMapper.semesterTrend();
    }

    public List<Map<String, Object>> topCourses(int limit) {
        return statMapper.topCourses(limit);
    }
}