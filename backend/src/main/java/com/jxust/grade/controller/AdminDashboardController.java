package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 管理员：数据看板与统计分析
 */
@RestController
@RequestMapping("/api/admin")
@RequireRole("ADMIN")
public class AdminDashboardController {

    private final StatService statService;

    public AdminDashboardController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statService.adminDashboard());
    }

    @GetMapping("/stats/college")
    public Result<List<Map<String, Object>>> collegeStats(@RequestParam(required = false) Long semesterId) {
        return Result.ok(statService.collegeStats(semesterId));
    }

    @GetMapping("/stats/distribution")
    public Result<List<Map<String, Object>>> distribution(@RequestParam(required = false) Long semesterId) {
        return Result.ok(statService.scoreDistribution(semesterId));
    }

    @GetMapping("/stats/trend")
    public Result<List<Map<String, Object>>> trend() {
        return Result.ok(statService.semesterTrend());
    }

    @GetMapping("/stats/top-courses")
    public Result<List<Map<String, Object>>> topCourses(@RequestParam(defaultValue = "8") int limit) {
        return Result.ok(statService.topCourses(limit));
    }
}