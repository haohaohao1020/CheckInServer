package com.checkin.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class CheckinDTO {

    @NotBlank(message = "打卡类型不能为空")
    private String type;

    private BigDecimal lng;

    private BigDecimal lat;

    private String location;
}
