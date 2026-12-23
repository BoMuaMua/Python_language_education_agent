package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.WeekSubmission;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 周子任务提交记录数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class WeekSubmissionMapper {

    private final WeekSubmissionModel model;

    public WeekSubmissionMapper(WeekSubmissionModel model) {
        this.model = model;
    }

    /**
     * 按用户ID和周号查找提交记录
     */
    public List<WeekSubmission> findByUserAndWeek(Integer userId, Integer weekNo) {
        log.info("WeekSubmissionMapper.findByUserAndWeek 事件流: 进入, userId=" + userId + ", weekNo=" + weekNo);
        List<WeekSubmission> result; // 事件流日志临时变量
        RecordList<WeekSubmission, Integer> records = model.newQuery()
                .where("user_id", userId)
                .where("week_no", weekNo)
                .orderBy("subtask_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("WeekSubmissionMapper.findByUserAndWeek 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("WeekSubmissionMapper.findByUserAndWeek 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户ID、周号、子任务ID查找提交记录（唯一记录，用于重复提交判断）
     */
    public WeekSubmission findByUserWeekSubtask(Integer userId, Integer weekNo, Integer subtaskId) {
        log.info("WeekSubmissionMapper.findByUserWeekSubtask 事件流: 进入, userId=" + userId + ", weekNo=" + weekNo + ", subtaskId=" + subtaskId);
        WeekSubmission result; // 事件流日志临时变量
        RecordList<WeekSubmission, Integer> records = model.newQuery()
                .where("user_id", userId)
                .where("week_no", weekNo)
                .where("subtask_id", subtaskId)
                .get();
        if (records == null || records.isEmpty()) {
            result = null;
            log.info("WeekSubmissionMapper.findByUserWeekSubtask 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.first().toObject();
        log.info("WeekSubmissionMapper.findByUserWeekSubtask 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入提交记录，返回生成的记录ID（自增主键）
     */
    public Integer insert(WeekSubmission submission) {
        log.info("WeekSubmissionMapper.insert 事件流: 进入, submission=" + submission);
        Integer result; // 事件流日志临时变量
        if (submission.getSubmittedAt() == null) {
            submission.setSubmittedAt(LocalDateTime.now());
        }
        Record<WeekSubmission, Integer> record = model.create(submission);
        result = record.getEntity().getSubmissionId();
        log.info("WeekSubmissionMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新提交记录（按主键）
     */
    public int update(WeekSubmission submission) {
        log.info("WeekSubmissionMapper.update 事件流: 进入, submission=" + submission);
        int result; // 事件流日志临时变量
        submission.setSubmittedAt(LocalDateTime.now());
        Record<WeekSubmission, Integer> record = model.update(submission);
        result = record != null ? 1 : 0;
        log.info("WeekSubmissionMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }
}
