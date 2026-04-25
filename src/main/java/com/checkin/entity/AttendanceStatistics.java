package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("attendance_statistics")
public class AttendanceStatistics extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String statisticsMonth;
    private Integer totalDays;
    private Integer workDays;
    private Integer actualWorkDays;
    private Integer normalDays;
    private Integer lateDays;
    private Integer earlyDays;
    private Integer absentDays;
    private BigDecimal leaveDays;
    private BigDecimal overtimeHours;
    private BigDecimal workHours;
    private BigDecimal attendanceRate;
}
