package com.python_language_education_agent.course.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.course.entity.PythonChap;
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
@Slf4j
public class PythonChapMapper {

    private final PythonChapModel model;

    public PythonChapMapper(PythonChapModel model) {
        this.model = model;
    }

    public PythonChap findByChapId(Integer chapId) {
        log.info("PythonChapMapper.findByChapId 事件流: 进入, chapId=" + chapId);
        PythonChap result; // 事件流日志临时变量
        Record<PythonChap, Integer> record = model.find(chapId);
        result = record != null ? record.toObject() : null;
        log.info("PythonChapMapper.findByChapId 事件流: 返回, 结果: " + result);
        return result;
    }

    public Integer insert(PythonChap chap) {
        log.info("PythonChapMapper.insert 事件流: 进入, chap=" + chap);
        Integer result; // 事件流日志临时变量
        Record<PythonChap, Integer> record = model.create(chap);
        result = record.getEntity().getChapId();
        log.info("PythonChapMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    public int update(PythonChap chap) {
        log.info("PythonChapMapper.update 事件流: 进入, chap=" + chap);
        int result; // 事件流日志临时变量
        Record<PythonChap, Integer> record = model.update(chap);
        result = record != null ? 1 : 0;
        log.info("PythonChapMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    public int delete(Integer chapId) {
        log.info("PythonChapMapper.delete 事件流: 进入, chapId=" + chapId);
        int result; // 事件流日志临时变量
        Record<PythonChap, Integer> record = model.find(chapId);
        if (record == null) {
            result = 0;
            log.info("PythonChapMapper.delete 事件流: 返回, 结果: " + result);
            return result;
        }
        record.delete();
        result = 1;
        log.info("PythonChapMapper.delete 事件流: 返回, 结果: " + result);
        return result;
    }

    public List<PythonChap> findAll() {
        log.info("PythonChapMapper.findAll 事件流: 进入");
        List<PythonChap> result; // 事件流日志临时变量
        RecordList<PythonChap, Integer> records = model.newQuery()
                .orderBy("order", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("PythonChapMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("PythonChapMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }
}
