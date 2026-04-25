package com.checkin.vo;

import lombok.Data;

@Data
public class TodayCheckinVO {

    private String date;
    private String checkinTime;
    private String checkoutTime;
    private String checkinStatus;
    private String checkoutStatus;
    private String location;
}
