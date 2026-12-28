package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.dto.UserDto;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.ClazzMapper;
import com.jxust.grade.mapper.CollegeMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.mapper.UserMapper;
import com.jxust.grade.vo.StudentVO;
import com.jxust.grade.vo.TeacherVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学生 / 教师账号管理服务（管理员使用）
 */
@Service
public class UserAdminService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final ClazzMapper clazzMapper;
    private final CollegeMapper collegeMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserAdminService(UserMapper userMapper, StudentMapper studentMapper, TeacherMapper teacherMapper,
                            ClazzMapper clazzMapper, CollegeMapper collegeMapper) {
        this.userMapper = userMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.clazzMapper = clazzMapper;
        this.collegeMapper = collegeMapper;
    }

    // ------------------------------------------------------------ 学生
    public PageResult<StudentVO> listStudents(String keyword, Long classId, Long majorId, Long collegeId, int page, int size) {
        int offset = (Math.max(page, 1) - 1) * size;
        List<StudentVO> list = studentMapper.list(keyword, classId, majorId, collegeId, offset, size);
        long total = studentMapper.count(keyword, classId, majorId, collegeId);
        return PageResult.of(total, list);
    }

    public StudentVO getStudent(Long id) {
        StudentVO vo = studentMapper.findVOById(id);
        if (vo == null) {
            throw new BusinessException("学生不存在");
        }
        return vo;
    }

    @Transactional
    public void createStudent(UserDto.StudentSave req) {
        if (clazzMapper.findById(req.classId()) == null) {
            throw new BusinessException("所属班级不存在");
        }
        if (studentMapper.findByStudentNo(req.studentNo()) != null || userMapper.findByUsername(req.studentNo()) != null) {
            throw new BusinessException("学号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(req.studentNo().trim());
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setRealName(req.name().trim());
        user.setRole("STUDENT");
        user.setGender(req.gender());
        user.setPhone(req.phone());
        user.setEmail(req.email());
        user.setStatus(req.status() == null ? 1 : req.status());
        userMapper.insert(user);

        Student s = new Student();
        s.setUserId(user.getId());
        s.setStudentNo(req.studentNo().trim());
        s.setName(req.name().trim());
        s.setGender(req.gender());
        s.setClassId(req.classId());
        s.setPhone(req.phone());
        s.setEmail(req.email());
        s.setStatus(req.status() == null ? 1 : req.status());
        studentMapper.insert(s);
    }

    @Transactional
    public void updateStudent(UserDto.StudentSave req) {
        if (req.id() == null) {
            throw new BusinessException("学生ID不能为空");
        }
        Student old = studentMapper.findById(req.id());
        if (old == null) {
            throw new BusinessException("学生不存在");
        }
        if (clazzMapper.findById(req.classId()) == null) {
            throw new BusinessException("所属班级不存在");
        }
        Student s = new Student();
        s.setId(old.getId());
        s.setUserId(old.getUserId());
        s.setStudentNo(old.getStudentNo());
        s.setName(req.name().trim());
        s.setGender(req.gender());
        s.setClassId(req.classId());
        s.setPhone(req.phone());
        s.setEmail(req.email());
        s.setStatus(req.status() == null ? old.getStatus() : req.status());
        studentMapper.update(s);

        SysUser user = new SysUser();
        user.setId(old.getUserId());
        user.setRealName(req.name().trim());
        user.setGender(req.gender());
        user.setPhone(req.phone());
        user.setEmail(req.email());
        userMapper.update(user);
        userMapper.updateStatus(old.getUserId(), s.getStatus());
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student old = studentMapper.findById(id);
        if (old == null) {
            throw new BusinessException("学生不存在");
        }
        if (studentMapper.countEnrollments(id) > 0) {
            throw new BusinessException("该学生存在选课或成绩记录，无法删除，可将学籍状态改为休学");
        }
        studentMapper.deleteById(id);
        userMapper.deleteById(old.getUserId());
    }

    // ------------------------------------------------------------ 教师
    public List<TeacherVO> listTeachers(String keyword, Long collegeId) {
        return teacherMapper.list(keyword, collegeId);
    }

    @Transactional
    public void createTeacher(UserDto.TeacherSave req) {
        if (collegeMapper.findById(req.collegeId()) == null) {
            throw new BusinessException("所属学院不存在");
        }
        if (teacherMapper.findByTeacherNo(req.teacherNo()) != null || userMapper.findByUsername(req.teacherNo()) != null) {
            throw new BusinessException("工号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(req.teacherNo().trim());
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setRealName(req.name().trim());
        user.setRole("TEACHER");
        user.setGender(req.gender());
        user.setPhone(req.phone());
        user.setEmail(req.email());
        user.setStatus(req.status() == null ? 1 : req.status());
        userMapper.insert(user);

        Teacher t = new Teacher();
        t.setUserId(user.getId());
        t.setTeacherNo(req.teacherNo().trim());
        t.setName(req.name().trim());
        t.setGender(req.gender());
        t.setTitle(req.title());
        t.setCollegeId(req.collegeId());
        t.setPhone(req.phone());
        t.setEmail(req.email());
        teacherMapper.insert(t);
    }

    @Transactional
    public void updateTeacher(UserDto.TeacherSave req) {
        if (req.id() == null) {
            throw new BusinessException("教师ID不能为空");
        }
        Teacher old = teacherMapper.findById(req.id());
        if (old == null) {
            throw new BusinessException("教师不存在");
        }
        if (collegeMapper.findById(req.collegeId()) == null) {
            throw new BusinessException("所属学院不存在");
        }
        Teacher t = new Teacher();
        t.setId(old.getId());
        t.setUserId(old.getUserId());
        t.setTeacherNo(old.getTeacherNo());
        t.setName(req.name().trim());
        t.setGender(req.gender());
        t.setTitle(req.title());
        t.setCollegeId(req.collegeId());
        t.setPhone(req.phone());
        t.setEmail(req.email());
        teacherMapper.update(t);

        SysUser user = new SysUser();
        user.setId(old.getUserId());
        user.setRealName(req.name().trim());
        user.setGender(req.gender());
        user.setPhone(req.phone());
        user.setEmail(req.email());
        userMapper.update(user);
        if (req.status() != null) {
            userMapper.updateStatus(old.getUserId(), req.status());
        }
    }

    @Transactional
    public void deleteTeacher(Long id) {
        Teacher old = teacherMapper.findById(id);
        if (old == null) {
            throw new BusinessException("教师不存在");
        }
        if (teacherMapper.countTeachingClasses(id) > 0) {
            throw new BusinessException("该教师存在授课安排，无法删除");
        }
        teacherMapper.deleteById(id);
        userMapper.deleteById(old.getUserId());
    }

    // ------------------------------------------------------------ 重置密码
    @Transactional
    public void resetPassword(Long userId, UserDto.ResetPassword req) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(req.newPassword()));
    }
}