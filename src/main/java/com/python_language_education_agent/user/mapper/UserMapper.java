package com.python_language_education_agent.user.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.user.entity.User;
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
@Slf4j
public class UserMapper {

    private final UserModel userModel;

    public UserMapper(UserModel userModel) {
        this.userModel = userModel;
    }

    /**
     * 按手机号查找用户
     */
    public User findByPhone(String phone) {
        log.info("UserMapper.findByPhone 事件流: 进入, phone=" + phone);
        User result; // 事件流日志临时变量
        Record<User, Integer> record = userModel.newQuery()
                .where("phone", phone)
                .first();
        result = record != null ? record.toObject() : null;
        log.info("UserMapper.findByPhone 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按邮箱查找用户
     */
    public User findByEmail(String email) {
        log.info("UserMapper.findByEmail 事件流: 进入, email=" + email);
        User result; // 事件流日志临时变量
        Record<User, Integer> record = userModel.newQuery()
                .where("email", email)
                .first();
        result = record != null ? record.toObject() : null;
        log.info("UserMapper.findByEmail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按主键查找用户
     */
    public User findById(Integer userId) {
        log.info("UserMapper.findById 事件流: 进入, userId=" + userId);
        User result; // 事件流日志临时变量
        Record<User, Integer> record = userModel.find(userId);
        result = record != null ? record.toObject() : null;
        log.info("UserMapper.findById 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查找所有用户
     */
    public List<User> findAll() {
        log.info("UserMapper.findAll 事件流: 进入");
        List<User> result; // 事件流日志临时变量
        RecordList<User, Integer> records = userModel.newQuery().get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("UserMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("UserMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入用户，返回生成的主键
     */
    public Integer insert(User user) {
        log.info("UserMapper.insert 事件流: 进入, user=" + user);
        Integer result; // 事件流日志临时变量
        user.setCreateTime(LocalDateTime.now());
        Record<User, Integer> record = userModel.create(user);
        // create() 自动回填主键到实体
        result = record.getEntity().getUserId();
        log.info("UserMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新用户（按主键）
     */
    public int update(User user) {
        log.info("UserMapper.update 事件流: 进入, user=" + user);
        int result; // 事件流日志临时变量
        Record<User, Integer> record = userModel.update(user);
        result = record != null ? 1 : 0;
        log.info("UserMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 手机号是否已存在
     */
    public boolean existsByPhone(String phone) {
        log.info("UserMapper.existsByPhone 事件流: 进入, phone=" + phone);
        boolean result; // 事件流日志临时变量
        Long count = userModel.newQuery()
                .where("phone", phone)
                .aggregate(AggregatesType.count, "user_id");
        result = count != null && count > 0;
        log.info("UserMapper.existsByPhone 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 邮箱是否已存在
     */
    public boolean existsByEmail(String email) {
        log.info("UserMapper.existsByEmail 事件流: 进入, email=" + email);
        boolean result; // 事件流日志临时变量
        Long count = userModel.newQuery()
                .where("email", email)
                .aggregate(AggregatesType.count, "user_id");
        result = count != null && count > 0;
        log.info("UserMapper.existsByEmail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按角色查找用户（1学生 2教师 3超管）
     */
    public List<User> findByRole(Integer role) {
        log.info("UserMapper.findByRole 事件流: 进入, role=" + role);
        List<User> result; // 事件流日志临时变量
        RecordList<User, Integer> records = userModel.newQuery()
                .where("role", role)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("UserMapper.findByRole 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("UserMapper.findByRole 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新用户角色（按主键）
     */
    public int updateRole(Integer userId, Integer role) {
        log.info("UserMapper.updateRole 事件流: 进入, userId=" + userId + ", role=" + role);
        int result; // 事件流日志临时变量
        User user = findById(userId);
        if (user != null) {
            user.setRole(role);
            result = update(user);
        } else {
            result = 0;
        }
        log.info("UserMapper.updateRole 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除用户（按主键）
     */
    public int deleteById(Integer userId) {
        log.info("UserMapper.deleteById 事件流: 进入, userId=" + userId);
        int result; // 事件流日志临时变量
        Record<User, Integer> record = userModel.find(userId);
        if (record == null) {
            result = 0;
            log.info("UserMapper.deleteById 事件流: 返回, 结果: " + result);
            return result;
        }
        record.delete();
        result = 1;
        log.info("UserMapper.deleteById 事件流: 返回, 结果: " + result);
        return result;
    }

}
