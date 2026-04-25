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
@TableName("leave_apply")
public class LeaveApply extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String leaveType;
    private LocalDate startDate;
    private LocalTime startTime;
    private LocalDate endDate;
    private LocalTime endTime;
    private BigDecimal leaveDays;
    private String reason;
    private String attachmentUrl;
    private String status;
    private Long currentApproverId;
    private Integer approvalLevel;
    private Integer maxApprovalLevel;
}
