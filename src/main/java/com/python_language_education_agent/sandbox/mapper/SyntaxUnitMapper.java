package com.python_language_education_agent.sandbox.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.sandbox.entity.SyntaxUnit;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 语法单元数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class SyntaxUnitMapper {

    private final SyntaxUnitModel model;

    public SyntaxUnitMapper(SyntaxUnitModel model) {
        this.model = model;
    }

    /**
     * 按单元 ID 查找
     */
    public SyntaxUnit findByUnitId(Integer unitId) {
        log.info("SyntaxUnitMapper.findByUnitId 事件流: 进入, unitId=" + unitId);
        SyntaxUnit result; // 事件流日志临时变量
        Record<SyntaxUnit, Integer> record = model.find(unitId);
        result = record != null ? record.toObject() : null;
        log.info("SyntaxUnitMapper.findByUnitId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查询全部语法单元（按展示顺序）
     */
    public List<SyntaxUnit> findAll() {
        log.info("SyntaxUnitMapper.findAll 事件流: 进入");
        List<SyntaxUnit> result; // 事件流日志临时变量
        RecordList<SyntaxUnit, Integer> records = model.newQuery()
                .orderBy("order_index", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("SyntaxUnitMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("SyntaxUnitMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入语法单元，返回 ID
     */
    public Integer insert(SyntaxUnit unit) {
        log.info("SyntaxUnitMapper.insert 事件流: 进入, unit=" + unit);
        Integer result; // 事件流日志临时变量
        Record<SyntaxUnit, Integer> record = model.create(unit);
        result = record.getEntity().getUnitId();
        log.info("SyntaxUnitMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新语法单元
     */
    public int update(SyntaxUnit unit) {
        log.info("SyntaxUnitMapper.update 事件流: 进入, unit=" + unit);
        int result; // 事件流日志临时变量
        Record<SyntaxUnit, Integer> record = model.update(unit);
        result = record != null ? 1 : 0;
        log.info("SyntaxUnitMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除语法单元
     */
    public int delete(Integer unitId) {
        log.info("SyntaxUnitMapper.delete 事件流: 进入, unitId=" + unitId);
        int result; // 事件流日志临时变量
        SyntaxUnit unit = findByUnitId(unitId);
        if (unit == null) {
            result = 0;
            log.info("SyntaxUnitMapper.delete 事件流: 返回, 结果: " + result);
            return result;
        }
        Record<SyntaxUnit, Integer> record = model.newRecord().fillEntity(unit);
        record.forceDelete();
        result = 1;
        log.info("SyntaxUnitMapper.delete 事件流: 返回, 结果: " + result);
        return result;
    }
}
