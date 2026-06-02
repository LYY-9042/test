package com.huice.test.dto;

import lombok.Data;

@Data
public class UserRequest {
    //姓名必填
    private String username;
    //邮箱选填
    private String email;
    //密码必填
    private String password;

}
