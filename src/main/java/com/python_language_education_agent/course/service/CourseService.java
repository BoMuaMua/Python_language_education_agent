package com.python_language_education_agent.course.service;

import com.python_language_education_agent.course.entity.vo.CourseList;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.course.entity.CourseSection;
import com.python_language_education_agent.course.entity.PythonChap;
import com.python_language_education_agent.course.mapper.CourseSectionMapper;
import com.python_language_education_agent.course.mapper.PythonChapMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程服务：课程（course_sections 表）CRUD + 语法章节管理 + 目录树
 * courses 表已废弃，课程信息统一存于 course_sections 表
 */
@Service
@Slf4j
public class CourseService {

    private final CourseSectionMapper sectionMapper;
    private final PythonChapMapper chapMapper;

    public CourseService(CourseSectionMapper sectionMapper, PythonChapMapper chapMapper) {
        this.sectionMapper = sectionMapper;
        this.chapMapper = chapMapper;
    }

    // ==================== 课程（course_sections 表） ====================

    public Integer createCourse(CourseSection section) {
        log.info("CourseService.createCourse 事件流: 进入, section=" + section);
        Integer result; // 事件流日志临时变量
        if (section.getSectionName() == null || section.getSectionName().isBlank()) {
            throw new BusinessException("课程名称不能为空");
        }
        result = sectionMapper.insert(section);
        log.info("CourseService.createCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    public CourseSection getCourse(Integer sectionId) {
        log.info("CourseService.getCourse 事件流: 进入, sectionId=" + sectionId);
        CourseSection result; // 事件流日志临时变量
        CourseSection section = sectionMapper.findBySectionId(sectionId);
        if (section == null) {
            throw new BusinessException("课程不存在");
        }
        result = section;
        log.info("CourseService.getCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    public void updateCourse(CourseSection section) {
        log.info("CourseService.updateCourse 事件流: 进入, section=" + section);
        if (section.getSectionId() == null) {
            throw new BusinessException("课程 ID 无效");
        }
        if (sectionMapper.findBySectionId(section.getSectionId()) == null) {
            throw new BusinessException("课程不存在");
        }
        sectionMapper.update(section);
    }

    public void deleteCourse(Integer sectionId) {
        log.info("CourseService.deleteCourse 事件流: 进入, sectionId=" + sectionId);
        if (sectionMapper.findBySectionId(sectionId) == null) {
            throw new BusinessException("课程不存在");
        }
        sectionMapper.delete(sectionId);
    }

    public List<CourseList> listCourses() {
        log.info("CourseService.listCourses 事件流: 进入");
        List<CourseList> result; // 事件流日志临时变量
        result = sectionMapper.findAll();
        log.info("CourseService.listCourses 事件流: 返回, 结果: " + result);
        return result;
    }

    // ==================== 课程章节（与课程同表 course_sections） ====================

    public Integer createSection(CourseSection section) {
        log.info("CourseService.createSection 事件流: 进入, section=" + section);
        Integer result; // 事件流日志临时变量
        if (section.getSectionName() == null || section.getSectionName().isBlank()) {
            throw new BusinessException("章节名称不能为空");
        }
        result = sectionMapper.insert(section);
        log.info("CourseService.createSection 事件流: 返回, 结果: " + result);
        return result;
    }

    public CourseSection getSection(Integer sectionId) {
        log.info("CourseService.getSection 事件流: 进入, sectionId=" + sectionId);
        CourseSection result; // 事件流日志临时变量
        CourseSection section = sectionMapper.findBySectionId(sectionId);
        if (section == null) {
            throw new BusinessException("章节不存在");
        }
        result = section;
        log.info("CourseService.getSection 事件流: 返回, 结果: " + result);
        return result;
    }

    public void updateSection(CourseSection section) {
        log.info("CourseService.updateSection 事件流: 进入, section=" + section);
        if (section.getSectionId() == null) {
            throw new BusinessException("章节 ID 无效");
        }
        if (sectionMapper.findBySectionId(section.getSectionId()) == null) {
            throw new BusinessException("章节不存在");
        }
        sectionMapper.update(section);
    }

    public void deleteSection(Integer sectionId) {
        log.info("CourseService.deleteSection 事件流: 进入, sectionId=" + sectionId);
        if (sectionMapper.findBySectionId(sectionId) == null) {
            throw new BusinessException("章节不存在");
        }
        sectionMapper.delete(sectionId);
    }

    public List<CourseSection> listSections(Integer courseId) {
        log.info("CourseService.listSections 事件流: 进入, courseId=" + courseId);
        List<CourseSection> result; // 事件流日志临时变量
        if (courseId != null) {
            result = sectionMapper.findByCourseId(courseId);
            log.info("CourseService.listSections 事件流: 返回, 结果: " + result);
            return result;
        }
        throw new BusinessException("课程 ID 不能为空");
    }

    // ==================== 语法章节 ====================

    public Integer createChap(PythonChap chap) {
        log.info("CourseService.createChap 事件流: 进入, chap=" + chap);
        Integer result; // 事件流日志临时变量
        if (chap.getChapName() == null || chap.getChapName().isBlank()) {
            throw new BusinessException("章节名称不能为空");
        }
        result = chapMapper.insert(chap);
        log.info("CourseService.createChap 事件流: 返回, 结果: " + result);
        return result;
    }

    public PythonChap getChap(Integer chapId) {
        log.info("CourseService.getChap 事件流: 进入, chapId=" + chapId);
        PythonChap result; // 事件流日志临时变量
        PythonChap chap = chapMapper.findByChapId(chapId);
        if (chap == null) {
            throw new BusinessException("语法章节不存在");
        }
        result = chap;
        log.info("CourseService.getChap 事件流: 返回, 结果: " + result);
        return result;
    }

    public void updateChap(PythonChap chap) {
        log.info("CourseService.updateChap 事件流: 进入, chap=" + chap);
        if (chap.getChapId() == null) {
            throw new BusinessException("章节 ID 无效");
        }
        if (chapMapper.findByChapId(chap.getChapId()) == null) {
            throw new BusinessException("语法章节不存在");
        }
        chapMapper.update(chap);
    }

    public void deleteChap(Integer chapId) {
        log.info("CourseService.deleteChap 事件流: 进入, chapId=" + chapId);
        if (chapMapper.findByChapId(chapId) == null) {
            throw new BusinessException("语法章节不存在");
        }
        chapMapper.delete(chapId);
    }

    public List<PythonChap> listChaps() {
        log.info("CourseService.listChaps 事件流: 进入");
        List<PythonChap> result; // 事件流日志临时变量
        result = chapMapper.findAll();
        log.info("CourseService.listChaps 事件流: 返回, 结果: " + result);
        return result;
    }

    // ==================== 目录树 ====================

    /**
     * 课程目录树：按 course_id 分组 course_sections 章节（courses 表已废弃）
     */
    public List<Map<String, Object>> getCourseTree() {
        log.info("CourseService.getCourseTree 事件流: 进入");
        List<Map<String, Object>> result; // 事件流日志临时变量
        List<CourseList> allSections = sectionMapper.findAll();
        Map<Integer, List<CourseList>> grouped = new LinkedHashMap<>();
        for (CourseList section : allSections) {
            Integer courseId = section.getCourseId();
            grouped.computeIfAbsent(courseId, k -> new ArrayList<>()).add(section);
        }

        List<Map<String, Object>> tree = new ArrayList<>();
        for (Map.Entry<Integer, List<CourseList>> entry : grouped.entrySet()) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("courseId", entry.getKey());
            List<Map<String, Object>> sectionNodes = new ArrayList<>();
            for (CourseList section : entry.getValue()) {
                Map<String, Object> sNode = new LinkedHashMap<>();
                sNode.put("sectionId", section.getSectionId());
                sNode.put("sectionName", section.getSectionName());
                sNode.put("order", section.getOrder());
                sectionNodes.add(sNode);
            }
            node.put("sections", sectionNodes);
            tree.add(node);
        }
        result = tree;
        log.info("CourseService.getCourseTree 事件流: 返回, 结果: " + result);
        return result;
    }
}