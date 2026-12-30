package com.python_language_education_agent.user.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.user.entity.Classes;
import com.python_language_education_agent.user.entity.vo.ClassCreateVo;
import com.python_language_education_agent.user.entity.vo.ClassUpdateVo;
import com.python_language_education_agent.user.service.ClassesService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级管理控制器（超管控制台，仅角色3可访问）
 */
@RestController
@RequestMapping("/api/classes")
@RequireRole({3})
@Slf4j
public class ClassesController {

    private final ClassesService service;

    public ClassesController(ClassesService service) {
        this.service = service;
    }

    /**
     * 班级列表
     */
    @GetMapping
    public Result<List<Classes>> listClasses() {
        log.info("ClassesController.listClasses 事件流: 进入");
        Result<List<Classes>> result; // 事件流日志临时变量
        result = Result.success(service.listClasses());
        log.info("ClassesController.listClasses 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 班级详情
     */
    @GetMapping("/{classId}")
    public Result<Classes> getClass(@PathVariable Integer classId) {
        log.info("ClassesController.getClass 事件流: 进入, classId=" + classId);
        Result<Classes> result; // 事件流日志临时变量
        result = Result.success(service.getClass(classId));
        log.info("ClassesController.getClass 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 创建班级
     */
    @PostMapping
    public Result<Classes> createClass(@RequestBody ClassCreateVo vo) {
        log.info("ClassesController.createClass 事件流: 进入, vo=" + vo);
        Result<Classes> result; // 事件流日志临时变量
        result = Result.success("班级创建成功", service.createClass(vo.getClassName(), vo.getGrade(), vo.getHeadTeacher(), vo.getDescription()));
        log.info("ClassesController.createClass 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新班级
     */
    @PutMapping("/{classId}")
    public Result<Classes> updateClass(@PathVariable Integer classId, @RequestBody ClassUpdateVo vo) {
        log.info("ClassesController.updateClass 事件流: 进入, classId=" + classId + ", vo=" + vo);
        Result<Classes> result; // 事件流日志临时变量
        result = Result.success("班级更新成功", service.updateClass(classId, vo.getClassName(), vo.getGrade(), vo.getHeadTeacher(), vo.getDescription()));
        log.info("ClassesController.updateClass 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/{classId}")
    public Result<Void> deleteClass(@PathVariable Integer classId) {
        log.info("ClassesController.deleteClass 事件流: 进入, classId=" + classId);
        Result<Void> result; // 事件流日志临时变量
        service.deleteClass(classId);
        result = Result.success("班级已删除", null);
        log.info("ClassesController.deleteClass 事件流: 返回, 结果: " + result);
        return result;
    }
}
