package com.huice.test.service.impl;

import com.huice.test.compent.RedisDataComponent;
import com.huice.test.entity.User;
import com.huice.test.mapper.UserMapper;
import com.huice.test.service.UserService;
import io.lettuce.core.BitFieldArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceimpl implements UserService {
    private final UserMapper userMapper;
    private final RedisDataComponent redisDataComponent;

    @Override
    public User getById(Long id) {
        Map<Object,Object> m = redisDataComponent.getUserCache(id);
        if(m != null && !m.isEmpty()){
            log.info("命中缓存,id={}",id);
            User user = new User();
            user.setId(id);
            user.setUsername((String) m.get("username"));
            user.setEmail((String) m.get("email"));
            return user;
        }
        log.info("未命中缓存");
        User user = userMapper.findById(id);
        if(user != null){
            Map<String, String> userInfo = new HashMap<>();
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            redisDataComponent.setUserCache(id, userInfo);
            log.info("新增缓存: id={}", id);
        }
        return user;
    }

    @Override
    public List<User> listAll(int page, int size) {
        int start = (page - 1) * size;
        return userMapper.findAll(start,size);
    }

    @Override
    public User create(String username, String email, String password) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        //TODO 应该加密处理，此处暂略
        u.setPassword(password);

        userMapper.insert(u);
        return u;
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
        log.info("删除id={}的用户",id);

    }
}
