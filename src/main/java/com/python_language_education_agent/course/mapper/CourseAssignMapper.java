package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.CourseAssign;
import lombok.extern.slf4j.Slf4j;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 课程分配数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class CourseAssignMapper {

    private final CourseAssignModel model;

    public CourseAssignMapper(CourseAssignModel model) {
        this.model = model;
    }

    /**
     * 按分配ID查找
     */
    public CourseAssign findByAssignId(Integer assignId) {
        log.info("CourseAssignMapper.findByAssignId 事件流: 进入, assignId=" + assignId);
        CourseAssign result; // 事件流日志临时变量
        Record<CourseAssign, Integer> record = model.find(assignId);
        result = record != null ? record.toObject() : null;
        log.info("CourseAssignMapper.findByAssignId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查找全部分配记录
     */
    public List<CourseAssign> findAll() {
        log.info("CourseAssignMapper.findAll 事件流: 进入");
        List<CourseAssign> result; // 事件流日志临时变量
        RecordList<CourseAssign, Integer> records = model.newQuery()
                .orderBy("assign_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("CourseAssignMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("CourseAssignMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按教师+章节查找是否已分配
     */
    public CourseAssign findByTeacherAndSection(Integer teacherId, Integer sectionId) {
        log.info("CourseAssignMapper.findByTeacherAndSection 事件流: 进入, teacherId=" + teacherId + ", sectionId=" + sectionId);
        CourseAssign result; // 事件流日志临时变量
        Record<CourseAssign, Integer> record = model.newQuery()
                .where("teacher_id", teacherId)
                .where("section_id", sectionId)
                .first();
        result = record != null ? record.toObject() : null;
        log.info("CourseAssignMapper.findByTeacherAndSection 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新分配记录（按主键）
     */
    public int update(CourseAssign assign) {
        log.info("CourseAssignMapper.update 事件流: 进入, assign=" + assign);
        int result; // 事件流日志临时变量
        Record<CourseAssign, Integer> record = model.update(assign);
        result = record != null ? 1 : 0;
        log.info("CourseAssignMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入分配记录
     */
    public Integer insert(CourseAssign assign) {
        log.info("CourseAssignMapper.insert 事件流: 进入, assign=" + assign);
        Integer result; // 事件流日志临时变量
        Record<CourseAssign, Integer> record = model.create(assign);
        result = record.getEntity().getAssignId();
        log.info("CourseAssignMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除分配记录
     */
    public int delete(Integer assignId) {
        log.info("CourseAssignMapper.delete 事件流: 进入, assignId=" + assignId);
        int result; // 事件流日志临时变量
        Record<CourseAssign, Integer> record = model.find(assignId);
        if (record == null) {
            result = 0;
            log.info("CourseAssignMapper.delete 事件流: 返回, 结果: " + result);
            return result;
        }
        record.delete();
        result = 1;
        log.info("CourseAssignMapper.delete 事件流: 返回, 结果: " + result);
        return result;
    }
}
