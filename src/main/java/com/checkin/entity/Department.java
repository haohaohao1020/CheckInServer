package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_department")
public class Department extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String deptName;
    private Long parentId;
    private Long leaderId;
    private Integer sort;
    private Integer status;
}
