package com.python_language_education_agent.practice.mapper;

import com.python_language_education_agent.practice.entity.Practice;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 练习数据模型 (gaarason ORM)
 */
@Component
public class PracticeModel extends Model<QueryBuilder<Practice, Integer>, Practice, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public PracticeModel() {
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
