package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shift_config")
public class ShiftConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String shiftName;
    private String shiftCode;
    private LocalTime checkinTime;
    private LocalTime checkoutTime;
    private Integer lateMinutes;
    private Integer earlyMinutes;
    private String workDays;
    private Integer isDefault;
    private Integer status;
}
