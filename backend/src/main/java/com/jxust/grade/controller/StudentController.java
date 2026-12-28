package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.dto.ScoreDto;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.StudentService;
import com.jxust.grade.util.CsvUtil;
import com.jxust.grade.vo.AvailableCourseVO;
import com.jxust.grade.vo.EnrollmentVO;
import com.jxust.grade.vo.StudentVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
 * 学生端接口：选课、退课、我的课程、成绩查询、成绩单导出
 */
@RestController
@RequestMapping("/api/student")
@RequireRole("STUDENT")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(studentService.dashboard(currentStudentId()));
    }

    @GetMapping("/available-courses")
    public Result<List<AvailableCourseVO>> availableCourses(@RequestParam(required = false) String keyword) {
        return Result.ok(studentService.availableCourses(currentStudentId(), keyword));
    }

    @PostMapping("/enrollments")
    public Result<Void> enroll(@Valid @RequestBody ScoreDto.EnrollRequest req) {
        studentService.enroll(currentStudentId(), req.teachingClassId());
        return Result.ok("选课成功", null);
    }

    @DeleteMapping("/enrollments/{id}")
    public Result<Void> drop(@PathVariable Long id) {
        studentService.drop(currentStudentId(), id);
        return Result.ok("退课成功", null);
    }

    @GetMapping("/courses")
    public Result<List<EnrollmentVO>> myCourses(@RequestParam(required = false) Long semesterId) {
        return Result.ok(studentService.myCourses(currentStudentId(), semesterId));
    }

    @GetMapping("/scores")
    public Result<List<EnrollmentVO>> scores(@RequestParam(required = false) Long semesterId) {
        return Result.ok(studentService.scores(currentStudentId(), semesterId));
    }

    @GetMapping("/transcript")
    public Result<Map<String, Object>> transcript() {
        return Result.ok(studentService.transcript(currentStudentId()));
    }

    @GetMapping("/transcript/export")
    public void exportTranscript(HttpServletResponse response) throws IOException {
        Map<String, Object> data = studentService.transcript(currentStudentId());
        StudentVO stu = (StudentVO) data.get("student");
        @SuppressWarnings("unchecked")
        List<EnrollmentVO> items = (List<EnrollmentVO>) data.get("items");
        List<String> headers = List.of("学期", "课程编号", "课程名称", "学分", "课程性质", "平时成绩", "期末成绩", "总评成绩", "绩点");
        List<List<String>> rows = new ArrayList<>();
        for (EnrollmentVO e : items) {
            rows.add(List.of(nvl(e.getSemesterCode()), nvl(e.getCourseNo()), nvl(e.getCourseName()),
                    num(e.getCredit()), nvl(e.getCourseType()), num(e.getUsualScore()), num(e.getExamScore()),
                    num(e.getTotalScore()), num(e.getGradePoint())));
        }
        CsvUtil.write(response, (stu.getStudentNo() + "_" + stu.getName() + "_成绩单.csv"), headers, rows);
    }

    private Long currentStudentId() {
        return UserContext.get().getRefId();
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private String num(BigDecimal d) {
        return d == null ? "" : d.stripTrailingZeros().toPlainString();
    }
}