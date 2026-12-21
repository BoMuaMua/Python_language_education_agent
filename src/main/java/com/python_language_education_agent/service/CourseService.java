package com.python_language_education_agent.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.Course;
import com.python_language_education_agent.entity.CourseSection;
import com.python_language_education_agent.entity.PythonChap;
import com.python_language_education_agent.mapper.CourseMapper;
import com.python_language_education_agent.mapper.CourseSectionMapper;
import com.python_language_education_agent.mapper.PythonChapMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程服务：课程 CRUD + 章节管理 + 语法单元挂接 + 目录树
 */
@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final CourseSectionMapper sectionMapper;
    private final PythonChapMapper chapMapper;

    public CourseService(CourseMapper courseMapper, CourseSectionMapper sectionMapper, PythonChapMapper chapMapper) {
        this.courseMapper = courseMapper;
        this.sectionMapper = sectionMapper;
        this.chapMapper = chapMapper;
    }

    // ==================== 课程 ====================

    public Integer createCourse(Course course) {
        if (course.getCourseName() == null || course.getCourseName().isBlank()) {
            throw new BusinessException("课程名称不能为空");
        }
        return courseMapper.insert(course);
    }

    public Course getCourse(Integer courseId) {
        Course course = courseMapper.findByCourseId(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        return course;
    }

    public void updateCourse(Course course) {
        if (course.getCourseId() == null) {
            throw new BusinessException("课程 ID 无效");
        }
        if (courseMapper.findByCourseId(course.getCourseId()) == null) {
            throw new BusinessException("课程不存在");
        }
        courseMapper.update(course);
    }

    public void deleteCourse(Integer courseId) {
        if (courseMapper.findByCourseId(courseId) == null) {
            throw new BusinessException("课程不存在");
        }
        courseMapper.delete(courseId);
    }

    public List<Course> listCourses() {
        return courseMapper.findAll();
    }

    // ==================== 课程章节 ====================

    public Integer createSection(CourseSection section) {
        if (section.getCourseId() == null) {
            throw new BusinessException("课程 ID 无效");
        }
        if (courseMapper.findByCourseId(section.getCourseId()) == null) {
            throw new BusinessException("课程不存在");
        }
        if (section.getSectionName() == null || section.getSectionName().isBlank()) {
            throw new BusinessException("章节名称不能为空");
        }
        return sectionMapper.insert(section);
    }

    public CourseSection getSection(Integer sectionId) {
        CourseSection section = sectionMapper.findBySectionId(sectionId);
        if (section == null) {
            throw new BusinessException("章节不存在");
        }
        return section;
    }

    public void updateSection(CourseSection section) {
        if (section.getSectionId() == null) {
            throw new BusinessException("章节 ID 无效");
        }
        if (sectionMapper.findBySectionId(section.getSectionId()) == null) {
            throw new BusinessException("章节不存在");
        }
        sectionMapper.update(section);
    }

    public void deleteSection(Integer sectionId) {
        if (sectionMapper.findBySectionId(sectionId) == null) {
            throw new BusinessException("章节不存在");
        }
        sectionMapper.delete(sectionId);
    }

    public List<CourseSection> listSections(Integer courseId) {
        if (courseId != null) {
            return sectionMapper.findByCourseId(courseId);
        }
        throw new BusinessException("课程 ID 不能为空");
    }

    // ==================== 语法章节 ====================

    public Integer createChap(PythonChap chap) {
        if (chap.getChapName() == null || chap.getChapName().isBlank()) {
            throw new BusinessException("章节名称不能为空");
        }
        return chapMapper.insert(chap);
    }

    public PythonChap getChap(Integer chapId) {
        PythonChap chap = chapMapper.findByChapId(chapId);
        if (chap == null) {
            throw new BusinessException("语法章节不存在");
        }
        return chap;
    }

    public void updateChap(PythonChap chap) {
        if (chap.getChapId() == null) {
            throw new BusinessException("章节 ID 无效");
        }
        if (chapMapper.findByChapId(chap.getChapId()) == null) {
            throw new BusinessException("语法章节不存在");
        }
        chapMapper.update(chap);
    }

    public void deleteChap(Integer chapId) {
        if (chapMapper.findByChapId(chapId) == null) {
            throw new BusinessException("语法章节不存在");
        }
        chapMapper.delete(chapId);
    }

    public List<PythonChap> listChaps() {
        return chapMapper.findAll();
    }

    // ==================== 目录树 ====================

    /**
     * 课程目录树：课程 → 章节 → 语法单元
     */
    public List<Map<String, Object>> getCourseTree() {
        List<Course> courses = courseMapper.findAll();
        List<Map<String, Object>> tree = new ArrayList<>();

        for (Course course : courses) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("courseId", course.getCourseId());
            node.put("courseName", course.getCourseName());
            node.put("courseOrder", course.getCourseOrder());

            List<CourseSection> sections = sectionMapper.findByCourseId(course.getCourseId());
            List<Map<String, Object>> sectionNodes = new ArrayList<>();
            for (CourseSection section : sections) {
                Map<String, Object> sNode = new LinkedHashMap<>();
                sNode.put("sectionId", section.getSectionId());
                sNode.put("sectionName", section.getSectionName());
                sNode.put("order", section.getOrder());
                sectionNodes.add(sNode);
            }
            node.put("sections", sectionNodes);
            tree.add(node);
        }
        return tree;
    }
}
