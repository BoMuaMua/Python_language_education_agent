package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.QuestionBank;
import gaarason.database.appointment.AggregatesType;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 题库数据访问 (gaarason ORM)
 */
@Repository
public class QuestionBankMapper {

    private final QuestionBankModel model;

    public QuestionBankMapper(QuestionBankModel model) {
        this.model = model;
    }

    /**
     * 按题目 ID 查找
     */
    public QuestionBank findByQuestionId(Integer questionId) {
        Record<QuestionBank, Integer> record = model.find(questionId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 插入题目，返回 ID
     */
    public Integer insert(QuestionBank question) {
        Record<QuestionBank, Integer> record = model.create(question);
        return record.getEntity().getQuestionId();
    }

    /**
     * 更新题目
     */
    public int update(QuestionBank question) {
        Record<QuestionBank, Integer> record = model.update(question);
        return record != null ? 1 : 0;
    }

    /**
     * 删除题目
     */
    public int delete(Integer questionId) {
        Record<QuestionBank, Integer> record = model.find(questionId);
        if (record == null) return 0;
        record.delete();
        return 1;
    }

    /**
     * 按语法单元查询
     */
    public List<QuestionBank> findByGrammarUnit(String grammarUnit) {
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .where("grammar_unit", grammarUnit)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按难度查询
     */
    public List<QuestionBank> findByDifficulty(Integer difficulty) {
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .where("difficulty", difficulty)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按章节查询
     */
    public List<QuestionBank> findByChapId(Integer chapId) {
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .where("chap_id", chapId)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 全部题目
     */
    public List<QuestionBank> findAll() {
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 统计题目数量
     */
    public long count() {
        return model.newQuery().aggregate(AggregatesType.count, "question_id");
    }

    /**
     * 按 ID 列表批量查询
     */
    public List<QuestionBank> findByIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .whereIn("question_id", ids)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }
}