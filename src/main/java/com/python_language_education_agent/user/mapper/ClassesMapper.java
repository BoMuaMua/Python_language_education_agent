package com.python_language_education_agent.user.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.user.entity.Classes;
import gaarason.database.appointment.AggregatesType;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 班级数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class ClassesMapper {

    private final ClassesModel classesModel;

    public ClassesMapper(ClassesModel classesModel) {
        this.classesModel = classesModel;
    }

    /**
     * 按主键查找班级
     */
    public Classes findByClassId(Integer classId) {
        log.info("ClassesMapper.findByClassId 事件流: 进入, classId=" + classId);
        Classes result; // 事件流日志临时变量
        Record<Classes, Integer> record = classesModel.find(classId);
        result = record != null ? record.toObject() : null;
        log.info("ClassesMapper.findByClassId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查找所有班级
     */
    public List<Classes> findAll() {
        log.info("ClassesMapper.findAll 事件流: 进入");
        List<Classes> result; // 事件流日志临时变量
        RecordList<Classes, Integer> records = classesModel.newQuery().get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("ClassesMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("ClassesMapper.findAll 事件流: 返回, 结果: " + result.size() + "条");
        return result;
    }

    /**
     * 插入班级，返回生成的主键
     */
    public Integer insert(Classes clazz) {
        log.info("ClassesMapper.insert 事件流: 进入, clazz=" + clazz);
        Integer result; // 事件流日志临时变量
        clazz.setCreateTime(LocalDateTime.now());
        Record<Classes, Integer> record = classesModel.create(clazz);
        // create() 自动回填主键到实体
        result = record.getEntity().getClassId();
        log.info("ClassesMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新班级（按主键）
     */
    public int update(Classes clazz) {
        log.info("ClassesMapper.update 事件流: 进入, clazz=" + clazz);
        int result; // 事件流日志临时变量
        Record<Classes, Integer> record = classesModel.update(clazz);
        result = record != null ? 1 : 0;
        log.info("ClassesMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除班级
     */
    public int delete(Integer classId) {
        log.info("ClassesMapper.delete 事件流: 进入, classId=" + classId);
        int result; // 事件流日志临时变量
        Record<Classes, Integer> record = classesModel.find(classId);
        if (record == null) {
            result = 0;
            log.info("ClassesMapper.delete 事件流: 返回, 结果: " + result);
            return result;
        }
        record.delete();
        result = 1;
        log.info("ClassesMapper.delete 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 班级名称是否已存在
     */
    public boolean existsByClassName(String className) {
        log.info("ClassesMapper.existsByClassName 事件流: 进入, className=" + className);
        boolean result; // 事件流日志临时变量
        Long count = classesModel.newQuery()
                .where("class_name", className)
                .aggregate(AggregatesType.count, "class_id");
        result = count != null && count > 0;
        log.info("ClassesMapper.existsByClassName 事件流: 返回, 结果: " + result);
        return result;
    }
}
