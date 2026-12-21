package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.User;
import gaarason.database.appointment.AggregatesType;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 用户数据访问 (gaarason ORM)
 * <p>
 * 所有数据库操作通过 gaarason Model / QueryBuilder 完成，
 * 不再使用 JdbcTemplate 手写 SQL。
 */
@Repository
public class UserMapper {

    private final UserModel userModel;

    public UserMapper(UserModel userModel) {
        this.userModel = userModel;
    }

    /**
     * 按手机号查找用户
     */
    public User findByPhone(String phone) {
        Record<User, Integer> record = userModel.newQuery()
                .where("phone", phone)
                .first();
        return record != null ? record.toObject() : null;
    }

    /**
     * 按邮箱查找用户
     */
    public User findByEmail(String email) {
        Record<User, Integer> record = userModel.newQuery()
                .where("email", email)
                .first();
        return record != null ? record.toObject() : null;
    }

    /**
     * 按主键查找用户
     */
    public User findById(Integer userId) {
        Record<User, Integer> record = userModel.find(userId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 查找所有用户
     */
    public List<User> findAll() {
        RecordList<User, Integer> records = userModel.newQuery().get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 插入用户，返回生成的主键
     */
    public Integer insert(User user) {
        user.setCreateTime(LocalDateTime.now());
        Record<User, Integer> record = userModel.create(user);
        // create() 自动回填主键到实体
        return record.getEntity().getUserId();
    }

    /**
     * 更新用户（按主键）
     */
    public int update(User user) {
        Record<User, Integer> record = userModel.update(user);
        return record != null ? 1 : 0;
    }

    /**
     * 手机号是否已存在
     */
    public boolean existsByPhone(String phone) {
        Long count = userModel.newQuery()
                .where("phone", phone)
                .aggregate(AggregatesType.count, "user_id");
        return count != null && count > 0;
    }

    /**
     * 邮箱是否已存在
     */
    public boolean existsByEmail(String email) {
        Long count = userModel.newQuery()
                .where("email", email)
                .aggregate(AggregatesType.count, "user_id");
        return count != null && count > 0;
    }
}
