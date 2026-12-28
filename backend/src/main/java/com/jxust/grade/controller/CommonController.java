package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.entity.College;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.service.CourseService;
import com.jxust.grade.service.OrgService;
import com.jxust.grade.service.UserAdminService;
import com.jxust.grade.vo.ClassVO;
import com.jxust.grade.vo.CourseVO;
import com.jxust.grade.vo.MajorVO;
import com.jxust.grade.vo.TeacherVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 公共基础数据接口（登录后各角色均可访问，用于下拉选择）
 */
@RestController
@RequestMapping("/api/common")
public class CommonController {

    private final OrgService orgService;
    private final CourseService courseService;
    private final UserAdminService userAdminService;

    public CommonController(OrgService orgService, CourseService courseService, UserAdminService userAdminService) {
        this.orgService = orgService;
        this.courseService = courseService;
        this.userAdminService = userAdminService;
    }

    @GetMapping("/colleges")
    public Result<List<College>> colleges() {
        return Result.ok(orgService.listColleges());
    }

    @GetMapping("/majors")
    public Result<List<MajorVO>> majors(@RequestParam(required = false) Long collegeId) {
        return Result.ok(orgService.listMajors(collegeId));
    }

    @GetMapping("/classes")
    public Result<List<ClassVO>> classes(@RequestParam(required = false) Long majorId,
                                         @RequestParam(required = false) Long collegeId,
                                         @RequestParam(required = false) String keyword) {
        return Result.ok(orgService.listClasses(majorId, collegeId, keyword));
    }

    @GetMapping("/courses")
    public Result<List<CourseVO>> courses(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Long collegeId) {
        return Result.ok(courseService.listAllCourses(keyword, collegeId));
    }

    @GetMapping("/semesters")
    public Result<List<Semester>> semesters() {
        return Result.ok(courseService.listSemesters());
    }

    @GetMapping("/current-semester")
    public Result<Semester> currentSemester() {
        return Result.ok(courseService.currentSemester());
    }

    @GetMapping("/teachers")
    public Result<List<TeacherVO>> teachers(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long collegeId) {
        return Result.ok(userAdminService.listTeachers(keyword, collegeId));
    }
}