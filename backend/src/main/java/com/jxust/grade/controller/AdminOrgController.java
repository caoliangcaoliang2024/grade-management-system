package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.dto.OrgDto;
import com.jxust.grade.entity.College;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.OrgService;
import com.jxust.grade.vo.ClassVO;
import com.jxust.grade.vo.MajorVO;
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
 * 管理员：学院 / 专业 / 班级管理
 */
@RestController
@RequestMapping("/api/admin")
@RequireRole("ADMIN")
public class AdminOrgController {

    private final OrgService orgService;

    public AdminOrgController(OrgService orgService) {
        this.orgService = orgService;
    }

    // ------------------------------------------------------------ 学院
    @GetMapping("/colleges")
    public Result<List<College>> listColleges() {
        return Result.ok(orgService.listColleges());
    }

    @PostMapping("/colleges")
    public Result<Void> createCollege(@Valid @RequestBody OrgDto.CollegeSave req) {
        orgService.saveCollege(req);
        return Result.ok("学院添加成功", null);
    }

    @PutMapping("/colleges")
    public Result<Void> updateCollege(@Valid @RequestBody OrgDto.CollegeSave req) {
        orgService.saveCollege(req);
        return Result.ok("学院已更新", null);
    }

    @DeleteMapping("/colleges/{id}")
    public Result<Void> deleteCollege(@PathVariable Long id) {
        orgService.deleteCollege(id);
        return Result.ok("学院已删除", null);
    }

    // ------------------------------------------------------------ 专业
    @GetMapping("/majors")
    public Result<List<MajorVO>> listMajors(@RequestParam(required = false) Long collegeId) {
        return Result.ok(orgService.listMajors(collegeId));
    }

    @PostMapping("/majors")
    public Result<Void> createMajor(@Valid @RequestBody OrgDto.MajorSave req) {
        orgService.saveMajor(req);
        return Result.ok("专业添加成功", null);
    }

    @PutMapping("/majors")
    public Result<Void> updateMajor(@Valid @RequestBody OrgDto.MajorSave req) {
        orgService.saveMajor(req);
        return Result.ok("专业已更新", null);
    }

    @DeleteMapping("/majors/{id}")
    public Result<Void> deleteMajor(@PathVariable Long id) {
        orgService.deleteMajor(id);
        return Result.ok("专业已删除", null);
    }

    // ------------------------------------------------------------ 班级
    @GetMapping("/classes")
    public Result<List<ClassVO>> listClasses(@RequestParam(required = false) Long majorId,
                                             @RequestParam(required = false) Long collegeId,
                                             @RequestParam(required = false) String keyword) {
        return Result.ok(orgService.listClasses(majorId, collegeId, keyword));
    }

    @PostMapping("/classes")
    public Result<Void> createClass(@Valid @RequestBody OrgDto.ClassSave req) {
        orgService.saveClass(req);
        return Result.ok("班级添加成功", null);
    }

    @PutMapping("/classes")
    public Result<Void> updateClass(@Valid @RequestBody OrgDto.ClassSave req) {
        orgService.saveClass(req);
        return Result.ok("班级已更新", null);
    }

    @DeleteMapping("/classes/{id}")
    public Result<Void> deleteClass(@PathVariable Long id) {
        orgService.deleteClass(id);
        return Result.ok("班级已删除", null);
    }
}