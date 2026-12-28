package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.dto.AuthDto;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.CollegeMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.mapper.UserMapper;
import com.jxust.grade.security.JwtUtil;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.vo.StudentVO;
import com.jxust.grade.vo.TeacherVO;
import com.jxust.grade.vo.UserInfoVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证服务：登录、获取当前用户信息、修改密码、修改个人资料
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final CollegeMapper collegeMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserMapper userMapper, TeacherMapper teacherMapper, StudentMapper studentMapper,
                       CollegeMapper collegeMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.teacherMapper = teacherMapper;
        this.studentMapper = studentMapper;
        this.collegeMapper = collegeMapper;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(AuthDto.Login req) {
        SysUser user = userMapper.findByUsername(req.username().trim());
        if (user == null || !passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        Long refId = resolveRefId(user);
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(), user.getRole(), refId);
        String token = jwtUtil.generate(loginUser);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildUserInfo(user));
        return result;
    }

    public UserInfoVO getInfo(Long userId) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return buildUserInfo(user);
    }

    public void changePassword(Long userId, AuthDto.ChangePassword req) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(req.oldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (req.oldPassword().equals(req.newPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(req.newPassword()));
    }

    @Transactional
    public void updateProfile(Long userId, AuthDto.UpdateProfile req) {
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPhone(req.phone());
        update.setEmail(req.email());
        userMapper.update(update);

        if ("TEACHER".equals(user.getRole())) {
            Teacher t = teacherMapper.findByUserId(userId);
            if (t != null) {
                t.setPhone(req.phone());
                t.setEmail(req.email());
                teacherMapper.update(t);
            }
        } else if ("STUDENT".equals(user.getRole())) {
            com.jxust.grade.entity.Student s = studentMapper.findByUserId(userId);
            if (s != null) {
                s.setPhone(req.phone());
                s.setEmail(req.email());
                studentMapper.update(s);
            }
        }
    }

    private Long resolveRefId(SysUser user) {
        if ("TEACHER".equals(user.getRole())) {
            Teacher t = teacherMapper.findByUserId(user.getId());
            return t == null ? null : t.getId();
        }
        if ("STUDENT".equals(user.getRole())) {
            com.jxust.grade.entity.Student s = studentMapper.findByUserId(user.getId());
            return s == null ? null : s.getId();
        }
        return null;
    }

    private UserInfoVO buildUserInfo(SysUser user) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setGender(user.getGender());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        if ("TEACHER".equals(user.getRole())) {
            Teacher t = teacherMapper.findByUserId(user.getId());
            if (t != null) {
                vo.setTeacherNo(t.getTeacherNo());
                vo.setTitle(t.getTitle());
                if (t.getCollegeId() != null && collegeMapper.findById(t.getCollegeId()) != null) {
                    vo.setCollegeName(collegeMapper.findById(t.getCollegeId()).getName());
                }
            }
        } else if ("STUDENT".equals(user.getRole())) {
            com.jxust.grade.entity.Student s = studentMapper.findByUserId(user.getId());
            if (s != null) {
                StudentVO sv = studentMapper.findVOById(s.getId());
                if (sv != null) {
                    vo.setStudentNo(sv.getStudentNo());
                    vo.setClassName(sv.getClassName());
                    vo.setMajorName(sv.getMajorName());
                    vo.setCollegeName(sv.getCollegeName());
                }
            }
        }
        return vo;
    }
}