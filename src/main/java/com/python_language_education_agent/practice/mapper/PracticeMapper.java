package com.python_language_education_agent.practice.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.practice.entity.Practice;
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
@Slf4j
public class PracticeMapper {

    private final PracticeModel model;

    public PracticeMapper(PracticeModel model) {
        this.model = model;
    }

    /**
     * 按练习 ID 查找
     */
    public Practice findByPracticeId(Integer practiceId) {
        log.info("PracticeMapper.findByPracticeId 事件流: 进入, practiceId=" + practiceId);
        Practice result; // 事件流日志临时变量
        Record<Practice, Integer> record = model.find(practiceId);
        result = record != null ? record.toObject() : null;
        log.info("PracticeMapper.findByPracticeId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入练习，返回 ID
     */
    public Integer insert(Practice practice) {
        log.info("PracticeMapper.insert 事件流: 进入, practice=" + practice);
        Integer result; // 事件流日志临时变量
        Record<Practice, Integer> record = model.create(practice);
        result = record.getEntity().getPracticeId();
        log.info("PracticeMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新练习
     */
    public int update(Practice practice) {
        log.info("PracticeMapper.update 事件流: 进入, practice=" + practice);
        int result; // 事件流日志临时变量
        Record<Practice, Integer> record = model.update(practice);
        result = record != null ? 1 : 0;
        log.info("PracticeMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按出题人查询
     */
    public List<Practice> findByQuestionSetter(Integer questionSetter) {
        log.info("PracticeMapper.findByQuestionSetter 事件流: 进入, questionSetter=" + questionSetter);
        List<Practice> result; // 事件流日志临时变量
        RecordList<Practice, Integer> records = model.newQuery()
                .where("question_setter", questionSetter)
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("PracticeMapper.findByQuestionSetter 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("PracticeMapper.findByQuestionSetter 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按状态查询（发布状态）
     */
    public List<Practice> findByStatus(Integer status) {
        log.info("PracticeMapper.findByStatus 事件流: 进入, status=" + status);
        List<Practice> result; // 事件流日志临时变量
        RecordList<Practice, Integer> records = model.newQuery()
                .where("status", status)
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("PracticeMapper.findByStatus 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("PracticeMapper.findByStatus 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按章节查询
     */
    public List<Practice> findByChapId(Integer chapId) {
        log.info("PracticeMapper.findByChapId 事件流: 进入, chapId=" + chapId);
        List<Practice> result; // 事件流日志临时变量
        RecordList<Practice, Integer> records = model.newQuery()
                .where("chap_id", chapId)
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("PracticeMapper.findByChapId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("PracticeMapper.findByChapId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 全部练习
     */
    public List<Practice> findAll() {
        log.info("PracticeMapper.findAll 事件流: 进入");
        List<Practice> result; // 事件流日志临时变量
        RecordList<Practice, Integer> records = model.newQuery()
                .orderBy("practice_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("PracticeMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("PracticeMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }
}
