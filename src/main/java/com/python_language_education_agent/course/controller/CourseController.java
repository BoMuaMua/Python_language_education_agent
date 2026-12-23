package com.python_language_education_agent.course.controller;

import com.python_language_education_agent.course.entity.vo.CourseList;
import com.python_language_education_agent.course.entity.vo.CourseCreateVo;
import com.python_language_education_agent.course.entity.vo.CourseUpdateVo;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.course.entity.CourseSection;
import com.python_language_education_agent.course.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程与章节接口（管理需教师/超管，读取全员）
 * courses 表已废弃：课程操作统一作用于 course_sections 表
 */
@RestController
@RequestMapping("/api/courses")
@Slf4j
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // ==================== 课程（course_sections 表） ====================

    /**
     * POST /api/courses — 创建课程（教师/超管）
     */
    @PostMapping
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createCourse(@RequestBody CourseCreateVo vo) {
        log.info("CourseController.createCourse 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        // VO 转实体，避免实体直收
        CourseSection section = new CourseSection();
        section.setCourseId(vo.getCourseId());
        section.setSectionName(vo.getSectionName());
        section.setOrder(vo.getOrder());
        section.setDescription(vo.getDescription());
        section.setContent(vo.getContent());
        Integer sectionId = courseService.createCourse(section);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sectionId", sectionId);
        result = Result.success(data);
        log.info("CourseController.createCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/courses — 课程列表
     */
    @GetMapping
    public Result<List<CourseList>> listCourses() {
        log.info("CourseController.listCourses 事件流: 进入");
        Result<List<CourseList>> result; // 事件流日志临时变量
        result = Result.success(courseService.listCourses());
        log.info("CourseController.listCourses 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/courses/{sectionId} — 课程详情
     */
    @GetMapping("/{sectionId}")
    public Result<CourseSection> getCourse(@PathVariable Integer sectionId) {
        log.info("CourseController.getCourse 事件流: 进入, sectionId=" + sectionId);
        Result<CourseSection> result; // 事件流日志临时变量
        result = Result.success(courseService.getCourse(sectionId));
        log.info("CourseController.getCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/courses/{sectionId} — 更新课程（教师/超管）
     */
    @PutMapping("/{sectionId}")
    @RequireRole({2, 3})
    public Result<Void> updateCourse(@PathVariable Integer sectionId, @RequestBody CourseUpdateVo vo) {
        log.info("CourseController.updateCourse 事件流: 进入, sectionId=" + sectionId + ", vo=" + vo);
        Result<Void> result; // 事件流日志临时变量
        // VO 转实体，避免实体直收
        CourseSection section = new CourseSection();
        section.setSectionId(sectionId);
        section.setCourseId(vo.getCourseId());
        section.setSectionName(vo.getSectionName());
        section.setOrder(vo.getOrder());
        section.setDescription(vo.getDescription());
        section.setContent(vo.getContent());
        courseService.updateCourse(section);
        result = Result.success(null);
        log.info("CourseController.updateCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/courses/{sectionId} — 删除课程（教师/超管）
     */
    @DeleteMapping("/{sectionId}")
    @RequireRole({2, 3})
    public Result<Void> deleteCourse(@PathVariable Integer sectionId) {
        log.info("CourseController.deleteCourse 事件流: 进入, sectionId=" + sectionId);
        Result<Void> result; // 事件流日志临时变量
        courseService.deleteCourse(sectionId);
        result = Result.success(null);
        log.info("CourseController.deleteCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    // ==================== 目录树 ====================

    /**
     * GET /api/courses/tree — 课程目录树（按 course_id 分组章节）
     */
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getCourseTree() {
        log.info("CourseController.getCourseTree 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        result = Result.success(courseService.getCourseTree());
        log.info("CourseController.getCourseTree 事件流: 返回, 结果: " + result);
        return result;
    }
}
