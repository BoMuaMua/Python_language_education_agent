package com.python_language_education_agent.event.mapper;

import com.python_language_education_agent.event.entity.Eventlog;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 事件记录数据模型 (gaarason ORM)
 */
@Component
public class EventlogModel extends Model<QueryBuilder<Eventlog, Integer>, Eventlog, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public EventlogModel() {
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
