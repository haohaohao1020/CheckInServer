package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_schedule")
public class UserSchedule extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private Long shiftId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
}
