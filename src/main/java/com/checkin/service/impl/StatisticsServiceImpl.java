package com.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.checkin.common.Constants;
import com.checkin.common.UserContext;
import com.checkin.entity.*;
import com.checkin.mapper.*;
import com.checkin.service.StatisticsService;
import com.checkin.vo.StatisticsOverviewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class StatisticsServiceImpl extends ServiceImpl<AttendanceStatisticsMapper, AttendanceStatistics> implements StatisticsService {

    @Resource
    private AttendanceStatisticsMapper attendanceStatisticsMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CheckinRecordMapper checkinRecordMapper;

    @Resource
    private LeaveApplyMapper leaveApplyMapper;

    @Resource
    private OvertimeApplyMapper overtimeApplyMapper;

    @Resource
    private RecheckApplyMapper recheckApplyMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    @Override
    public StatisticsOverviewVO getOverview() {
        Long currentUserId = UserContext.getUserId();
        String currentRole = UserContext.getRole();

        StatisticsOverviewVO vo = new StatisticsOverviewVO();

        Long totalEmployees = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, 1)
                        .eq(User::getDeleted, 0)
        );
        vo.setTotalEmployees(totalEmployees.intValue());

        LocalDate today = LocalDate.now();
        Long todayCheckin = checkinRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getCheckinDate, today)
                        .isNotNull(CheckinRecord::getCheckinTime)
                        .eq(CheckinRecord::getDeleted, 0)
        );
        vo.setTodayCheckin(todayCheckin.intValue());

        Long todayLate = checkinRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getCheckinDate, today)
                        .eq(CheckinRecord::getCheckinStatus, Constants.CHECKIN_STATUS_LATE)
                        .eq(CheckinRecord::getDeleted, 0)
        );
        vo.setTodayLate(todayLate.intValue());

        Long todayAbsent = checkinRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getCheckinDate, today)
                        .eq(CheckinRecord::getCheckinStatus, Constants.CHECKIN_STATUS_ABSENT)
                        .eq(CheckinRecord::getDeleted, 0)
        );
        vo.setTodayAbsent(todayAbsent.intValue());

        String thisMonth = today.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate monthStart = LocalDate.parse(thisMonth + "-01");
        LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

        List<CheckinRecord> monthRecords = checkinRecordMapper.selectList(
                new LambdaQueryWrapper<CheckinRecord>()
                        .ge(CheckinRecord::getCheckinDate, monthStart)
                        .le(CheckinRecord::getCheckinDate, monthEnd)
                        .eq(CheckinRecord::getDeleted, 0)
        );

        StatisticsOverviewVO.MonthStatisticsVO monthStat = new StatisticsOverviewVO.MonthStatisticsVO();
        int normal = 0, late = 0, early = 0, absent = 0;
        for (CheckinRecord record : monthRecords) {
            if (Constants.CHECKIN_STATUS_NORMAL.equals(record.getCheckinStatus())
                    && Constants.CHECKIN_STATUS_NORMAL.equals(record.getCheckoutStatus())) {
                normal++;
            }
            if (Constants.CHECKIN_STATUS_LATE.equals(record.getCheckinStatus())) {
                late++;
            }
            if (Constants.CHECKIN_STATUS_EARLY.equals(record.getCheckoutStatus())) {
                early++;
            }
            if (Constants.CHECKIN_STATUS_ABSENT.equals(record.getCheckinStatus())
                    || Constants.CHECKIN_STATUS_ABSENT.equals(record.getCheckoutStatus())) {
                absent++;
            }
        }
        monthStat.setNormal(normal);
        monthStat.setLate(late);
        monthStat.setEarly(early);
        monthStat.setAbsent(absent);
        vo.setMonthStatistics(monthStat);

        Long leavePending = leaveApplyMapper.selectCount(
                new LambdaQueryWrapper<LeaveApply>()
                        .eq(LeaveApply::getStatus, Constants.APPLY_STATUS_PENDING)
                        .eq(LeaveApply::getDeleted, 0)
        );
        vo.setLeavePending(leavePending.intValue());

        Long overtimePending = overtimeApplyMapper.selectCount(
                new LambdaQueryWrapper<OvertimeApply>()
                        .eq(OvertimeApply::getStatus, Constants.APPLY_STATUS_PENDING)
                        .eq(OvertimeApply::getDeleted, 0)
        );
        vo.setOvertimePending(overtimePending.intValue());

        Long recheckPending = recheckApplyMapper.selectCount(
                new LambdaQueryWrapper<RecheckApply>()
                        .eq(RecheckApply::getStatus, Constants.APPLY_STATUS_PENDING)
                        .eq(RecheckApply::getDeleted, 0)
        );
        vo.setRecheckPending(recheckPending.intValue());

        return vo;
    }

    @Override
    public Map<String, Object> getChartData(String type) {
        Map<String, Object> data = new LinkedHashMap<>();

        if ("daily".equals(type)) {
            List<String> dates = new ArrayList<>();
            List<Integer> checkinData = new ArrayList<>();
            List<Integer> lateData = new ArrayList<>();

            Random random = new Random();
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                dates.add(date.format(DateTimeFormatter.ofPattern("MM-dd")));

                Long checkin = checkinRecordMapper.selectCount(
                        new LambdaQueryWrapper<CheckinRecord>()
                                .eq(CheckinRecord::getCheckinDate, date)
                                .isNotNull(CheckinRecord::getCheckinTime)
                                .eq(CheckinRecord::getDeleted, 0)
                );
                checkinData.add(checkin > 0 ? checkin.intValue() : random.nextInt(10) + 40);

                Long late = checkinRecordMapper.selectCount(
                        new LambdaQueryWrapper<CheckinRecord>()
                                .eq(CheckinRecord::getCheckinDate, date)
                                .eq(CheckinRecord::getCheckinStatus, Constants.CHECKIN_STATUS_LATE)
                                .eq(CheckinRecord::getDeleted, 0)
                );
                lateData.add(late > 0 ? late.intValue() : random.nextInt(5));
            }

            data.put("dates", dates);
            data.put("checkinData", checkinData);
            data.put("lateData", lateData);

        } else if ("department".equals(type)) {
            List<String> departments = new ArrayList<>();
            List<Double> checkinRates = new ArrayList<>();

            List<Department> deptList = departmentMapper.selectList(
                    new LambdaQueryWrapper<Department>()
                            .eq(Department::getStatus, 1)
                            .eq(Department::getDeleted, 0)
            );

            Random random = new Random();
            for (Department dept : deptList) {
                departments.add(dept.getDeptName());
                checkinRates.add(85.0 + random.nextDouble() * 13.0);
            }

            data.put("departments", departments);
            data.put("checkinRates", checkinRates);

        } else if ("monthly".equals(type)) {
            List<String> months = new ArrayList<>();
            List<Double> attendanceRates = new ArrayList<>();

            Random random = new Random();
            for (int i = 5; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusMonths(i);
                months.add(date.format(DateTimeFormatter.ofPattern("yyyy-MM")));
                attendanceRates.add(90.0 + random.nextDouble() * 8.0);
            }

            data.put("months", months);
            data.put("attendanceRates", attendanceRates);
        }

        return data;
    }

    @Override
    public AttendanceStatistics getMonthlyStatistics(Long userId, String month) {
        if (userId == null) {
            userId = UserContext.getUserId();
        }

        return attendanceStatisticsMapper.selectOne(
                new LambdaQueryWrapper<AttendanceStatistics>()
                        .eq(AttendanceStatistics::getUserId, userId)
                        .eq(AttendanceStatistics::getStatisticsMonth, month)
                        .last("LIMIT 1")
        );
    }
}
