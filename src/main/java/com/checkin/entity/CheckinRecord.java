package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("checkin_record")
public class CheckinRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private LocalDate checkinDate;
    private LocalDateTime checkinTime;
    private LocalDateTime checkoutTime;
    private String checkinStatus;
    private String checkoutStatus;
    private String checkinLocation;
    private String checkoutLocation;
    private BigDecimal checkinLng;
    private BigDecimal checkinLat;
    private BigDecimal checkoutLng;
    private BigDecimal checkoutLat;
    private BigDecimal workDuration;
    private Integer isWeekend;
    private Integer isHoliday;
    private String remark;
}
