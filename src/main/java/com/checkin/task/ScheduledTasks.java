package com.checkin.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.checkin.common.Constants;
import com.checkin.entity.AttendanceStatistics;
import com.checkin.entity.CheckinRecord;
import com.checkin.entity.User;
import com.checkin.mapper.AttendanceStatisticsMapper;
import com.checkin.mapper.CheckinRecordMapper;
import com.checkin.mapper.UserMapper;
import com.checkin.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Slf4j
@Component
public class ScheduledTasks {

    @Resource
    private UserMapper userMapper;

    @Resource
    private CheckinRecordMapper checkinRecordMapper;

    @Resource
    private AttendanceStatisticsMapper attendanceStatisticsMapper;

    @Resource
    private RedisUtils redisUtils;

    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyStatisticsTask() {
        log.info("开始执行每日统计任务...");

        try {
            LocalDate yesterday = LocalDate.now().minusDays(1);

            List<User> users = userMapper.selectList(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getStatus, 1)
                            .eq(User::getDeleted, 0)
            );

            for (User user : users) {
                CheckinRecord record = checkinRecordMapper.selectOne(
                        new LambdaQueryWrapper<CheckinRecord>()
                                .eq(CheckinRecord::getUserId, user.getId())
                                .eq(CheckinRecord::getCheckinDate, yesterday)
                                .eq(CheckinRecord::getDeleted, 0)
                                .last("LIMIT 1")
                );

                if (record == null) {
                    record = new CheckinRecord();
                    record.setUserId(user.getId());
                    record.setCheckinDate(yesterday);
                    record.setCheckinStatus(Constants.CHECKIN_STATUS_ABSENT);
                    record.setCheckoutStatus(Constants.CHECKIN_STATUS_ABSENT);
                    record.setIsWeekend(isWeekend(yesterday) ? 1 : 0);
                    checkinRecordMapper.insert(record);
                }
            }

            log.info("每日统计任务执行完成");
        } catch (Exception e) {
            log.error("每日统计任务执行失败", e);
        }
    }

    @Scheduled(cron = "0 0 3 1 * ?")
    public void monthlyStatisticsTask() {
        log.info("开始执行月度统计任务...");

        try {
            LocalDate now = LocalDate.now();
            LocalDate lastMonth = now.minusMonths(1);
            String month = lastMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            LocalDate monthStart = lastMonth.with(TemporalAdjusters.firstDayOfMonth());
            LocalDate monthEnd = lastMonth.with(TemporalAdjusters.lastDayOfMonth());

            List<User> users = userMapper.selectList(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getStatus, 1)
                            .eq(User::getDeleted, 0)
            );

            for (User user : users) {
                List<CheckinRecord> records = checkinRecordMapper.selectList(
                        new LambdaQueryWrapper<CheckinRecord>()
                                .eq(CheckinRecord::getUserId, user.getId())
                                .ge(CheckinRecord::getCheckinDate, monthStart)
                                .le(CheckinRecord::getCheckinDate, monthEnd)
                                .eq(CheckinRecord::getDeleted, 0)
                );

                int totalDays = records.size();
                int workDays = 0;
                int actualWorkDays = 0;
                int normalDays = 0;
                int lateDays = 0;
                int earlyDays = 0;
                int absentDays = 0;
                BigDecimal workHours = BigDecimal.ZERO;

                for (CheckinRecord record : records) {
                    if (record.getIsWeekend() == null || record.getIsWeekend() == 0) {
                        workDays++;
                    }

                    if (record.getCheckinTime() != null) {
                        actualWorkDays++;
                    }

                    if (Constants.CHECKIN_STATUS_NORMAL.equals(record.getCheckinStatus())
                            && Constants.CHECKIN_STATUS_NORMAL.equals(record.getCheckoutStatus())) {
                        normalDays++;
                    }

                    if (Constants.CHECKIN_STATUS_LATE.equals(record.getCheckinStatus())) {
                        lateDays++;
                    }

                    if (Constants.CHECKIN_STATUS_EARLY.equals(record.getCheckoutStatus())) {
                        earlyDays++;
                    }

                    if (Constants.CHECKIN_STATUS_ABSENT.equals(record.getCheckinStatus())
                            || Constants.CHECKIN_STATUS_ABSENT.equals(record.getCheckoutStatus())) {
                        absentDays++;
                    }

                    if (record.getWorkDuration() != null) {
                        workHours = workHours.add(record.getWorkDuration());
                    }
                }

                BigDecimal attendanceRate = BigDecimal.ZERO;
                if (workDays > 0) {
                    attendanceRate = BigDecimal.valueOf(actualWorkDays)
                            .divide(BigDecimal.valueOf(workDays), 2, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
                }

                AttendanceStatistics statistics = attendanceStatisticsMapper.selectOne(
                        new LambdaQueryWrapper<AttendanceStatistics>()
                                .eq(AttendanceStatistics::getUserId, user.getId())
                                .eq(AttendanceStatistics::getStatisticsMonth, month)
                                .last("LIMIT 1")
                );

                if (statistics == null) {
                    statistics = new AttendanceStatistics();
                    statistics.setUserId(user.getId());
                    statistics.setStatisticsMonth(month);
                    statistics.setTotalDays(totalDays);
                    statistics.setWorkDays(workDays);
                    statistics.setActualWorkDays(actualWorkDays);
                    statistics.setNormalDays(normalDays);
                    statistics.setLateDays(lateDays);
                    statistics.setEarlyDays(earlyDays);
                    statistics.setAbsentDays(absentDays);
                    statistics.setWorkHours(workHours);
                    statistics.setAttendanceRate(attendanceRate);
                    attendanceStatisticsMapper.insert(statistics);
                } else {
                    statistics.setTotalDays(totalDays);
                    statistics.setWorkDays(workDays);
                    statistics.setActualWorkDays(actualWorkDays);
                    statistics.setNormalDays(normalDays);
                    statistics.setLateDays(lateDays);
                    statistics.setEarlyDays(earlyDays);
                    statistics.setAbsentDays(absentDays);
                    statistics.setWorkHours(workHours);
                    statistics.setAttendanceRate(attendanceRate);
                    attendanceStatisticsMapper.updateById(statistics);
                }
            }

            log.info("月度统计任务执行完成");
        } catch (Exception e) {
            log.error("月度统计任务执行失败", e);
        }
    }

    @Scheduled(cron = "0 0 4 * * ?")
    public void clearExpiredCacheTask() {
        log.info("开始执行缓存清理任务...");

        try {
            String shiftKey = Constants.REDIS_KEY_SHIFT_CONFIG + ":default";
            redisUtils.delete(shiftKey);

            log.info("缓存清理任务执行完成");
        } catch (Exception e) {
            log.error("缓存清理任务执行失败", e);
        }
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }
}
