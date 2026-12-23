package com.python_language_education_agent.session.mapper;

import com.python_language_education_agent.session.entity.LearningSession;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 学习会话数据模型 (gaarason ORM)
 */
@Component
public class LearningSessionModel extends Model<QueryBuilder<LearningSession, Integer>, LearningSession, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public LearningSessionModel() {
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
