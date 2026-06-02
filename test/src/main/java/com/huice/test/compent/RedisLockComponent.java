package com.huice.test.compent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisLockComponent {


    private final StringRedisTemplate redisTemplate;
    private static final String LOCK_PREFIX = "lock:";

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;


     // 静态代码块初始化 Lua 脚本
    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>();
        UNLOCK_SCRIPT.setScriptText(
                "if redis.call('get',KEYS[1])==ARGV[1] then return redis.call('del',KEYS[1]) else return 0 end"
        );
        // 指定返回值为 Long 类型
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    private final ThreadLocal<String> lockValueThreadLocal = new ThreadLocal<>();

     //尝试获取分布式锁
    public boolean tryLock(String key, long expireMillis) {
        // 拼接完整的 Redis key
        String lockKey = LOCK_PREFIX + key;
        // 生成唯一的锁 value（使用 UUID，确保每次获取锁的 value 都不同）
        String lockValue = UUID.randomUUID().toString();
        // 将过期时间从毫秒转换为秒
        long expireSeconds = expireMillis / 1000;
       //获取锁
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, lockValue, java.time.Duration.ofSeconds(expireSeconds));
        if (Boolean.TRUE.equals(success)) {
            // 获取锁成功，将 value 存入 ThreadLocal（用于后续安全释放）
            lockValueThreadLocal.set(lockValue);
            log.info("获取锁成功: key={}, value={}, expireSeconds={}",
                    lockKey, lockValue, expireSeconds);
            return true;
        }
        // 获取锁失败
        log.debug("获取锁失败: key={}", lockKey);
        return false;
    }


     //释放分布式锁
    public void unlock(String key) {
        String lockKey = LOCK_PREFIX + key;
        // 从 ThreadLocal 获取当前线程的锁 value
        String lockValue = lockValueThreadLocal.get();
        // 未获取到 value（说明当前线程未持有该锁）
        if (lockValue == null) {
            log.warn("当前线程未持有锁 key={}", lockKey);
            return;
        }
        // 使用 Lua 脚本执行安全释放
        // 返回值：1=成功释放，0=释放失败（锁已被其他线程持有或已过期）
        Long result = redisTemplate.execute(
                UNLOCK_SCRIPT,
                Collections.singletonList(lockKey),  // KEYS[1]：锁的 key
                lockValue                            // ARGV[1]：当前线程的 value
        );
        // 清理 ThreadLocal
        lockValueThreadLocal.remove();
        if (result != null && result == 1) {
            log.info("释放锁成功: key={}", lockKey);
        } else {
            log.info(" 释放锁失败：锁已过期或被其他线程持有 key={}", lockKey);
        }
    }
}
