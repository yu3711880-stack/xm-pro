package com.it.entity;

import lombok.Data;

@Data
public class Account {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String role;
    private String newPassword;
    private String avatar;
    /** 用户输入的图形验证码（不落库，仅登录时用） */
    private String captcha;
    /** 验证码对应的 uuid（不落库，仅登录时用） */
    private String captchaUuid;
}




