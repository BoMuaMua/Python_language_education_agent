package com.python_language_education_agent.session.mapper;

import com.python_language_education_agent.session.entity.SessionUnitProgress;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 会话-单元进度 ORM 模型（gaarason）
 */
@Component
public class SessionUnitProgressModel extends Model<QueryBuilder<SessionUnitProgress, Integer>, SessionUnitProgress, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public SessionUnitProgressModel() {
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
