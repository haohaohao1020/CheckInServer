package com.checkin.vo;

import lombok.Data;

@Data
public class UserInfoVO {

    private Long id;
    private String username;
    private String name;
    private String role;
    private String department;
    private String avatar;
    private String phone;
    private String email;
}
