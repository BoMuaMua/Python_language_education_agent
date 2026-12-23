package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.WeekSubtask;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 周子任务数据模型 (gaarason ORM)
 */
@Component
public class WeekSubtaskModel extends Model<QueryBuilder<WeekSubtask, Integer>, WeekSubtask, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public WeekSubtaskModel() {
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
