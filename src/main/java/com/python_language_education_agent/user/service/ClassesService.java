package com.python_language_education_agent.user.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.user.entity.Classes;
import com.python_language_education_agent.user.mapper.ClassesMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 班级管理服务（超管控制台）
 */
@Service
@Slf4j
public class ClassesService {

    private final ClassesMapper classesMapper;

    public ClassesService(ClassesMapper classesMapper) {
        this.classesMapper = classesMapper;
    }

    /**
     * 班级列表
     */
    public List<Classes> listClasses() {
        log.info("ClassesService.listClasses 事件流: 进入");
        List<Classes> result; // 事件流日志临时变量
        result = classesMapper.findAll();
        log.info("ClassesService.listClasses 事件流: 返回, 结果: " + result.size() + "条");
        return result;
    }

    /**
     * 班级详情
     */
    public Classes getClass(Integer classId) {
        log.info("ClassesService.getClass 事件流: 进入, classId=" + classId);
        Classes result; // 事件流日志临时变量
        if (classId == null) {
            throw new BusinessException("班级 ID 不能为空");
        }
        result = classesMapper.findByClassId(classId);
        if (result == null) {
            throw new BusinessException(404, "班级不存在");
        }
        log.info("ClassesService.getClass 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 创建班级
     */
    public Classes createClass(String className, String grade, String headTeacher, String description) {
        log.info("ClassesService.createClass 事件流: 进入, className=" + className);
        Classes result; // 事件流日志临时变量
        if (className == null || className.isBlank()) {
            throw new BusinessException("班级名称不能为空");
        }
        if (classesMapper.existsByClassName(className)) {
            throw new BusinessException("班级名称已存在");
        }
        Classes clazz = new Classes();
        clazz.setClassName(className);
        clazz.setGrade(grade);
        clazz.setHeadTeacher(headTeacher);
        clazz.setDescription(description);
        classesMapper.insert(clazz);
        result = classesMapper.findByClassId(clazz.getClassId());
        log.info("ClassesService.createClass 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新班级
     */
    public Classes updateClass(Integer classId, String className, String grade, String headTeacher, String description) {
        log.info("ClassesService.updateClass 事件流: 进入, classId=" + classId);
        Classes result; // 事件流日志临时变量
        if (classId == null) {
            throw new BusinessException("班级 ID 不能为空");
        }
        Classes existing = classesMapper.findByClassId(classId);
        if (existing == null) {
            throw new BusinessException(404, "班级不存在");
        }
        if (className != null && !className.isBlank() && !className.equals(existing.getClassName())) {
            if (classesMapper.existsByClassName(className)) {
                throw new BusinessException("班级名称已存在");
            }
        }
        Classes clazz = new Classes();
        clazz.setClassId(classId);
        if (className != null && !className.isBlank()) {
            clazz.setClassName(className);
        }
        clazz.setGrade(grade);
        clazz.setHeadTeacher(headTeacher);
        clazz.setDescription(description);
        classesMapper.update(clazz);
        result = classesMapper.findByClassId(classId);
        log.info("ClassesService.updateClass 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除班级
     */
    public void deleteClass(Integer classId) {
        log.info("ClassesService.deleteClass 事件流: 进入, classId=" + classId);
        if (classId == null) {
            throw new BusinessException("班级 ID 不能为空");
        }
        Classes existing = classesMapper.findByClassId(classId);
        if (existing == null) {
            throw new BusinessException(404, "班级不存在");
        }
        classesMapper.delete(classId);
        log.info("ClassesService.deleteClass 事件流: 返回, 结果: 已删除");
    }
}
