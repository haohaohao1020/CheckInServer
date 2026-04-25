package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("overtime_apply")
public class OvertimeApply extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private LocalDate overtimeDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal overtimeHours;
    private String overtimeType;
    private String reason;
    private String status;
    private Long currentApproverId;
    private Integer approvalLevel;
    private Integer maxApprovalLevel;
}
