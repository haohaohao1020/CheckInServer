package com.checkin.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class RecheckDTO {

    @NotNull(message = "补卡日期不能为空")
    private LocalDate checkinDate;

    @NotBlank(message = "补卡类型不能为空")
    private String applyType;

    @NotNull(message = "申请补卡时间不能为空")
    private LocalDateTime requestTime;

    @NotBlank(message = "补卡原因不能为空")
    private String reason;
}
