package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.Enrollment;
import com.jxust.grade.entity.Score;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.EnrollmentMapper;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.StatMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.util.ScoreUtil;
import com.jxust.grade.vo.AvailableCourseVO;
import com.jxust.grade.vo.EnrollmentVO;
import com.jxust.grade.vo.StudentVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端服务：选课、退课、课表、成绩查询、成绩单
 */
@Service
public class StudentService {

    private final StudentMapper studentMapper;
    private final SemesterMapper semesterMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final CourseMapper courseMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final ScoreMapper scoreMapper;
    private final StatMapper statMapper;

    public StudentService(StudentMapper studentMapper, SemesterMapper semesterMapper,
                          TeachingClassMapper teachingClassMapper, CourseMapper courseMapper,
                          EnrollmentMapper enrollmentMapper, ScoreMapper scoreMapper, StatMapper statMapper) {
        this.studentMapper = studentMapper;
        this.semesterMapper = semesterMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.courseMapper = courseMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.scoreMapper = scoreMapper;
        this.statMapper = statMapper;
    }

    public Map<String, Object> dashboard(Long studentId) {
        StudentVO student = studentMapper.findVOById(studentId);
        if (student == null) {
            throw new BusinessException("学生信息不存在");
        }
        Semester current = semesterMapper.findCurrent();
        Map<String, Object> overall = statMapper.studentOverall(studentId);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("student", student);
        res.put("overall", overall);
        res.put("currentSemester", current);

        List<EnrollmentVO> currentCourses = current == null ? List.of()
                : enrollmentMapper.listByStudent(studentId, current.getId());
        res.put("currentCourseCount", currentCourses.size());
        res.put("currentCourses", currentCourses);

        if (overall != null && overall.get("gpa") != null) {
            res.put("classRank", statMapper.studentRankInClass(studentId, student.getClassId()));
        } else {
            res.put("classRank", null);
        }
        res.put("classSize", statMapper.classStudentCount(student.getClassId()));
        res.put("semesterStats", statMapper.studentSemesterStats(studentId));
        return res;
    }

    /**
     * 当前学期可选教学班（附带已选/容量/时间冲突/同课程标记）
     */
    public List<AvailableCourseVO> availableCourses(Long studentId, String keyword) {
        Semester current = semesterMapper.findCurrent();
        if (current == null) {
            return new ArrayList<>();
        }
        List<AvailableCourseVO> list = teachingClassMapper.listAvailable(studentId, current.getId(), keyword);
        List<EnrollmentVO> mine = enrollmentMapper.listByStudent(studentId, current.getId());
        for (AvailableCourseVO c : list) {
            boolean enrolled = false;
            boolean sameCourse = false;
            boolean conflict = false;
            String conflictWith = null;
            for (EnrollmentVO m : mine) {
                if (m.getTeachingClassId().equals(c.getTeachingClassId())) {
                    enrolled = true;
                }
                if (m.getCourseNo().equals(c.getCourseNo())) {
                    sameCourse = true;
                }
                if (!m.getTeachingClassId().equals(c.getTeachingClassId())
                        && ScoreUtil.isConflict(c.getScheduleDay(), c.getStartSection(), c.getEndSection(),
                        c.getStartWeek() == null ? 1 : c.getStartWeek(), c.getEndWeek() == null ? 16 : c.getEndWeek(),
                        m.getScheduleDay(), m.getStartSection(), m.getEndSection(),
                        m.getStartWeek() == null ? 1 : m.getStartWeek(), m.getEndWeek() == null ? 16 : m.getEndWeek())) {
                    conflict = true;
                    conflictWith = m.getCourseName() + "（" + m.getScheduleText() + "）";
                }
            }
            c.setEnrolled(enrolled);
            boolean passed = enrollmentMapper.countPassedCourse(studentId, c.getCourseId()) > 0;
            c.setSameCourse(sameCourse || passed);
            c.setConflict(conflict);
            c.setConflictWith(conflictWith);
            c.setFull(c.getEnrolledCount() != null && c.getEnrolledCount() >= c.getCapacity());
        }
        return list;
    }

