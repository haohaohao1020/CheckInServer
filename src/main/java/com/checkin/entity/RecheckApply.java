package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recheck_apply")
public class RecheckApply extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private LocalDate checkinDate;
    private String applyType;
    private LocalDateTime originalTime;
    private LocalDateTime requestTime;
    private String reason;
    private String status;
    private Long currentApproverId;
    private Integer approvalLevel;
    private Integer maxApprovalLevel;
}
