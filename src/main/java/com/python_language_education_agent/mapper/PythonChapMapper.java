package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.PythonChap;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 语法章节数据访问 (gaarason ORM)
 */
@Repository
public class PythonChapMapper {

    private final PythonChapModel model;

    public PythonChapMapper(PythonChapModel model) {
        this.model = model;
    }

    public PythonChap findByChapId(Integer chapId) {
        Record<PythonChap, Integer> record = model.find(chapId);
        return record != null ? record.toObject() : null;
    }

    public Integer insert(PythonChap chap) {
        Record<PythonChap, Integer> record = model.create(chap);
        return record.getEntity().getChapId();
    }

    public int update(PythonChap chap) {
        Record<PythonChap, Integer> record = model.update(chap);
        return record != null ? 1 : 0;
    }

    public int delete(Integer chapId) {
        Record<PythonChap, Integer> record = model.find(chapId);
        if (record == null) return 0;
        record.delete();
        return 1;
    }

    public List<PythonChap> findAll() {
        RecordList<PythonChap, Integer> records = model.newQuery()
                .orderBy("order", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }
}
