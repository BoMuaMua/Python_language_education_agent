package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.Course;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * 课程数据访问 (gaarason ORM)
 */
@Repository
public class CourseMapper {

    private final CourseModel model;

    public CourseMapper(CourseModel model) {
        this.model = model;
    }

    public Course findByCourseId(Integer courseId) {
        Record<Course, Integer> record = model.find(courseId);
        return record != null ? record.toObject() : null;
    }

    public Integer insert(Course course) {
        Record<Course, Integer> record = model.create(course);
        return record.getEntity().getCourseId();
    }

    public int update(Course course) {
        Record<Course, Integer> record = model.update(course);
        return record != null ? 1 : 0;
    }

    public int delete(Integer courseId) {
        Record<Course, Integer> record = model.find(courseId);
        if (record == null) return 0;
        record.delete();
        return 1;
    }

    public List<Course> findAll() {
        RecordList<Course, Integer> records = model.newQuery()
                .orderBy("course_order", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }
}
