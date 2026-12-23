package com.python_language_education_agent.event.mapper;

import com.python_language_education_agent.event.entity.DisclosureExperiment;
import gaarason.database.appointment.AggregatesType;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 披露对照实验数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class DisclosureExperimentMapper {

    private final DisclosureExperimentModel model;

    public DisclosureExperimentMapper(DisclosureExperimentModel model) {
        this.model = model;
    }

    /**
     * 插入实验记录，返回主键 ID
     */
    public Integer insert(DisclosureExperiment entity) {
        log.info("DisclosureExperimentMapper.insert 事件流: 进入, entity=" + entity);
        Integer result; // 事件流日志临时变量
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        Record<DisclosureExperiment, Integer> record = model.create(entity);
        result = record.getEntity().getExperimentId();
        log.info("DisclosureExperimentMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按实验名查询全部记录
     */
    public List<DisclosureExperiment> findByExperimentName(String experimentName) {
        log.info("DisclosureExperimentMapper.findByExperimentName 事件流: 进入, experimentName=" + experimentName);
        List<DisclosureExperiment> result; // 事件流日志临时变量
        RecordList<DisclosureExperiment, Integer> records = model.newQuery()
                .where("experiment_name", experimentName)
                .orderBy("experiment_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("DisclosureExperimentMapper.findByExperimentName 事件流: 返回, 结果: 空");
            return result;
        }
        result = records.toObjectList();
        log.info("DisclosureExperimentMapper.findByExperimentName 事件流: 返回, 结果: 共 " + result.size() + " 条");
        return result;
    }

    /**
     * 按实验名 + 策略查询记录
     */
    public List<DisclosureExperiment> findByExperimentAndStrategy(String experimentName, String strategy) {
        log.info("DisclosureExperimentMapper.findByExperimentAndStrategy 事件流: 进入, experimentName=" + experimentName + ", strategy=" + strategy);
        List<DisclosureExperiment> result; // 事件流日志临时变量
        RecordList<DisclosureExperiment, Integer> records = model.newQuery()
                .where("experiment_name", experimentName)
                .where("strategy", strategy)
                .orderBy("experiment_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("DisclosureExperimentMapper.findByExperimentAndStrategy 事件流: 返回, 结果: 空");
            return result;
        }
        result = records.toObjectList();
        log.info("DisclosureExperimentMapper.findByExperimentAndStrategy 事件流: 返回, 结果: 共 " + result.size() + " 条");
        return result;
    }

    /**
     * 按实验名 + 策略 + 字段值统计数量 (统计通过/未通过等)
     */
    public long countByExperimentAndStrategy(String experimentName, String strategy, String field, Object value) {
        log.info("DisclosureExperimentMapper.countByExperimentAndStrategy 事件流: 进入, experimentName=" + experimentName + ", strategy=" + strategy + ", field=" + field + ", value=" + value);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("experiment_name", experimentName)
                .where("strategy", strategy)
                .where(field, value)
                .aggregate(AggregatesType.count, "experiment_id");
        log.info("DisclosureExperimentMapper.countByExperimentAndStrategy 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查询全部记录 (实验列表聚合用)
     */
    public List<DisclosureExperiment> findAll() {
        log.info("DisclosureExperimentMapper.findAll 事件流: 进入");
        List<DisclosureExperiment> result; // 事件流日志临时变量
        RecordList<DisclosureExperiment, Integer> records = model.newQuery()
                .orderBy("experiment_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("DisclosureExperimentMapper.findAll 事件流: 返回, 结果: 空");
            return result;
        }
        result = records.toObjectList();
        log.info("DisclosureExperimentMapper.findAll 事件流: 返回, 结果: 共 " + result.size() + " 条");
        return result;
    }
}
