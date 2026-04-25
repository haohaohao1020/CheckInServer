package com.checkin.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticsOverviewVO {

    private Integer totalEmployees;
    private Integer todayCheckin;
    private Integer todayLate;
    private Integer todayAbsent;
    private MonthStatisticsVO monthStatistics;
    private Integer leavePending;
    private Integer overtimePending;
    private Integer recheckPending;

    @Data
    public static class MonthStatisticsVO {
        private Integer normal;
        private Integer late;
        private Integer early;
        private Integer absent;
    }
}
