package com.jxust.grade.controller;

import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.ScoreDto;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.ScoreAdminService;
import com.jxust.grade.service.TeacherService;
import com.jxust.grade.util.CsvUtil;
import com.jxust.grade.vo.RosterVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 教师端接口：我的教学班、名单、成绩录入/提交、成绩分析、导出
 */
@RestController
@RequestMapping("/api/teacher")
@RequireRole("TEACHER")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(teacherService.dashboard(currentTeacherId()));
    }

    @GetMapping("/classes")
    public Result<PageResult<Map<String, Object>>> classes(@RequestParam(required = false) Long semesterId,
                                                           @RequestParam(required = false) String keyword,
                                                           @RequestParam(required = false) Integer status,
                                                           @RequestParam(defaultValue = "1") int page,
                                                           @RequestParam(defaultValue = "12") int size) {
        return Result.ok(teacherService.listClasses(currentTeacherId(), semesterId, keyword, status, page, size));
    }

    @GetMapping("/classes/{id}/roster")
    public Result<List<RosterVO>> roster(@PathVariable Long id) {
        return Result.ok(teacherService.roster(currentTeacherId(), id));
    }

    @PutMapping("/scores/save")
    public Result<Map<String, Object>> saveScores(@Valid @RequestBody ScoreDto.ScoreSave req) {
        int count = teacherService.saveScores(currentTeacherId(), req);
        return Result.ok("已保存 " + count + " 条成绩（草稿）", Map.of("count", count));
    }

    @PostMapping("/scores/{teachingClassId}/submit")
    public Result<Map<String, Object>> submit(@PathVariable Long teachingClassId) {
        int count = teacherService.submit(currentTeacherId(), teachingClassId);
        return Result.ok("已提交 " + count + " 条成绩，等待管理员审核", Map.of("count", count));
    }

    @GetMapping("/classes/{id}/analysis")
    public Result<Map<String, Object>> analysis(@PathVariable Long id) {
        return Result.ok(teacherService.analysis(currentTeacherId(), id));
    }

    @GetMapping("/classes/{id}/export")
    public void export(@PathVariable Long id, HttpServletResponse response) throws IOException {
        List<RosterVO> roster = teacherService.roster(currentTeacherId(), id);
        List<String> headers = List.of("学号", "姓名", "行政班", "平时成绩", "期末成绩", "总评成绩", "绩点", "状态", "备注");
        List<List<String>> rows = new ArrayList<>();
        for (RosterVO r : roster) {
            rows.add(List.of(nvl(r.getStudentNo()), nvl(r.getStudentName()), nvl(r.getStudentClass()),
                    num(r.getUsualScore()), num(r.getExamScore()), num(r.getTotalScore()), num(r.getGradePoint()),
                    ScoreAdminService.statusText(r.getStatus()), nvl(r.getRemark())));
        }
        CsvUtil.write(response, "教学班成绩单.csv", headers, rows);
    }

    private Long currentTeacherId() {
        return UserContext.get().getRefId();
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private String num(BigDecimal d) {
        return d == null ? "" : d.stripTrailingZeros().toPlainString();
    }
}