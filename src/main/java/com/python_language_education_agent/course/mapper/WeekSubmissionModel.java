package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.WeekSubmission;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 周子任务提交记录数据模型 (gaarason ORM)
 */
@Component
public class WeekSubmissionModel extends Model<QueryBuilder<WeekSubmission, Integer>, WeekSubmission, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public WeekSubmissionModel() {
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
