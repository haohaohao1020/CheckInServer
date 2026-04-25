package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class User extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String name;
    private String phone;
    private String email;
    private String avatar;
    private Integer gender;
    private Long deptId;
    private Long roleId;
    private String position;
    private LocalDate entryDate;
    private Integer status;
}
