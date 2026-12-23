package com.python_language_education_agent.event.mapper;

import com.python_language_education_agent.event.entity.DisclosureExperiment;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 披露对照实验数据模型 (gaarason ORM)
 */
@Component
public class DisclosureExperimentModel extends Model<QueryBuilder<DisclosureExperiment, Integer>, DisclosureExperiment, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public DisclosureExperimentModel() {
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
