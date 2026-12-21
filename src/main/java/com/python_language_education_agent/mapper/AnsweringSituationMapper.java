package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.AnsweringSituationOfExercises;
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
public class AnsweringSituationMapper {

    private final AnsweringSituationModel model;

    public AnsweringSituationMapper(AnsweringSituationModel model) {
        this.model = model;
    }

    /**
     * 插入答题记录，返回 ID
     */
    public Integer insert(AnsweringSituationOfExercises situation) {
        if (situation.getAnswerTime() == null) {
            situation.setAnswerTime(LocalDateTime.now());
        }
        Record<AnsweringSituationOfExercises, Integer> record = model.create(situation);
        return record.getEntity().getAnsweringSituationId();
    }

    /**
     * 按学生 + 练习查询答题记录
     */
    public List<AnsweringSituationOfExercises> findByUserIdAndExerciseId(Integer userId, Integer exerciseId) {
        RecordList<AnsweringSituationOfExercises, Integer> records = model.newQuery()
                .where("user_id", userId)
                .where("exercise_id", exerciseId)
                .orderBy("answering_situation_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按学生查询全部答题记录
     */
    public List<AnsweringSituationOfExercises> findByUserId(Integer userId) {
        RecordList<AnsweringSituationOfExercises, Integer> records = model.newQuery()
                .where("user_id", userId)
                .orderBy("answering_situation_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按练习查询答题记录
     */
    public List<AnsweringSituationOfExercises> findByExerciseId(Integer exerciseId) {
        RecordList<AnsweringSituationOfExercises, Integer> records = model.newQuery()
                .where("exercise_id", exerciseId)
                .orderBy("answering_situation_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 统计学生某练习正确次数
     */
    public long countCorrectByUserIdAndExerciseId(Integer userId, Integer exerciseId) {
        return model.newQuery()
                .where("user_id", userId)
                .where("exercise_id", exerciseId)
                .where("is_correct", 1)
                .aggregate(AggregatesType.count, "answering_situation_id");
    }

    /**
     * 统计学生某练习总答题次数
     */
    public long countByUserIdAndExerciseId(Integer userId, Integer exerciseId) {
        return model.newQuery()
                .where("user_id", userId)
                .where("exercise_id", exerciseId)
                .aggregate(AggregatesType.count, "answering_situation_id");
    }

    /**
     * 统计学生总答题数
     */
    public long countByUserId(Integer userId) {
        return model.newQuery()
                .where("user_id", userId)
                .aggregate(AggregatesType.count, "answering_situation_id");
    }

    /**
     * 统计学生正确答题数
     */
    public long countCorrectByUserId(Integer userId) {
        return model.newQuery()
                .where("user_id", userId)
                .where("is_correct", 1)
                .aggregate(AggregatesType.count, "answering_situation_id");
    }
}
