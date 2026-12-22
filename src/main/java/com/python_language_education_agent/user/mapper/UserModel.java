package com.python_language_education_agent.user.mapper;

import com.python_language_education_agent.user.entity.User;
import gaarason.database.contract.connection.GaarasonDataSource;
import gaarason.database.eloquent.Model;
import gaarason.database.query.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 用户数据模型 (gaarason ORM)
 * <p>
 * 注册为 Spring Bean，由框架通过 ModelInstanceProvider 管理。
 * 使用 @Lazy 注入 GaarasonDataSource 以打破循环依赖：
 * UserModel → GaarasonDataSource → Container → 扫描 UserModel
 */
@Component
public class UserModel extends Model<QueryBuilder<User, Integer>, User, Integer> {

    private GaarasonDataSource gaarasonDataSource;

    public UserModel() {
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
