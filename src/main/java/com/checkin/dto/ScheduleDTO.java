package com.checkin.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class ScheduleDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "班次ID不能为空")
    private Long shiftId;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
}
