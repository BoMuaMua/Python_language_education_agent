package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.CourseWeekPlan;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 八周课程周计划数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class CourseWeekPlanMapper {

    private final CourseWeekPlanModel model;

    public CourseWeekPlanMapper(CourseWeekPlanModel model) {
        this.model = model;
    }

    /**
     * 按周号查找周计划
     */
    public CourseWeekPlan findByWeekNo(Integer weekNo) {
        log.info("CourseWeekPlanMapper.findByWeekNo 事件流: 进入, weekNo=" + weekNo);
        CourseWeekPlan result; // 事件流日志临时变量
        RecordList<CourseWeekPlan, Integer> records = model.newQuery()
                .where("week_no", weekNo)
                .get();
        if (records == null || records.isEmpty()) {
            result = null;
            log.info("CourseWeekPlanMapper.findByWeekNo 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.first().toObject();
        log.info("CourseWeekPlanMapper.findByWeekNo 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查找全部周计划（按 order_index 升序）
     */
    public List<CourseWeekPlan> findAll() {
        log.info("CourseWeekPlanMapper.findAll 事件流: 进入");
        List<CourseWeekPlan> result; // 事件流日志临时变量
        RecordList<CourseWeekPlan, Integer> records = model.newQuery()
                .orderBy("order_index", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("CourseWeekPlanMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("CourseWeekPlanMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按主键查找周计划
     */
    public CourseWeekPlan findByPlanId(Integer planId) {
        log.info("CourseWeekPlanMapper.findByPlanId 事件流: 进入, planId=" + planId);
        CourseWeekPlan result; // 事件流日志临时变量
        Record<CourseWeekPlan, Integer> record = model.find(planId);
        result = record != null ? record.toObject() : null;
        log.info("CourseWeekPlanMapper.findByPlanId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入周计划，返回生成的主键
     */
    public Integer insert(CourseWeekPlan plan) {
        log.info("CourseWeekPlanMapper.insert 事件流: 进入, plan=" + plan);
        Integer result; // 事件流日志临时变量
        Record<CourseWeekPlan, Integer> record = model.create(plan);
        // create() 自动回填主键到实体
        result = record.getEntity().getPlanId();
        log.info("CourseWeekPlanMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新周计划（按主键）
     */
    public int update(CourseWeekPlan plan) {
        log.info("CourseWeekPlanMapper.update 事件流: 进入, plan=" + plan);
        int result; // 事件流日志临时变量
        Record<CourseWeekPlan, Integer> record = model.update(plan);
        result = record != null ? 1 : 0;
        log.info("CourseWeekPlanMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除周计划
     */
    public int delete(Integer planId) {
        log.info("CourseWeekPlanMapper.delete 事件流: 进入, planId=" + planId);
        int result; // 事件流日志临时变量
        Record<CourseWeekPlan, Integer> record = model.find(planId);
        if (record == null) {
            result = 0;
            log.info("CourseWeekPlanMapper.delete 事件流: 返回, 结果: " + result);
            return result;
        }
        record.delete();
        result = 1;
        log.info("CourseWeekPlanMapper.delete 事件流: 返回, 结果: " + result);
        return result;
}
}
