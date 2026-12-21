package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.Course;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 课程数据模型 (gaarason ORM)
 */
@Component
public class CourseModel extends Model<QueryBuilder<Course, Integer>, Course, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public CourseModel() {
    }

    @Override
    public GaarasonDataSource getGaarasonDataSource() {
        return gaarasonDataSource;
    }

    @Autowired
    @Lazy
    public void setGaarasonDataSource(GaarasonDataSource gaarasonDataSource) {
        this.gaarasonDataSource = gaarasonDataSource;
    }
}
