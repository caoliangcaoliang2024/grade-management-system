package com.jxust.grade.controller;

import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.UserDto;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.UserAdminService;
import com.jxust.grade.vo.StudentVO;
import com.jxust.grade.vo.TeacherVO;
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
 * 管理员：学生 / 教师账号管理
 */
@RestController
@RequestMapping("/api/admin")
@RequireRole("ADMIN")
public class AdminUserController {

    private final UserAdminService userAdminService;

    public AdminUserController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    // ------------------------------------------------------------ 学生
    @GetMapping("/students")
    public Result<PageResult<StudentVO>> listStudents(@RequestParam(required = false) String keyword,
                                                      @RequestParam(required = false) Long classId,
                                                      @RequestParam(required = false) Long majorId,
                                                      @RequestParam(required = false) Long collegeId,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        return Result.ok(userAdminService.listStudents(keyword, classId, majorId, collegeId, page, size));
    }

    @GetMapping("/students/{id}")
    public Result<StudentVO> getStudent(@PathVariable Long id) {
        return Result.ok(userAdminService.getStudent(id));
    }

    @PostMapping("/students")
    public Result<Void> createStudent(@Valid @RequestBody UserDto.StudentSave req) {
        userAdminService.createStudent(req);
        return Result.ok("学生添加成功，初始密码 123456", null);
    }

    @PutMapping("/students")
    public Result<Void> updateStudent(@Valid @RequestBody UserDto.StudentSave req) {
        userAdminService.updateStudent(req);
        return Result.ok("学生信息已更新", null);
    }

    @DeleteMapping("/students/{id}")
    public Result<Void> deleteStudent(@PathVariable Long id) {
        userAdminService.deleteStudent(id);
        return Result.ok("学生已删除", null);
    }

    // ------------------------------------------------------------ 教师
    @GetMapping("/teachers")
    public Result<List<TeacherVO>> listTeachers(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long collegeId) {
        return Result.ok(userAdminService.listTeachers(keyword, collegeId));
    }

    @PostMapping("/teachers")
    public Result<Void> createTeacher(@Valid @RequestBody UserDto.TeacherSave req) {
        userAdminService.createTeacher(req);
        return Result.ok("教师添加成功，初始密码 123456", null);
    }

    @PutMapping("/teachers")
    public Result<Void> updateTeacher(@Valid @RequestBody UserDto.TeacherSave req) {
        userAdminService.updateTeacher(req);
        return Result.ok("教师信息已更新", null);
    }

    @DeleteMapping("/teachers/{id}")
    public Result<Void> deleteTeacher(@PathVariable Long id) {
        userAdminService.deleteTeacher(id);
        return Result.ok("教师已删除", null);
    }

    // ------------------------------------------------------------ 重置密码
    @PutMapping("/users/{userId}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long userId, @Valid @RequestBody UserDto.ResetPassword req) {
        userAdminService.resetPassword(userId, req);
        return Result.ok("密码已重置", null);
    }
}