    @Transactional
    public void enroll(Long studentId, Long teachingClassId) {
        Student student = studentMapper.findById(studentId);
        if (student == null || student.getStatus() == null || student.getStatus() != 1) {
            throw new BusinessException("学籍状态异常，无法选课");
        }
        Semester current = semesterMapper.findCurrent();
        if (current == null) {
            throw new BusinessException("当前没有开放选课的学期");
        }
        TeachingClass tc = teachingClassMapper.findById(teachingClassId);
        if (tc == null) {
            throw new BusinessException("教学班不存在");
        }
        if (!tc.getSemesterId().equals(current.getId())) {
            throw new BusinessException("只能选择当前学期开放的教学班");
        }
        if (tc.getStatus() == null || tc.getStatus() != 1) {
            throw new BusinessException("该教学班当前不在选课阶段");
        }
        Course course = courseMapper.findById(tc.getCourseId());
        if (course == null || course.getStatus() == null || course.getStatus() != 1) {
            throw new BusinessException("该课程已停用");
        }

        Enrollment existing = enrollmentMapper.findByStudentAndTc(studentId, teachingClassId);
        if (existing != null && existing.getStatus() != null && existing.getStatus() == 1) {
            throw new BusinessException("您已选过该教学班，请勿重复选课");
        }
        if (enrollmentMapper.countSameCourse(studentId, tc.getCourseId(), current.getId()) > 0) {
            throw new BusinessException("本学期已选过《" + course.getName() + "》的其他教学班，不能重复选课");
        }
        if (enrollmentMapper.countPassedCourse(studentId, tc.getCourseId()) > 0) {
            throw new BusinessException("该课程您已修读并通过，不能重复选课");
        }
        int enrolled = enrollmentMapper.countActiveByTc(teachingClassId);
        if (enrolled >= tc.getCapacity()) {
            throw new BusinessException("该教学班名额已满（容量 " + tc.getCapacity() + " 人）");
        }
        int cStartWeek = tc.getStartWeek() == null ? 1 : tc.getStartWeek();
        int cEndWeek = tc.getEndWeek() == null ? 16 : tc.getEndWeek();
        for (EnrollmentVO m : enrollmentMapper.listByStudent(studentId, current.getId())) {
            int mStartWeek = m.getStartWeek() == null ? 1 : m.getStartWeek();
            int mEndWeek = m.getEndWeek() == null ? 16 : m.getEndWeek();
            if (ScoreUtil.isConflict(tc.getScheduleDay(), tc.getStartSection(), tc.getEndSection(), cStartWeek, cEndWeek,
                    m.getScheduleDay(), m.getStartSection(), m.getEndSection(), mStartWeek, mEndWeek)) {
                throw new BusinessException("上课时间冲突：与《" + m.getCourseName() + "》（" + m.getScheduleText() + "）冲突");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        if (existing != null) {
            // 曾退课，重新选课
            enrollmentMapper.updateStatus(existing.getId(), 1, null);
            if (scoreMapper.findByEnrollmentId(existing.getId()) == null) {
                Score score = new Score();
                score.setEnrollmentId(existing.getId());
                score.setStatus(0);
                scoreMapper.insert(score);
            }
        } else {
            Enrollment e = new Enrollment();
            e.setTeachingClassId(teachingClassId);
            e.setStudentId(studentId);
            e.setStatus(1);
            e.setEnrollTime(now);
            enrollmentMapper.insert(e);

            Score score = new Score();
            score.setEnrollmentId(e.getId());
            score.setStatus(0);
            scoreMapper.insert(score);
        }
    }

    @Transactional
    public void drop(Long studentId, Long enrollmentId) {
        Enrollment e = enrollmentMapper.findById(enrollmentId);
        if (e == null || !e.getStudentId().equals(studentId)) {
            throw new BusinessException("选课记录不存在");
        }
        if (e.getStatus() == null || e.getStatus() != 1) {
            throw new BusinessException("该选课记录已退课");
        }
        TeachingClass tc = teachingClassMapper.findById(e.getTeachingClassId());
        if (tc == null || tc.getStatus() == null || tc.getStatus() != 1) {
            throw new BusinessException("该教学班已结束选课阶段，无法退课");
        }
        Score score = scoreMapper.findByEnrollmentId(enrollmentId);
        if (score != null && (score.getStatus() != null && score.getStatus() != 0
                || score.getUsualScore() != null || score.getExamScore() != null)) {
            throw new BusinessException("该课程成绩已录入或已进入审核流程，无法退课");
        }
        enrollmentMapper.updateStatus(enrollmentId, 0, LocalDateTime.now());
    }

    /**
     * 我的课程（未发布的成绩隐藏）
     */
    public List<EnrollmentVO> myCourses(Long studentId, Long semesterId) {
        List<EnrollmentVO> list = enrollmentMapper.listByStudent(studentId, semesterId);
        for (EnrollmentVO vo : list) {
            if (vo.getPublished() == null || vo.getPublished() != 1) {
                vo.setUsualScore(null);
                vo.setExamScore(null);
                vo.setTotalScore(null);
                vo.setGradePoint(null);
            }
        }
        return list;
    }

    /**
     * 已发布成绩查询
     */
    public List<EnrollmentVO> scores(Long studentId, Long semesterId) {
        List<EnrollmentVO> list = myCourses(studentId, semesterId);
        list.removeIf(vo -> vo.getScoreStatus() == null || vo.getScoreStatus() != 2);
        return list;
    }

    /**
     * 成绩单（按学期汇总 + 已发布成绩明细）
     */
    public Map<String, Object> transcript(Long studentId) {
        StudentVO student = studentMapper.findVOById(studentId);
        if (student == null) {
            throw new BusinessException("学生信息不存在");
        }
        Map<String, Object> overall = statMapper.studentOverall(studentId);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("student", student);
        res.put("overall", overall);
        res.put("rank", overall != null && overall.get("gpa") != null
                ? statMapper.studentRankInClass(studentId, student.getClassId()) : null);
        res.put("classSize", statMapper.classStudentCount(student.getClassId()));
        res.put("semesters", statMapper.studentSemesterStats(studentId));
        res.put("items", scores(studentId, null));
        return res;
    }

    public List<EnrollmentVO> currentSemesterCourses(Long studentId) {
        Semester current = semesterMapper.findCurrent();
        if (current == null) {
            return new ArrayList<>();
        }
        return myCourses(studentId, current.getId());
    }
}