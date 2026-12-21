package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.SyntaxUnit;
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
public class SyntaxUnitMapper {

    private final SyntaxUnitModel model;

    public SyntaxUnitMapper(SyntaxUnitModel model) {
        this.model = model;
    }

    /**
     * 按单元 ID 查找
     */
    public SyntaxUnit findByUnitId(Integer unitId) {
        Record<SyntaxUnit, Integer> record = model.find(unitId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 查询全部语法单元（按展示顺序）
     */
    public List<SyntaxUnit> findAll() {
        RecordList<SyntaxUnit, Integer> records = model.newQuery()
                .orderBy("order_index", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 插入语法单元，返回 ID
     */
    public Integer insert(SyntaxUnit unit) {
        Record<SyntaxUnit, Integer> record = model.create(unit);
        return record.getEntity().getUnitId();
    }

    /**
     * 更新语法单元
     */
    public int update(SyntaxUnit unit) {
        Record<SyntaxUnit, Integer> record = model.update(unit);
        return record != null ? 1 : 0;
    }

    /**
     * 删除语法单元
     */
    public int delete(Integer unitId) {
        SyntaxUnit unit = findByUnitId(unitId);
        if (unit == null) return 0;
        Record<SyntaxUnit, Integer> record = model.newRecord().fillEntity(unit);
        record.forceDelete();
        return 1;
    }
}
