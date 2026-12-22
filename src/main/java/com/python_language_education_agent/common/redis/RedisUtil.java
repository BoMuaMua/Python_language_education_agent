package com.python_language_education_agent.common.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Redis 工具类：针对 Redis 的增删改查方法单独封装在此类
 * <p>
 * 基础操作：get / setEx / delete / deleteByPrefix / hasKey / expire / getExpire；
 * JSON 缓存助手：getCache / putCache / getOrLoad / evict / evictByPrefix。
 * <p>
 * 所有方法均做异常兜底：Redis 不可用时记录错误日志并降级（读返回 null、写静默跳过），
 * 保证接口仍可回源 MySQL，不影响业务可用性。
 */
@Component
@Slf4j
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    /** 缓存默认过期时间（秒），来自配置 cache.expire-seconds */
    @Value("${cache.expire-seconds:1800}")
    private long defaultExpireSeconds;

    public RedisUtil(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        log.info("RedisUtil 初始化完成, 默认过期时间=" + defaultExpireSeconds + "秒");
    }

    // ==================== 基础增删改查 ====================

    /**
     * 查：获取 key 对应的值，不存在或异常时返回 null
     */
    public Object get(String key) {
        log.info("RedisUtil.get 事件流: 进入, key=" + key);
        Object result; // 事件流日志临时变量
        try {
            result = redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("RedisUtil.get 执行出错: " + e.getMessage(), e);
            result = null;
        }
        log.info("RedisUtil.get 事件流: 返回, 结果: " + (result != null ? "命中" : "未命中"));
        return result;
    }

    /**
     * 增/改：写入 key 并指定过期时间（秒）
     */
    public void setEx(String key, Object value, long expireSeconds) {
        log.info("RedisUtil.setEx 事件流: 进入, key=" + key + ", expireSeconds=" + expireSeconds);
        try {
            redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(expireSeconds));
        } catch (Exception e) {
            log.error("RedisUtil.setEx 执行出错: " + e.getMessage(), e);
        }
        log.info("RedisUtil.setEx 事件流: 完成");
    }

    /**
     * 增/改：写入 key，使用默认过期时间
     */
    public void set(String key, Object value) {
        setEx(key, value, defaultExpireSeconds);
    }

    /**
     * 删：删除单个 key
     */
    public boolean delete(String key) {
        log.info("RedisUtil.delete 事件流: 进入, key=" + key);
        boolean result; // 事件流日志临时变量
        try {
            Boolean deleted = redisTemplate.delete(key);
            result = deleted != null && deleted;
        } catch (Exception e) {
            log.error("RedisUtil.delete 执行出错: " + e.getMessage(), e);
            result = false;
        }
        log.info("RedisUtil.delete 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删：按前缀批量删除（SCAN 实现，避免 KEYS 命令阻塞）
     *
     * @return 实际删除的键数量
     */
    public long deleteByPrefix(String prefix) {
        log.info("RedisUtil.deleteByPrefix 事件流: 进入, prefix=" + prefix);
        long result; // 事件流日志临时变量
        try {
            ScanOptions options = ScanOptions.scanOptions().match(prefix + "*").count(500).build();
            List<String> keys = redisTemplate.execute((RedisCallback<List<String>>) connection -> {
                List<String> collected = new ArrayList<>();
                try (Cursor<byte[]> cursor = connection.scan(options)) {
                    while (cursor.hasNext()) {
                        collected.add(new String(cursor.next(), StandardCharsets.UTF_8));
                    }
                }
                return collected;
            });
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
            result = keys == null ? 0 : keys.size();
        } catch (Exception e) {
            log.error("RedisUtil.deleteByPrefix 执行出错: " + e.getMessage(), e);
            result = 0;
        }
        log.info("RedisUtil.deleteByPrefix 事件流: 返回, 结果: 删除 " + result + " 个键");
        return result;
    }

    /**
     * 判断 key 是否存在
     */
    public boolean hasKey(String key) {
        log.info("RedisUtil.hasKey 事件流: 进入, key=" + key);
        boolean result; // 事件流日志临时变量
        try {
            Boolean exists = redisTemplate.hasKey(key);
            result = exists != null && exists;
        } catch (Exception e) {
            log.error("RedisUtil.hasKey 执行出错: " + e.getMessage(), e);
            result = false;
        }
        log.info("RedisUtil.hasKey 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 改：设置 key 的过期时间（秒）
     */
    public boolean expire(String key, long expireSeconds) {
        log.info("RedisUtil.expire 事件流: 进入, key=" + key + ", expireSeconds=" + expireSeconds);
        boolean result; // 事件流日志临时变量
        try {
            Boolean ok = redisTemplate.expire(key, Duration.ofSeconds(expireSeconds));
            result = ok != null && ok;
        } catch (Exception e) {
            log.error("RedisUtil.expire 执行出错: " + e.getMessage(), e);
            result = false;
        }
        log.info("RedisUtil.expire 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查：获取 key 的剩余过期时间（秒）；-1 表示永不过期，-2 表示 key 不存在
     */
    public Long getExpire(String key) {
        log.info("RedisUtil.getExpire 事件流: 进入, key=" + key);
        Long result; // 事件流日志临时变量
        try {
            result = redisTemplate.getExpire(key);
        } catch (Exception e) {
            log.error("RedisUtil.getExpire 执行出错: " + e.getMessage(), e);
            result = null;
        }
        log.info("RedisUtil.getExpire 事件流: 返回, 结果: " + result);
        return result;
    }

    // ==================== JSON 缓存助手 ====================

    /**
     * 查缓存：按类型读取缓存值，未命中返回 null；类型不匹配时废弃该缓存并返回 null
     */
    @SuppressWarnings("unchecked")
    public <T> T getCache(String key, Class<T> clazz) {
        log.info("RedisUtil.getCache 事件流: 进入, key=" + key + ", clazz=" + clazz.getSimpleName());
        T result; // 事件流日志临时变量
        Object value = get(key);
        if (value == null) {
            result = null;
        } else if (clazz.isInstance(value)) {
            result = clazz.cast(value);
        } else if (clazz == Long.class && value instanceof Number) {
            // JSON 反序列化小数值可能为 Integer，统一转 Long
            result = (T) Long.valueOf(((Number) value).longValue());
        } else if (clazz == Integer.class && value instanceof Number) {
            result = (T) Integer.valueOf(((Number) value).intValue());
        } else {
            log.error("RedisUtil.getCache 类型不匹配, 废弃该缓存: key=" + key + ", 实际类型=" + value.getClass().getName());
            delete(key);
            result = null;
        }
        log.info("RedisUtil.getCache 事件流: 返回, 结果: " + (result != null ? "命中" : "未命中"));
        return result;
    }

    /**
     * 查缓存：按 TypeReference 读取缓存值（用于泛型集合），未命中返回 null。
     * 值由 GenericJackson2JsonRedisSerializer 依 @class 类型信息自动还原，此处直接转换。
     */
    @SuppressWarnings("unchecked")
    public <T> T getCache(String key, TypeReference<T> typeReference) {
        log.info("RedisUtil.getCache 事件流: 进入, key=" + key + ", type=" + typeReference.getType());
        T result; // 事件流日志临时变量
        Object value = get(key);
        if (value == null) {
            result = null;
        } else {
            result = (T) value;
        }
        log.info("RedisUtil.getCache 事件流: 返回, 结果: " + (result != null ? "命中" : "未命中"));
        return result;
    }

    /**
     * 写缓存：使用默认过期时间
     */
    public void putCache(String key, Object value) {
        putCache(key, value, defaultExpireSeconds);
    }

    /**
     * 写缓存：指定过期时间（秒）
     */
    public void putCache(String key, Object value, long expireSeconds) {
        log.info("RedisUtil.putCache 事件流: 进入, key=" + key + ", expireSeconds=" + expireSeconds);
        if (value == null) {
            log.info("RedisUtil.putCache 事件流: 返回, 结果: 值为空跳过写入");
            return;
        }
        setEx(key, value, expireSeconds);
        log.info("RedisUtil.putCache 事件流: 完成");
    }

    /**
     * 缓存读取助手（cache-aside）：命中直接返回，未命中执行 loader 回源 MySQL 并写入缓存
     */
    public <T> T getOrLoad(String key, Class<T> clazz, Supplier<T> loader) {
        log.info("RedisUtil.getOrLoad 事件流: 进入, key=" + key);
        T cached = getCache(key, clazz);
        if (cached != null) {
            log.info("RedisUtil.getOrLoad 事件流: 返回, 结果: 缓存命中直接返回");
            return cached;
        }
        T value = loader.get();
        putCache(key, value);
        log.info("RedisUtil.getOrLoad 事件流: 返回, 结果: 回源 MySQL 并写入缓存");
        return value;
    }

    /**
     * 缓存读取助手（cache-aside）：按 TypeReference 版本（泛型集合）
     */
    public <T> T getOrLoad(String key, TypeReference<T> typeReference, Supplier<T> loader) {
        log.info("RedisUtil.getOrLoad 事件流: 进入, key=" + key);
        T cached = getCache(key, typeReference);
        if (cached != null) {
            log.info("RedisUtil.getOrLoad 事件流: 返回, 结果: 缓存命中直接返回");
            return cached;
        }
        T value = loader.get();
        putCache(key, value);
        log.info("RedisUtil.getOrLoad 事件流: 返回, 结果: 回源 MySQL 并写入缓存");
        return value;
    }

    /**
     * 废弃单个缓存（增删改操作后调用，防止脏数据）
     */
    public void evict(String key) {
        log.info("RedisUtil.evict 事件流: 进入, key=" + key);
        delete(key);
        log.info("RedisUtil.evict 事件流: 完成");
    }

    /**
     * 废弃前缀下全部缓存（增删改操作后调用，防止脏数据）
     */
    public void evictByPrefix(String prefix) {
        log.info("RedisUtil.evictByPrefix 事件流: 进入, prefix=" + prefix);
        deleteByPrefix(prefix);
        log.info("RedisUtil.evictByPrefix 事件流: 完成");
    }
}
