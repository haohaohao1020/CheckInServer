package com.checkin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.checkin.dto.ScheduleDTO;
import com.checkin.entity.UserSchedule;

public interface ScheduleService extends IService<UserSchedule> {

    Page<UserSchedule> getScheduleList(String userName, String department,
                                          Integer page, Integer pageSize);

    void addSchedule(ScheduleDTO scheduleDTO);
}
