package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.dto.OrgDto;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.entity.College;
import com.jxust.grade.entity.Major;
import com.jxust.grade.mapper.ClazzMapper;
import com.jxust.grade.mapper.CollegeMapper;
import com.jxust.grade.mapper.MajorMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.vo.ClassVO;
import com.jxust.grade.vo.MajorVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 组织架构服务：学院、专业、行政班
 */
@Service
public class OrgService {

    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final ClazzMapper clazzMapper;
    private final TeacherMapper teacherMapper;

    public OrgService(CollegeMapper collegeMapper, MajorMapper majorMapper,
                      ClazzMapper clazzMapper, TeacherMapper teacherMapper) {
        this.collegeMapper = collegeMapper;
        this.majorMapper = majorMapper;
        this.clazzMapper = clazzMapper;
        this.teacherMapper = teacherMapper;
    }

    // ------------------------------------------------------------ 学院
    public List<College> listColleges() {
        return collegeMapper.list();
    }

    public void saveCollege(OrgDto.CollegeSave req) {
        College c = new College();
        c.setCode(req.code().trim());
        c.setName(req.name().trim());
        c.setDean(req.dean());
        c.setPhone(req.phone());
        if (req.id() == null) {
            collegeMapper.insert(c);
        } else {
            if (collegeMapper.findById(req.id()) == null) {
                throw new BusinessException("学院不存在");
            }
            c.setId(req.id());
            collegeMapper.update(c);
        }
    }

    @Transactional
    public void deleteCollege(Long id) {
        if (collegeMapper.countMajors(id) > 0) {
            throw new BusinessException("该学院下存在专业，无法删除");
        }
        if (collegeMapper.countCourses(id) > 0) {
            throw new BusinessException("该学院下存在课程，无法删除");
        }
        if (teacherMapper.countByCollege(id) > 0) {
            throw new BusinessException("该学院下存在教师，无法删除");
        }
        collegeMapper.deleteById(id);
    }

    // ------------------------------------------------------------ 专业
    public List<MajorVO> listMajors(Long collegeId) {
        return majorMapper.list(collegeId);
    }

    public void saveMajor(OrgDto.MajorSave req) {
        if (collegeMapper.findById(req.collegeId()) == null) {
            throw new BusinessException("所属学院不存在");
        }
        Major m = new Major();
        m.setCollegeId(req.collegeId());
        m.setCode(req.code().trim());
        m.setName(req.name().trim());
        m.setDegree(req.degree() == null || req.degree().isBlank() ? "工学学士" : req.degree());
        m.setDuration(req.duration() == null ? 4 : req.duration());
        if (req.id() == null) {
            majorMapper.insert(m);
        } else {
            if (majorMapper.findById(req.id()) == null) {
                throw new BusinessException("专业不存在");
            }
            m.setId(req.id());
            majorMapper.update(m);
        }
    }

    @Transactional
    public void deleteMajor(Long id) {
        if (majorMapper.countClasses(id) > 0) {
            throw new BusinessException("该专业下存在班级，无法删除");
        }
        majorMapper.deleteById(id);
    }

    // ------------------------------------------------------------ 行政班
    public List<ClassVO> listClasses(Long majorId, Long collegeId, String keyword) {
        return clazzMapper.list(majorId, collegeId, keyword);
    }

    public void saveClass(OrgDto.ClassSave req) {
        if (majorMapper.findById(req.majorId()) == null) {
            throw new BusinessException("所属专业不存在");
        }
        if (req.counselorId() != null && teacherMapper.findById(req.counselorId()) == null) {
            throw new BusinessException("班主任教师不存在");
        }
        Clazz c = new Clazz();
        c.setMajorId(req.majorId());
        c.setGrade(req.grade());
        c.setName(req.name().trim());
        c.setCounselorId(req.counselorId());
        if (req.id() == null) {
            clazzMapper.insert(c);
        } else {
            if (clazzMapper.findById(req.id()) == null) {
                throw new BusinessException("班级不存在");
            }
            c.setId(req.id());
            clazzMapper.update(c);
        }
    }

    @Transactional
    public void deleteClass(Long id) {
        if (clazzMapper.countStudents(id) > 0) {
            throw new BusinessException("该班级下存在学生，无法删除");
        }
        clazzMapper.deleteById(id);
    }
}