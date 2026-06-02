package com.huice.test.compent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisDataComponent {
    private final StringRedisTemplate stringRedisTemplate;
    public Map<Object, Object> getUserCache(Long userid) {
        String key = "user:cache:" + userid;
        Map<Object, Object> map = stringRedisTemplate.opsForHash().entries(key);
        if (map == null) {
            log.info("用户缓存未命中");
        }
        return map;
    }

    public void setUserCache(Long id, Map<String, String> userInfo) {
        String key = "user:cache:" + id;
        stringRedisTemplate.opsForHash().putAll(key, userInfo);
        //30分钟缓存
        stringRedisTemplate.expire(key, Duration.ofMinutes(30));
    }
}
