package com.checkin.vo;

import lombok.Data;

@Data
public class CheckinResultVO {

    private String type;
    private String time;
    private String status;
    private String location;
    private String message;
}
