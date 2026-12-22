package com.python_language_education_agent.question.mapper;

import com.python_language_education_agent.question.entity.QuestionBank;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 题库数据模型 (gaarason ORM)
 */
@Component
public class QuestionBankModel extends Model<QueryBuilder<QuestionBank, Integer>, QuestionBank, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public QuestionBankModel() {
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
