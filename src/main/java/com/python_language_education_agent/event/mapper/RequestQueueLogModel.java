package com.python_language_education_agent.event.mapper;

import com.python_language_education_agent.event.entity.RequestQueueLog;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 请求队列日志数据模型（gaarason ORM）
 */
@Component
public class RequestQueueLogModel extends Model<QueryBuilder<RequestQueueLog, Integer>, RequestQueueLog, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public RequestQueueLogModel() {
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
