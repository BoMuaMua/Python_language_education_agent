package com.python_language_education_agent.course.controller;

import com.python_language_education_agent.course.entity.vo.CourseList;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.course.entity.CourseSection;
import com.python_language_education_agent.course.entity.PythonChap;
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
    public Result<Map<String, Object>> createCourse(@RequestBody CourseSection section) {
        log.info("CourseController.createCourse 事件流: 进入, section=" + section);
        Result<Map<String, Object>> result; // 事件流日志临时变量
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
    public Result<Void> updateCourse(@PathVariable Integer sectionId, @RequestBody CourseSection section) {
        log.info("CourseController.updateCourse 事件流: 进入, sectionId=" + sectionId + ", section=" + section);
        Result<Void> result; // 事件流日志临时变量
        section.setSectionId(sectionId);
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

    // ==================== 课程章节 ====================

    /**
     * POST /api/courses/sections — 创建章节（教师/超管）
     */
    @PostMapping("/sections")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createSection(@RequestBody CourseSection section) {
        log.info("CourseController.createSection 事件流: 进入, section=" + section);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer sectionId = courseService.createSection(section);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sectionId", sectionId);
        result = Result.success(data);
        log.info("CourseController.createSection 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/courses/sections — 章节列表（按课程筛选）
     */
    @GetMapping("/sections")
    public Result<List<CourseSection>> listSections(@RequestParam Integer courseId) {
        log.info("CourseController.listSections 事件流: 进入, courseId=" + courseId);
        Result<List<CourseSection>> result; // 事件流日志临时变量
        result = Result.success(courseService.listSections(courseId));
        log.info("CourseController.listSections 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/courses/sections/{sectionId} — 章节详情
     */
    @GetMapping("/sections/{sectionId}")
    public Result<CourseSection> getSection(@PathVariable Integer sectionId) {
        log.info("CourseController.getSection 事件流: 进入, sectionId=" + sectionId);
        Result<CourseSection> result; // 事件流日志临时变量
        result = Result.success(courseService.getSection(sectionId));
        log.info("CourseController.getSection 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/courses/sections/{sectionId} — 更新章节（教师/超管）
     */
    @PutMapping("/sections/{sectionId}")
    @RequireRole({2, 3})
    public Result<Void> updateSection(@PathVariable Integer sectionId, @RequestBody CourseSection section) {
        log.info("CourseController.updateSection 事件流: 进入, sectionId=" + sectionId + ", section=" + section);
        Result<Void> result; // 事件流日志临时变量
        section.setSectionId(sectionId);
        courseService.updateSection(section);
        result = Result.success(null);
        log.info("CourseController.updateSection 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/courses/sections/{sectionId} — 删除章节（教师/超管）
     */
    @DeleteMapping("/sections/{sectionId}")
    @RequireRole({2, 3})
    public Result<Void> deleteSection(@PathVariable Integer sectionId) {
        log.info("CourseController.deleteSection 事件流: 进入, sectionId=" + sectionId);
        Result<Void> result; // 事件流日志临时变量
        courseService.deleteSection(sectionId);
        result = Result.success(null);
        log.info("CourseController.deleteSection 事件流: 返回, 结果: " + result);
        return result;
    }

    // ==================== 语法章节 ====================

    /**
     * POST /api/courses/chaps — 创建语法章节（教师/超管）
     */
    @PostMapping("/chaps")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createChap(@RequestBody PythonChap chap) {
        log.info("CourseController.createChap 事件流: 进入, chap=" + chap);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer chapId = courseService.createChap(chap);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("chapId", chapId);
        result = Result.success(data);
        log.info("CourseController.createChap 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/courses/chaps — 语法章节列表
     */
    @GetMapping("/chaps")
    public Result<List<PythonChap>> listChaps() {
        log.info("CourseController.listChaps 事件流: 进入");
        Result<List<PythonChap>> result; // 事件流日志临时变量
        result = Result.success(courseService.listChaps());
        log.info("CourseController.listChaps 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/courses/chaps/{chapId} — 语法章节详情
     */
    @GetMapping("/chaps/{chapId}")
    public Result<PythonChap> getChap(@PathVariable Integer chapId) {
        log.info("CourseController.getChap 事件流: 进入, chapId=" + chapId);
        Result<PythonChap> result; // 事件流日志临时变量
        result = Result.success(courseService.getChap(chapId));
        log.info("CourseController.getChap 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/courses/chaps/{chapId} — 更新语法章节（教师/超管）
     */
    @PutMapping("/chaps/{chapId}")
    @RequireRole({2, 3})
    public Result<Void> updateChap(@PathVariable Integer chapId, @RequestBody PythonChap chap) {
        log.info("CourseController.updateChap 事件流: 进入, chapId=" + chapId + ", chap=" + chap);
        Result<Void> result; // 事件流日志临时变量
        chap.setChapId(chapId);
        courseService.updateChap(chap);
        result = Result.success(null);
        log.info("CourseController.updateChap 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/courses/chaps/{chapId} — 删除语法章节（教师/超管）
     */
    @DeleteMapping("/chaps/{chapId}")
    @RequireRole({2, 3})
    public Result<Void> deleteChap(@PathVariable Integer chapId) {
        log.info("CourseController.deleteChap 事件流: 进入, chapId=" + chapId);
        Result<Void> result; // 事件流日志临时变量
        courseService.deleteChap(chapId);
        result = Result.success(null);
        log.info("CourseController.deleteChap 事件流: 返回, 结果: " + result);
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
