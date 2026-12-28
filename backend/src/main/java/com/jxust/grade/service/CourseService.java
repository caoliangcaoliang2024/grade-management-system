package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.dto.CourseDto;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.CollegeMapper;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.vo.CourseVO;
import com.jxust.grade.vo.TeachingClassVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程 / 学期 / 教学班管理服务
 */
@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final CollegeMapper collegeMapper;
    private final TeacherMapper teacherMapper;

    public CourseService(CourseMapper courseMapper, SemesterMapper semesterMapper,
                         TeachingClassMapper teachingClassMapper, CollegeMapper collegeMapper,
                         TeacherMapper teacherMapper) {
        this.courseMapper = courseMapper;
        this.semesterMapper = semesterMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.collegeMapper = collegeMapper;
        this.teacherMapper = teacherMapper;
    }

    // ------------------------------------------------------------ 课程
    public PageResult<CourseVO> listCourses(String keyword, Long collegeId, String courseType, int page, int size) {
        int offset = (Math.max(page, 1) - 1) * size;
        List<CourseVO> list = courseMapper.list(keyword, collegeId, courseType, offset, size);
        long total = courseMapper.count(keyword, collegeId, courseType);
        return PageResult.of(total, list);
    }

    public List<CourseVO> listAllCourses(String keyword, Long collegeId) {
        return courseMapper.listAll(keyword, collegeId);
    }

    public void saveCourse(CourseDto.CourseSave req) {
        if (collegeMapper.findById(req.collegeId()) == null) {
            throw new BusinessException("开课学院不存在");
        }
        Course c = new Course();
        c.setCourseNo(req.courseNo().trim());
        c.setName(req.name().trim());
        c.setCredit(req.credit());
        c.setHours(req.hours());
        c.setCourseType(req.courseType());
        c.setCollegeId(req.collegeId());
        c.setExamType(req.examType() == null || req.examType().isBlank() ? "闭卷" : req.examType());
        c.setDescription(req.description());
        c.setStatus(req.status() == null ? 1 : req.status());
        if (req.id() == null) {
            courseMapper.insert(c);
        } else {
            if (courseMapper.findById(req.id()) == null) {
                throw new BusinessException("课程不存在");
            }
            c.setId(req.id());
            courseMapper.update(c);
        }
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (courseMapper.countTeachingClasses(id) > 0) {
            throw new BusinessException("该课程已安排开课，无法删除，可改为停用");
        }
        courseMapper.deleteById(id);
    }

    // ------------------------------------------------------------ 学期
    public List<Semester> listSemesters() {
        return semesterMapper.list();
    }

    public Semester currentSemester() {
        return semesterMapper.findCurrent();
    }

    @Transactional
    public void saveSemester(CourseDto.SemesterSave req) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new BusinessException("结束日期不能早于开学日期");
        }
        Semester s = new Semester();
        s.setCode(req.code().trim());
        s.setName(req.name().trim());
        s.setStartDate(req.startDate());
        s.setEndDate(req.endDate());
        s.setIsCurrent(0);
        if (req.id() == null) {
            semesterMapper.insert(s);
        } else {
            if (semesterMapper.findById(req.id()) == null) {
                throw new BusinessException("学期不存在");
            }
            s.setId(req.id());
            semesterMapper.update(s);
        }
    }

    @Transactional
    public void deleteSemester(Long id) {
        if (semesterMapper.countTeachingClasses(id) > 0) {
            throw new BusinessException("该学期已安排教学班，无法删除");
        }
        semesterMapper.deleteById(id);
    }

    @Transactional
    public void setCurrentSemester(Long id) {
        if (semesterMapper.findById(id) == null) {
            throw new BusinessException("学期不存在");
        }
        semesterMapper.clearCurrent();
        semesterMapper.setCurrent(id);
    }

    // ------------------------------------------------------------ 教学班
    public PageResult<TeachingClassVO> listTeachingClasses(Long semesterId, Long teacherId, Long courseId,
                                                           String keyword, Integer status, Long collegeId,
                                                           int page, int size) {
        int offset = (Math.max(page, 1) - 1) * size;
        List<TeachingClassVO> list = teachingClassMapper.list(semesterId, teacherId, courseId, keyword,
                status, collegeId, offset, size);
        long total = teachingClassMapper.count(semesterId, teacherId, courseId, keyword, status, collegeId);
        return PageResult.of(total, list);
    }

    public TeachingClassVO getTeachingClass(Long id) {
        TeachingClassVO vo = teachingClassMapper.findVOById(id);
        if (vo == null) {
            throw new BusinessException("教学班不存在");
        }
        return vo;
    }

    public void saveTeachingClass(CourseDto.TeachingClassSave req) {
        if (req.startSection() > req.endSection()) {
            throw new BusinessException("开始节次不能大于结束节次");
        }
        int sw = req.startWeek() == null ? 1 : req.startWeek();
        int ew = req.endWeek() == null ? 16 : req.endWeek();
        if (sw > ew) {
            throw new BusinessException("起始周不能大于结束周");
        }
        Course course = courseMapper.findById(req.courseId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (teacherMapper.findById(req.teacherId()) == null) {
            throw new BusinessException("授课教师不存在");
        }
        if (semesterMapper.findById(req.semesterId()) == null) {
            throw new BusinessException("开课学期不存在");
        }
        TeachingClass tc = new TeachingClass();
        tc.setCourseId(req.courseId());
        tc.setTeacherId(req.teacherId());
        tc.setSemesterId(req.semesterId());
        tc.setCapacity(req.capacity());
        tc.setScheduleDay(req.scheduleDay());
        tc.setStartSection(req.startSection());
        tc.setEndSection(req.endSection());
        tc.setStartWeek(sw);
        tc.setEndWeek(ew);
        tc.setLocation(req.location());
        tc.setStatus(req.status() == null ? 1 : req.status());

        if (req.id() == null) {
            String className = req.className();
            if (className == null || className.isBlank()) {
                long seq = teachingClassMapper.count(null, null, req.courseId(), null, null, null) + 1;
                className = String.format("%s%02d班", course.getName(), seq);
            }
            tc.setClassName(className.trim());
            teachingClassMapper.insert(tc);
        } else {
            TeachingClass old = teachingClassMapper.findById(req.id());
            if (old == null) {
                throw new BusinessException("教学班不存在");
            }
            tc.setId(req.id());
            tc.setClassName(req.className() == null || req.className().isBlank() ? old.getClassName() : req.className().trim());
            teachingClassMapper.update(tc);
        }
    }

    @Transactional
    public void deleteTeachingClass(Long id) {
        if (teachingClassMapper.countEnrollments(id) > 0) {
            throw new BusinessException("该教学班已有选课记录，无法删除");
        }
        teachingClassMapper.deleteById(id);
    }
}