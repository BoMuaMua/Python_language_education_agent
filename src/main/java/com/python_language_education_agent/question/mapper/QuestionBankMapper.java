package com.python_language_education_agent.question.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.question.entity.QuestionBank;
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
@Slf4j
public class QuestionBankMapper {

    private final QuestionBankModel model;

    public QuestionBankMapper(QuestionBankModel model) {
        this.model = model;
    }

    /**
     * 按题目 ID 查找
     */
    public QuestionBank findByQuestionId(Integer questionId) {
        log.info("QuestionBankMapper.findByQuestionId 事件流: 进入, questionId=" + questionId);
        QuestionBank result; // 事件流日志临时变量
        Record<QuestionBank, Integer> record = model.find(questionId);
        result = record != null ? record.toObject() : null;
        log.info("QuestionBankMapper.findByQuestionId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入题目，返回 ID
     */
    public Integer insert(QuestionBank question) {
        log.info("QuestionBankMapper.insert 事件流: 进入, question=" + question);
        Integer result; // 事件流日志临时变量
        Record<QuestionBank, Integer> record = model.create(question);
        result = record.getEntity().getQuestionId();
        log.info("QuestionBankMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新题目
     */
    public int update(QuestionBank question) {
        log.info("QuestionBankMapper.update 事件流: 进入, question=" + question);
        int result; // 事件流日志临时变量
        Record<QuestionBank, Integer> record = model.update(question);
        result = record != null ? 1 : 0;
        log.info("QuestionBankMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除题目
     */
    public int delete(Integer questionId) {
        log.info("QuestionBankMapper.delete 事件流: 进入, questionId=" + questionId);
        int result; // 事件流日志临时变量
        Record<QuestionBank, Integer> record = model.find(questionId);
        if (record == null) {
            result = 0;
            log.info("QuestionBankMapper.delete 事件流: 返回, 结果: " + result);
            return result;
        }
        record.delete();
        result = 1;
        log.info("QuestionBankMapper.delete 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按章节查询
     */
    public List<QuestionBank> findBySectionId(Integer sectionId) {
        log.info("QuestionBankMapper.findBySectionId 事件流: 进入, sectionId=" + sectionId);
        List<QuestionBank> result; // 事件流日志临时变量
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .where("section_id", sectionId)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("QuestionBankMapper.findBySectionId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("QuestionBankMapper.findBySectionId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按难度查询
     */
    public List<QuestionBank> findByDifficulty(Integer difficulty) {
        log.info("QuestionBankMapper.findByDifficulty 事件流: 进入, difficulty=" + difficulty);
        List<QuestionBank> result; // 事件流日志临时变量
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .where("difficulty", difficulty)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("QuestionBankMapper.findByDifficulty 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("QuestionBankMapper.findByDifficulty 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按章节查询
     */
    public List<QuestionBank> findByChapId(Integer chapId) {
        log.info("QuestionBankMapper.findByChapId 事件流: 进入, chapId=" + chapId);
        List<QuestionBank> result; // 事件流日志临时变量
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .where("chap_id", chapId)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("QuestionBankMapper.findByChapId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("QuestionBankMapper.findByChapId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 全部题目
     */
    public List<QuestionBank> findAll() {
        log.info("QuestionBankMapper.findAll 事件流: 进入");
        List<QuestionBank> result; // 事件流日志临时变量
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("QuestionBankMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("QuestionBankMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计题目数量
     */
    public long count() {
        log.info("QuestionBankMapper.count 事件流: 进入");
        long result; // 事件流日志临时变量
        result = model.newQuery().aggregate(AggregatesType.count, "question_id");
        log.info("QuestionBankMapper.count 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按 ID 列表批量查询
     */
    public List<QuestionBank> findByIds(List<Integer> ids) {
        log.info("QuestionBankMapper.findByIds 事件流: 进入, ids=" + ids);
        List<QuestionBank> result; // 事件流日志临时变量
        if (ids == null || ids.isEmpty()) {
            result = Collections.emptyList();
            log.info("QuestionBankMapper.findByIds 事件流: 返回, 结果: " + result);
            return result;
        }
        RecordList<QuestionBank, Integer> records = model.newQuery()
                .whereIn("question_id", ids)
                .orderBy("question_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("QuestionBankMapper.findByIds 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("QuestionBankMapper.findByIds 事件流: 返回, 结果: " + result);
        return result;
    }
}