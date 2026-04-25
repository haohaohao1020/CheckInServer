package com.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.checkin.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("checkin_location")
public class CheckinLocation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String locationName;
    private String address;
    private BigDecimal lng;
    private BigDecimal lat;
    private Integer allowedDistance;
    private Integer status;
}
