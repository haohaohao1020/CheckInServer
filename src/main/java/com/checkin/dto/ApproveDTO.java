package com.checkin.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ApproveDTO {

    @NotNull(message = "申请ID不能为空")
    private Long id;

    @NotBlank(message = "审批状态不能为空")
    private String status;

    private String comment;
}
