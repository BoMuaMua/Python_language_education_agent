package com.python_language_education_agent.course.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.course.entity.vo.CourseAssignVo;
import com.python_language_education_agent.course.service.CourseAssignService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 课程分配控制器（超管控制台，仅角色3可访问）
 */
@RestController
@RequestMapping("/api/course-assign")
@RequireRole({3})
@Slf4j
public class CourseAssignController {

    private final CourseAssignService service;

    public CourseAssignController(CourseAssignService service) {
        this.service = service;
    }

    /**
     * 分配课程给教师
     */
    @PostMapping
    public Result<Map<String, Object>> assignCourse(@RequestBody CourseAssignVo vo) {
        log.info("CourseAssignController.assignCourse 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Map<String, Object> data = service.assignCourse(vo.getTeacherId(), vo.getSectionId());
        result = Result.success("课程分配成功", data);
        log.info("CourseAssignController.assignCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 分配记录列表
     */
    @GetMapping
    public Result<List<Map<String, Object>>> listAssigns() {
        log.info("CourseAssignController.listAssigns 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        List<Map<String, Object>> data = service.listAssigns();
        result = Result.success(data);
        log.info("CourseAssignController.listAssigns 事件流: 返回, 结果: " + data.size() + "条");
        return result;
    }

    /**
     * 更新分配记录（更换教师或课程章节）
     */
    @PutMapping("/{assignId}")
    public Result<Map<String, Object>> updateAssign(@PathVariable Integer assignId, @RequestBody CourseAssignVo vo) {
        log.info("CourseAssignController.updateAssign 事件流: 进入, assignId=" + assignId + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Map<String, Object> data = service.updateAssign(assignId, vo.getTeacherId(), vo.getSectionId());
        result = Result.success("分配更新成功", data);
        log.info("CourseAssignController.updateAssign 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 撤销分配
     */
    @DeleteMapping("/{assignId}")
    public Result<Void> unassignCourse(@PathVariable Integer assignId) {
        log.info("CourseAssignController.unassignCourse 事件流: 进入, assignId=" + assignId);
        Result<Void> result; // 事件流日志临时变量
        service.unassignCourse(assignId);
        result = Result.success("分配已撤销", null);
        log.info("CourseAssignController.unassignCourse 事件流: 返回, 结果: " + result);
        return result;
    }
}
