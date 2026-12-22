package com.python_language_education_agent.practice.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.practice.entity.AnsweringSituationOfExercises;
import gaarason.database.appointment.AggregatesType;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 答题情况数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class AnsweringSituationMapper {

    private final AnsweringSituationModel model;

    public AnsweringSituationMapper(AnsweringSituationModel model) {
        this.model = model;
    }

    /**
     * 插入答题记录，返回 ID
     */
    public Integer insert(AnsweringSituationOfExercises situation) {
        log.info("AnsweringSituationMapper.insert 事件流: 进入, situation=" + situation);
        Integer result; // 事件流日志临时变量
        if (situation.getAnswerTime() == null) {
            situation.setAnswerTime(LocalDateTime.now());
        }
        Record<AnsweringSituationOfExercises, Integer> record = model.create(situation);
        result = record.getEntity().getAnsweringSituationId();
        log.info("AnsweringSituationMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按学生 + 练习查询答题记录
     */
    public List<AnsweringSituationOfExercises> findByUserIdAndExerciseId(Integer userId, Integer exerciseId) {
        log.info("AnsweringSituationMapper.findByUserIdAndExerciseId 事件流: 进入, userId=" + userId + ", exerciseId=" + exerciseId);
        List<AnsweringSituationOfExercises> result; // 事件流日志临时变量
        RecordList<AnsweringSituationOfExercises, Integer> records = model.newQuery()
                .where("user_id", userId)
                .where("exercise_id", exerciseId)
                .orderBy("answering_situation_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("AnsweringSituationMapper.findByUserIdAndExerciseId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("AnsweringSituationMapper.findByUserIdAndExerciseId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按学生查询全部答题记录
     */
    public List<AnsweringSituationOfExercises> findByUserId(Integer userId) {
        log.info("AnsweringSituationMapper.findByUserId 事件流: 进入, userId=" + userId);
        List<AnsweringSituationOfExercises> result; // 事件流日志临时变量
        RecordList<AnsweringSituationOfExercises, Integer> records = model.newQuery()
                .where("user_id", userId)
                .orderBy("answering_situation_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("AnsweringSituationMapper.findByUserId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("AnsweringSituationMapper.findByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按练习查询答题记录
     */
    public List<AnsweringSituationOfExercises> findByExerciseId(Integer exerciseId) {
        log.info("AnsweringSituationMapper.findByExerciseId 事件流: 进入, exerciseId=" + exerciseId);
        List<AnsweringSituationOfExercises> result; // 事件流日志临时变量
        RecordList<AnsweringSituationOfExercises, Integer> records = model.newQuery()
                .where("exercise_id", exerciseId)
                .orderBy("answering_situation_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("AnsweringSituationMapper.findByExerciseId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("AnsweringSituationMapper.findByExerciseId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计学生某练习正确次数
     */
    public long countCorrectByUserIdAndExerciseId(Integer userId, Integer exerciseId) {
        log.info("AnsweringSituationMapper.countCorrectByUserIdAndExerciseId 事件流: 进入, userId=" + userId + ", exerciseId=" + exerciseId);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("user_id", userId)
                .where("exercise_id", exerciseId)
                .where("is_correct", 1)
                .aggregate(AggregatesType.count, "answering_situation_id");
        log.info("AnsweringSituationMapper.countCorrectByUserIdAndExerciseId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计学生某练习总答题次数
     */
    public long countByUserIdAndExerciseId(Integer userId, Integer exerciseId) {
        log.info("AnsweringSituationMapper.countByUserIdAndExerciseId 事件流: 进入, userId=" + userId + ", exerciseId=" + exerciseId);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("user_id", userId)
                .where("exercise_id", exerciseId)
                .aggregate(AggregatesType.count, "answering_situation_id");
        log.info("AnsweringSituationMapper.countByUserIdAndExerciseId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计学生总答题数
     */
    public long countByUserId(Integer userId) {
        log.info("AnsweringSituationMapper.countByUserId 事件流: 进入, userId=" + userId);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("user_id", userId)
                .aggregate(AggregatesType.count, "answering_situation_id");
        log.info("AnsweringSituationMapper.countByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计学生正确答题数
     */
    public long countCorrectByUserId(Integer userId) {
        log.info("AnsweringSituationMapper.countCorrectByUserId 事件流: 进入, userId=" + userId);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("user_id", userId)
                .where("is_correct", 1)
                .aggregate(AggregatesType.count, "answering_situation_id");
        log.info("AnsweringSituationMapper.countCorrectByUserId 事件流: 返回, 结果: " + result);
        return result;
    }
}
