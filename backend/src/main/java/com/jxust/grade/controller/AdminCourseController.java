package com.jxust.grade.controller;

import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.CourseDto;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.CourseService;
import com.jxust.grade.vo.CourseVO;
import com.jxust.grade.vo.TeachingClassVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理员：课程 / 学期 / 教学班管理
 */
@RestController
@RequestMapping("/api/admin")
@RequireRole("ADMIN")
public class AdminCourseController {

    private final CourseService courseService;

    public AdminCourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // ------------------------------------------------------------ 课程
    @GetMapping("/courses")
    public Result<PageResult<CourseVO>> listCourses(@RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) Long collegeId,
                                                    @RequestParam(required = false) String courseType,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        return Result.ok(courseService.listCourses(keyword, collegeId, courseType, page, size));
    }

    @PostMapping("/courses")
    public Result<Void> createCourse(@Valid @RequestBody CourseDto.CourseSave req) {
        courseService.saveCourse(req);
        return Result.ok("课程添加成功", null);
    }

    @PutMapping("/courses")
    public Result<Void> updateCourse(@Valid @RequestBody CourseDto.CourseSave req) {
        courseService.saveCourse(req);
        return Result.ok("课程已更新", null);
    }

    @DeleteMapping("/courses/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return Result.ok("课程已删除", null);
    }

    // ------------------------------------------------------------ 学期
    @GetMapping("/semesters")
    public Result<List<Semester>> listSemesters() {
        return Result.ok(courseService.listSemesters());
    }

    @PostMapping("/semesters")
    public Result<Void> createSemester(@Valid @RequestBody CourseDto.SemesterSave req) {
        courseService.saveSemester(req);
        return Result.ok("学期添加成功", null);
    }

    @PutMapping("/semesters")
    public Result<Void> updateSemester(@Valid @RequestBody CourseDto.SemesterSave req) {
        courseService.saveSemester(req);
        return Result.ok("学期已更新", null);
    }

    @DeleteMapping("/semesters/{id}")
    public Result<Void> deleteSemester(@PathVariable Long id) {
        courseService.deleteSemester(id);
        return Result.ok("学期已删除", null);
    }

    @PutMapping("/semesters/{id}/current")
    public Result<Void> setCurrentSemester(@PathVariable Long id) {
        courseService.setCurrentSemester(id);
        return Result.ok("已设为当前学期", null);
    }

    // ------------------------------------------------------------ 教学班
    @GetMapping("/teaching-classes")
    public Result<PageResult<TeachingClassVO>> listTeachingClasses(@RequestParam(required = false) Long semesterId,
                                                                   @RequestParam(required = false) Long teacherId,
                                                                   @RequestParam(required = false) Long courseId,
                                                                   @RequestParam(required = false) String keyword,
                                                                   @RequestParam(required = false) Integer status,
                                                                   @RequestParam(required = false) Long collegeId,
                                                                   @RequestParam(defaultValue = "1") int page,
                                                                   @RequestParam(defaultValue = "10") int size) {
        return Result.ok(courseService.listTeachingClasses(semesterId, teacherId, courseId, keyword, status, collegeId, page, size));
    }

    @GetMapping("/teaching-classes/{id}")
    public Result<TeachingClassVO> getTeachingClass(@PathVariable Long id) {
        return Result.ok(courseService.getTeachingClass(id));
    }

    @PostMapping("/teaching-classes")
    public Result<Void> createTeachingClass(@Valid @RequestBody CourseDto.TeachingClassSave req) {
        courseService.saveTeachingClass(req);
        return Result.ok("教学班创建成功", null);
    }

    @PutMapping("/teaching-classes")
    public Result<Void> updateTeachingClass(@Valid @RequestBody CourseDto.TeachingClassSave req) {
        courseService.saveTeachingClass(req);
        return Result.ok("教学班已更新", null);
    }

    @DeleteMapping("/teaching-classes/{id}")
    public Result<Void> deleteTeachingClass(@PathVariable Long id) {
        courseService.deleteTeachingClass(id);
        return Result.ok("教学班已删除", null);
    }
}