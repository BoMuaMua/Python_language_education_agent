package com.python_language_education_agent.course.mapper;

import com.python_language_education_agent.course.entity.vo.CourseList;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 课程列表数据模型 (gaarason ORM)
 * CourseList 是 course_sections 表的精简视图实体（5 字段），用专属 Model 查询
 */
@Component
public class CourseListModel extends Model<QueryBuilder<CourseList, Integer>, CourseList, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public CourseListModel() {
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
