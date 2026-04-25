package com.checkin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.checkin.entity.AttendanceStatistics;
import com.checkin.vo.StatisticsOverviewVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsService extends IService<AttendanceStatistics> {

    StatisticsOverviewVO getOverview();

    Map<String, Object> getChartData(String type);

    AttendanceStatistics getMonthlyStatistics(Long userId, String month);
}
