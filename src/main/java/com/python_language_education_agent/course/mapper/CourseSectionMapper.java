package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.vo.CourseList;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.course.entity.CourseSection;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 课程章节数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class CourseSectionMapper {

    private final CourseSectionModel model;
    private final CourseListModel courseListModel;

    public CourseSectionMapper(CourseSectionModel model, CourseListModel courseListModel) {
        this.model = model;
        this.courseListModel = courseListModel;
    }

    public CourseSection findBySectionId(Integer sectionId) {
        log.info("CourseSectionMapper.findBySectionId 事件流: 进入, sectionId=" + sectionId);
        CourseSection result; // 事件流日志临时变量
        Record<CourseSection, Integer> record = model.find(sectionId);
        result = record != null ? record.toObject() : null;
        log.info("CourseSectionMapper.findBySectionId 事件流: 返回, 结果: " + result);
        return result;
    }

    public Integer insert(CourseSection section) {
        log.info("CourseSectionMapper.insert 事件流: 进入, section=" + section);
        Integer result; // 事件流日志临时变量
        Record<CourseSection, Integer> record = model.create(section);
        result = record.getEntity().getSectionId();
        log.info("CourseSectionMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    public int update(CourseSection section) {
        log.info("CourseSectionMapper.update 事件流: 进入, section=" + section);
        int result; // 事件流日志临时变量
        Record<CourseSection, Integer> record = model.update(section);
        result = record != null ? 1 : 0;
        log.info("CourseSectionMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    public int delete(Integer sectionId) {
        log.info("CourseSectionMapper.delete 事件流: 进入, sectionId=" + sectionId);
        int result; // 事件流日志临时变量
        Record<CourseSection, Integer> record = model.find(sectionId);
        if (record == null) {
            result = 0;
            log.info("CourseSectionMapper.delete 事件流: 返回, 结果: " + result);
            return result;
        }
        record.delete();
        result = 1;
        log.info("CourseSectionMapper.delete 事件流: 返回, 结果: " + result);
        return result;
    }

    public List<CourseSection> findByCourseId(Integer courseId) {
        log.info("CourseSectionMapper.findByCourseId 事件流: 进入, courseId=" + courseId);
        List<CourseSection> result; // 事件流日志临时变量
        RecordList<CourseSection, Integer> records = model.newQuery()
                .where("course_id", courseId)
                .orderBy("order", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("CourseSectionMapper.findByCourseId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("CourseSectionMapper.findByCourseId 事件流: 返回, 结果: " + result);
        return result;
    }

    public List<CourseList> findAll() {
        log.info("CourseSectionMapper.findAll 事件流: 进入");
        List<CourseList> result; // 事件流日志临时变量
        RecordList<CourseList, Integer> records = courseListModel.newQuery()
                .orderBy("order", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("CourseSectionMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("CourseSectionMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }
}