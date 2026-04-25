package com.checkin.vo;

import lombok.Data;

import java.util.List;

@Data
public class PageVO<T> {

    private List<T> list;
    private Long total;
    private Integer page;
    private Integer pageSize;
}
