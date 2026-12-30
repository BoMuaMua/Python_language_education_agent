package com.python_language_education_agent.course.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.course.entity.CourseAssign;
import com.python_language_education_agent.course.entity.CourseSection;
import com.python_language_education_agent.course.mapper.CourseAssignMapper;
import com.python_language_education_agent.course.mapper.CourseSectionMapper;
import com.python_language_education_agent.user.entity.User;
import com.python_language_education_agent.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程分配服务（超管控制台）
 */
@Service
@Slf4j
public class CourseAssignService {

    private final CourseAssignMapper assignMapper;
    private final CourseSectionMapper sectionMapper;
    private final UserMapper userMapper;

    public CourseAssignService(CourseAssignMapper assignMapper, CourseSectionMapper sectionMapper, UserMapper userMapper) {
        this.assignMapper = assignMapper;
        this.sectionMapper = sectionMapper;
        this.userMapper = userMapper;
    }

    /**
     * 分配课程给教师
     */
    public Map<String, Object> assignCourse(Integer teacherId, Integer sectionId) {
        log.info("CourseAssignService.assignCourse 事件流: 进入, teacherId=" + teacherId + ", sectionId=" + sectionId);
        Map<String, Object> result; // 事件流日志临时变量
        if (teacherId == null || sectionId == null) {
            throw new BusinessException("教师 ID 和课程章节 ID 不能为空");
        }
        User teacher = userMapper.findById(teacherId);
        if (teacher == null) {
            throw new BusinessException(404, "教师不存在");
        }
        if (teacher.getRole() != 2) {
            throw new BusinessException("该用户不是教师角色");
        }
        CourseSection section = sectionMapper.findBySectionId(sectionId);
        if (section == null) {
            throw new BusinessException(404, "课程章节不存在");
        }
        CourseAssign existing = assignMapper.findByTeacherAndSection(teacherId, sectionId);
        if (existing != null) {
            throw new BusinessException("该教师已分配此课程章节");
        }

        CourseAssign assign = new CourseAssign();
        assign.setTeacherId(teacherId);
        assign.setSectionId(sectionId);
        assign.setCreateTime(LocalDateTime.now());
        assignMapper.insert(assign);

        result = toMap(assignMapper.findByAssignId(assign.getAssignId()), teacher.getName(), section.getSectionName());
        log.info("CourseAssignService.assignCourse 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 分配记录列表
     */
    public List<Map<String, Object>> listAssigns() {
        log.info("CourseAssignService.listAssigns 事件流: 进入");
        List<Map<String, Object>> result; // 事件流日志临时变量
        List<CourseAssign> assigns = assignMapper.findAll();
        List<Map<String, Object>> list = new ArrayList<>();
        for (CourseAssign assign : assigns) {
            User teacher = userMapper.findById(assign.getTeacherId());
            CourseSection section = sectionMapper.findBySectionId(assign.getSectionId());
            String teacherName = teacher != null ? teacher.getName() : "未知";
            String sectionName = section != null ? section.getSectionName() : "未知";
            list.add(toMap(assign, teacherName, sectionName));
        }
        result = list;
        log.info("CourseAssignService.listAssigns 事件流: 返回, 结果: " + result.size() + "条");
        return result;
    }

    /**
     * 更新分配记录（更换教师或课程章节）
     */
    public Map<String, Object> updateAssign(Integer assignId, Integer teacherId, Integer sectionId) {
        log.info("CourseAssignService.updateAssign 事件流: 进入, assignId=" + assignId + ", teacherId=" + teacherId + ", sectionId=" + sectionId);
        Map<String, Object> result; // 事件流日志临时变量
        if (assignId == null) {
            throw new BusinessException("分配 ID 不能为空");
        }
        if (teacherId == null || sectionId == null) {
            throw new BusinessException("教师 ID 和课程章节 ID 不能为空");
        }
        CourseAssign assign = assignMapper.findByAssignId(assignId);
        if (assign == null) {
            throw new BusinessException(404, "分配记录不存在");
        }
        User teacher = userMapper.findById(teacherId);
        if (teacher == null) {
            throw new BusinessException(404, "教师不存在");
        }
        if (teacher.getRole() != 2) {
            throw new BusinessException("该用户不是教师角色");
        }
        CourseSection section = sectionMapper.findBySectionId(sectionId);
        if (section == null) {
            throw new BusinessException(404, "课程章节不存在");
        }
        CourseAssign existing = assignMapper.findByTeacherAndSection(teacherId, sectionId);
        if (existing != null && !existing.getAssignId().equals(assignId)) {
            throw new BusinessException("该教师已分配此课程章节");
        }
        assign.setTeacherId(teacherId);
        assign.setSectionId(sectionId);
        assignMapper.update(assign);
        result = toMap(assignMapper.findByAssignId(assignId), teacher.getName(), section.getSectionName());
        log.info("CourseAssignService.updateAssign 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 撤销分配
     */
    public void unassignCourse(Integer assignId) {
        log.info("CourseAssignService.unassignCourse 事件流: 进入, assignId=" + assignId);
        if (assignId == null) {
            throw new BusinessException("分配 ID 不能为空");
        }
        CourseAssign assign = assignMapper.findByAssignId(assignId);
        if (assign == null) {
            throw new BusinessException(404, "分配记录不存在");
        }
        assignMapper.delete(assignId);
        log.info("CourseAssignService.unassignCourse 事件流: 返回, 结果: 已撤销");
    }

    /**
     * 转换为 Map（带教师名和章节名）
     */
    private Map<String, Object> toMap(CourseAssign assign, String teacherName, String sectionName) {
        log.info("CourseAssignService.toMap 事件流: 进入");
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new HashMap<>();
        map.put("assignId", assign.getAssignId());
        map.put("teacherId", assign.getTeacherId());
        map.put("teacherName", teacherName);
        map.put("sectionId", assign.getSectionId());
        map.put("sectionName", sectionName);
        map.put("createTime", assign.getCreateTime());
        result = map;
        log.info("CourseAssignService.toMap 事件流: 返回, 结果: " + result);
        return result;
    }
}
