package com.python_language_education_agent.sandbox.mapper;

import com.python_language_education_agent.sandbox.entity.SyntaxUnit;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 语法单元数据模型 (gaarason ORM)
 */
@Component
public class SyntaxUnitModel extends Model<QueryBuilder<SyntaxUnit, Integer>, SyntaxUnit, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public SyntaxUnitModel() {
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
