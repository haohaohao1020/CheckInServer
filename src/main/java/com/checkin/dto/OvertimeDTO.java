package com.checkin.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class OvertimeDTO {

    @NotNull(message = "加班日期不能为空")
    private LocalDate overtimeDate;

    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

    private String overtimeType;

    @NotBlank(message = "加班原因不能为空")
    private String reason;
}
