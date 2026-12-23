package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.WeekSubtask;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 周子任务数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class WeekSubtaskMapper {

    private final WeekSubtaskModel model;

    public WeekSubtaskMapper(WeekSubtaskModel model) {
        this.model = model;
    }

    /**
     * 按主键查找子任务
     */
    public WeekSubtask findBySubtaskId(Integer subtaskId) {
        log.info("WeekSubtaskMapper.findBySubtaskId 事件流: 进入, subtaskId=" + subtaskId);
        WeekSubtask result; // 事件流日志临时变量
        Record<WeekSubtask, Integer> record = model.find(subtaskId);
        result = record != null ? record.toObject() : null;
        log.info("WeekSubtaskMapper.findBySubtaskId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按计划ID查找子任务列表（按 sort_order 升序）
     */
    public List<WeekSubtask> findByPlanId(Integer planId) {
        log.info("WeekSubtaskMapper.findByPlanId 事件流: 进入, planId=" + planId);
        List<WeekSubtask> result; // 事件流日志临时变量
        RecordList<WeekSubtask, Integer> records = model.newQuery()
                .where("plan_id", planId)
                .orderBy("sort_order", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("WeekSubtaskMapper.findByPlanId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("WeekSubtaskMapper.findByPlanId 事件流: 返回, 结果: " + result);
        return result;
    }
}
