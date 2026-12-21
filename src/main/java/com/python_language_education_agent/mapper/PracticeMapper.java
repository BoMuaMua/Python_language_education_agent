package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.Practice;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 练习数据访问 (gaarason ORM)
 */
@Repository
public class PracticeMapper {

    private final PracticeModel model;

    public PracticeMapper(PracticeModel model) {
        this.model = model;
    }

    /**
     * 按练习 ID 查找
     */
    public Practice findByPracticeId(Integer practiceId) {
        Record<Practice, Integer> record = model.find(practiceId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 插入练习，返回 ID
     */
    public Integer insert(Practice practice) {
        Record<Practice, Integer> record = model.create(practice);
        return record.getEntity().getPracticeId();
    }

    /**
     * 更新练习
     */
    public int update(Practice practice) {
        Record<Practice, Integer> record = model.update(practice);
        return record != null ? 1 : 0;
    }

    /**
     * 按出题人查询
     */
    public List<Practice> findByQuestionSetter(Integer questionSetter) {
        RecordList<Practice, Integer> records = model.newQuery()
                .where("question_setter", questionSetter)
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按状态查询（发布状态）
     */
    public List<Practice> findByStatus(Integer status) {
        RecordList<Practice, Integer> records = model.newQuery()
                .where("status", status)
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按章节查询
     */
    public List<Practice> findByChapId(Integer chapId) {
        RecordList<Practice, Integer> records = model.newQuery()
                .where("chap_id", chapId)
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 全部练习
     */
    public List<Practice> findAll() {
        RecordList<Practice, Integer> records = model.newQuery()
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }
}
