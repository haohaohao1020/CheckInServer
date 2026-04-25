package com.checkin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.checkin.dto.CheckinDTO;
import com.checkin.entity.CheckinRecord;
import com.checkin.vo.CheckinResultVO;
import com.checkin.vo.TodayCheckinVO;

import java.time.LocalDate;

public interface CheckinService extends IService<CheckinRecord> {

    TodayCheckinVO getTodayCheckin();

    CheckinResultVO doCheckin(CheckinDTO checkinDTO);

    Page<CheckinRecord> getCheckinList(Long userId, String userName, String department,
                                         LocalDate startDate, LocalDate endDate,
                                         Integer page, Integer pageSize);

    CheckinRecord getByUserIdAndDate(Long userId, LocalDate date);
}
