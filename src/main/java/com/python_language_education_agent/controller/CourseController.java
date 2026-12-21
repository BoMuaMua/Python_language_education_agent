package com.python_language_education_agent.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.Course;
import com.python_language_education_agent.entity.CourseSection;
import com.python_language_education_agent.entity.PythonChap;
import com.python_language_education_agent.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程与章节接口（管理需教师/超管，读取全员）
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // ==================== 课程 ====================

    /**
     * POST /api/courses — 创建课程（教师/超管）
     */
    @PostMapping
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createCourse(@RequestBody Course course) {
        Integer courseId = courseService.createCourse(course);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("courseId", courseId);
        return Result.success(data);
    }

    /**
     * GET /api/courses — 课程列表
     */
    @GetMapping
    public Result<List<Course>> listCourses() {
        return Result.success(courseService.listCourses());
    }

    /**
     * GET /api/courses/{courseId} — 课程详情
     */
    @GetMapping("/{courseId}")
    public Result<Course> getCourse(@PathVariable Integer courseId) {
        return Result.success(courseService.getCourse(courseId));
    }

    /**
     * PUT /api/courses/{courseId} — 更新课程（教师/超管）
     */
    @PutMapping("/{courseId}")
    @RequireRole({2, 3})
    public Result<Void> updateCourse(@PathVariable Integer courseId, @RequestBody Course course) {
        course.setCourseId(courseId);
        courseService.updateCourse(course);
        return Result.success(null);
    }

    /**
     * DELETE /api/courses/{courseId} — 删除课程（教师/超管）
     */
    @DeleteMapping("/{courseId}")
    @RequireRole({2, 3})
    public Result<Void> deleteCourse(@PathVariable Integer courseId) {
        courseService.deleteCourse(courseId);
        return Result.success(null);
    }

    // ==================== 课程章节 ====================

    /**
     * POST /api/courses/sections — 创建章节（教师/超管）
     */
    @PostMapping("/sections")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createSection(@RequestBody CourseSection section) {
        Integer sectionId = courseService.createSection(section);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sectionId", sectionId);
        return Result.success(data);
    }

    /**
     * GET /api/courses/sections — 章节列表（按课程筛选）
     */
    @GetMapping("/sections")
    public Result<List<CourseSection>> listSections(@RequestParam Integer courseId) {
        return Result.success(courseService.listSections(courseId));
    }

    /**
     * GET /api/courses/sections/{sectionId} — 章节详情
     */
    @GetMapping("/sections/{sectionId}")
    public Result<CourseSection> getSection(@PathVariable Integer sectionId) {
        return Result.success(courseService.getSection(sectionId));
    }

    /**
     * PUT /api/courses/sections/{sectionId} — 更新章节（教师/超管）
     */
    @PutMapping("/sections/{sectionId}")
    @RequireRole({2, 3})
    public Result<Void> updateSection(@PathVariable Integer sectionId, @RequestBody CourseSection section) {
        section.setSectionId(sectionId);
        courseService.updateSection(section);
        return Result.success(null);
    }

    /**
     * DELETE /api/courses/sections/{sectionId} — 删除章节（教师/超管）
     */
    @DeleteMapping("/sections/{sectionId}")
    @RequireRole({2, 3})
    public Result<Void> deleteSection(@PathVariable Integer sectionId) {
        courseService.deleteSection(sectionId);
        return Result.success(null);
    }

    // ==================== 语法章节 ====================

    /**
     * POST /api/courses/chaps — 创建语法章节（教师/超管）
     */
    @PostMapping("/chaps")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createChap(@RequestBody PythonChap chap) {
        Integer chapId = courseService.createChap(chap);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("chapId", chapId);
        return Result.success(data);
    }

    /**
     * GET /api/courses/chaps — 语法章节列表
     */
    @GetMapping("/chaps")
    public Result<List<PythonChap>> listChaps() {
        return Result.success(courseService.listChaps());
    }

    /**
     * GET /api/courses/chaps/{chapId} — 语法章节详情
     */
    @GetMapping("/chaps/{chapId}")
    public Result<PythonChap> getChap(@PathVariable Integer chapId) {
        return Result.success(courseService.getChap(chapId));
    }

    /**
     * PUT /api/courses/chaps/{chapId} — 更新语法章节（教师/超管）
     */
    @PutMapping("/chaps/{chapId}")
    @RequireRole({2, 3})
    public Result<Void> updateChap(@PathVariable Integer chapId, @RequestBody PythonChap chap) {
        chap.setChapId(chapId);
        courseService.updateChap(chap);
        return Result.success(null);
    }

    /**
     * DELETE /api/courses/chaps/{chapId} — 删除语法章节（教师/超管）
     */
    @DeleteMapping("/chaps/{chapId}")
    @RequireRole({2, 3})
    public Result<Void> deleteChap(@PathVariable Integer chapId) {
        courseService.deleteChap(chapId);
        return Result.success(null);
    }

    // ==================== 目录树 ====================

    /**
     * GET /api/courses/tree — 课程目录树（课程 → 章节）
     */
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getCourseTree() {
        return Result.success(courseService.getCourseTree());
    }
}
