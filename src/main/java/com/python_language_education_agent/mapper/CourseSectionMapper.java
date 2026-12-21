package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.CourseSection;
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
public class CourseSectionMapper {

    private final CourseSectionModel model;

    public CourseSectionMapper(CourseSectionModel model) {
        this.model = model;
    }

    public CourseSection findBySectionId(Integer sectionId) {
        Record<CourseSection, Integer> record = model.find(sectionId);
        return record != null ? record.toObject() : null;
    }

    public Integer insert(CourseSection section) {
        Record<CourseSection, Integer> record = model.create(section);
        return record.getEntity().getSectionId();
    }

    public int update(CourseSection section) {
        Record<CourseSection, Integer> record = model.update(section);
        return record != null ? 1 : 0;
    }

    public int delete(Integer sectionId) {
        Record<CourseSection, Integer> record = model.find(sectionId);
        if (record == null) return 0;
        record.delete();
        return 1;
    }

    public List<CourseSection> findByCourseId(Integer courseId) {
        RecordList<CourseSection, Integer> records = model.newQuery()
                .where("course_id", courseId)
                .orderBy("order", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }
}
