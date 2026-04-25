package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("approval_record")
public class ApprovalRecord {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long applyId;
    private String applyType;
    private Long approverId;
    private Integer approvalLevel;
    private String approvalAction;
    private String comment;
    private LocalDateTime createTime;
}
