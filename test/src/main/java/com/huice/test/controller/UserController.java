package com.huice.test.controller;


import com.huice.test.dto.Result;
import com.huice.test.dto.UserRequest;
import com.huice.test.entity.User;
import com.huice.test.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//员工id查询，分页查询，删除

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;


     //根绝id查询
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User u = userService.getById(id);
        return Result.success(u);
    }


    //分页查询默认第一页每页十条
    @GetMapping
    public Result<List<User>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        List<User> users = userService.listAll(page, size);
        return Result.success(users);

    }
    //创建用户
    @PostMapping
    public Result<User> save(@RequestBody UserRequest request) {
        User user = userService.create(
                request.getUsername(),
                request.getEmail(),
                request.getPassword()
        );
        return Result.success(user);
    }
    //删除用户
    @DeleteMapping("/{id}")
    public Result<User> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success(null);
    }

}
