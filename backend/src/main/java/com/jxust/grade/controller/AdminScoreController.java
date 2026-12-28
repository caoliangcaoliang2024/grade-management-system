package com.jxust.grade.controller;

import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.ScoreDto;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.ScoreAdminService;
import com.jxust.grade.util.CsvUtil;
import com.jxust.grade.vo.ScoreVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 管理员：成绩查询、审核、导出
 */
@RestController
@RequestMapping("/api/admin/scores")
@RequireRole("ADMIN")
public class AdminScoreController {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ScoreAdminService scoreAdminService;

    public AdminScoreController(ScoreAdminService scoreAdminService) {
        this.scoreAdminService = scoreAdminService;
    }

    @GetMapping
    public Result<PageResult<ScoreVO>> list(@RequestParam(required = false) Long semesterId,
                                            @RequestParam(required = false) Long teachingClassId,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long teacherId,
                                            @RequestParam(required = false) Long collegeId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(scoreAdminService.listScores(semesterId, teachingClassId, status, keyword,
                teacherId, collegeId, page, size));
    }

    @GetMapping("/pending-count")
    public Result<Map<String, Object>> pendingCount() {
        long total = scoreAdminService.listScores(null, null, 1, null, null, null, 1, 1).getTotal();
        return Result.ok(Map.of("count", total));
    }

    @PostMapping("/audit")
    public Result<Map<String, Object>> audit(@Valid @RequestBody ScoreDto.AuditRequest req) {
        int count = scoreAdminService.audit(req, UserContext.get().getUserId());
        String msg = Boolean.TRUE.equals(req.approve()) ? "已通过 " + count + " 条成绩" : "已驳回 " + count + " 条成绩";
        return Result.ok(msg, Map.of("count", count));
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) Long semesterId,
                       @RequestParam(required = false) Long teachingClassId,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long teacherId,
                       @RequestParam(required = false) Long collegeId,
                       HttpServletResponse response) throws IOException {
        List<ScoreVO> list = scoreAdminService.listAllScores(semesterId, teachingClassId, status, keyword, teacherId, collegeId);
        List<String> headers = List.of("学期", "教学班", "课程编号", "课程名称", "学分", "学号", "姓名", "行政班",
                "平时成绩", "期末成绩", "总评成绩", "绩点", "状态", "授课教师", "提交时间", "审核时间", "备注");
        List<List<String>> rows = new ArrayList<>();
        for (ScoreVO s : list) {
            rows.add(List.of(
                    nvl(s.getSemesterName()), nvl(s.getTcName()), nvl(s.getCourseNo()), nvl(s.getCourseName()),
                    num(s.getCredit()), nvl(s.getStudentNo()), nvl(s.getStudentName()), nvl(s.getStudentClass()),
                    num(s.getUsualScore()), num(s.getExamScore()), num(s.getTotalScore()), num(s.getGradePoint()),
                    ScoreAdminService.statusText(s.getStatus()), nvl(s.getTeacherName()),
                    s.getSubmitTime() == null ? "" : s.getSubmitTime().format(DTF),
                    s.getAuditTime() == null ? "" : s.getAuditTime().format(DTF),
                    nvl(s.getRemark())));
        }
        CsvUtil.write(response, "成绩汇总表.csv", headers, rows);
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private String num(BigDecimal d) {
        return d == null ? "" : d.stripTrailingZeros().toPlainString();
    }
}