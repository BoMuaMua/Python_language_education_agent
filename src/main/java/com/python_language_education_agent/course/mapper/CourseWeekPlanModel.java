package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.CourseWeekPlan;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 八周课程周计划数据模型 (gaarason ORM)
 */
@Component
public class CourseWeekPlanModel extends Model<QueryBuilder<CourseWeekPlan, Integer>, CourseWeekPlan, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public CourseWeekPlanModel() {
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
