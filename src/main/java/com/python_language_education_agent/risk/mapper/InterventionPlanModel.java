package com.python_language_education_agent.risk.mapper;

import com.python_language_education_agent.risk.entity.InterventionPlan;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 干预方案数据模型 (gaarason ORM)
 */
@Component
public class InterventionPlanModel extends Model<QueryBuilder<InterventionPlan, Integer>, InterventionPlan, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public InterventionPlanModel() {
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
