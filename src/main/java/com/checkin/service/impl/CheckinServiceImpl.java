package com.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.checkin.annotation.NoDuplicateSubmit;
import com.checkin.common.Constants;
import com.checkin.common.UserContext;
import com.checkin.dto.CheckinDTO;
import com.checkin.entity.*;
import com.checkin.exception.BusinessException;
import com.checkin.mapper.*;
import com.checkin.service.CheckinService;
import com.checkin.utils.BaiduMapUtils;
import com.checkin.utils.RedisUtils;
import com.checkin.vo.CheckinResultVO;
import com.checkin.vo.TodayCheckinVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CheckinServiceImpl extends ServiceImpl<CheckinRecordMapper, CheckinRecord> implements CheckinService {

    @Resource
    private CheckinRecordMapper checkinRecordMapper;

    @Resource
    private ShiftConfigMapper shiftConfigMapper;

    @Resource
    private UserScheduleMapper userScheduleMapper;

    @Resource
    private CheckinLocationMapper checkinLocationMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private BaiduMapUtils baiduMapUtils;

    @Value("${checkin.default-checkin-time:08:30}")
    private String defaultCheckinTime;

    @Value("${checkin.default-checkout-time:18:00}")
    private String defaultCheckoutTime;

    @Value("${checkin.late-minutes:30}")
    private Integer lateMinutes;

    @Value("${checkin.early-minutes:60}")
    private Integer earlyMinutes;

    @Override
    public TodayCheckinVO getTodayCheckin() {
        Long userId = UserContext.getUserId();
        LocalDate today = LocalDate.now();

        CheckinRecord record = getByUserIdAndDate(userId, today);

        TodayCheckinVO vo = new TodayCheckinVO();
        vo.setDate(today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        if (record != null) {
            if (record.getCheckinTime() != null) {
                vo.setCheckinTime(record.getCheckinTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                vo.setCheckinStatus(record.getCheckinStatus());
                vo.setLocation(record.getCheckinLocation());
            }
            if (record.getCheckoutTime() != null) {
                vo.setCheckoutTime(record.getCheckoutTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                vo.setCheckoutStatus(record.getCheckoutStatus());
            }
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @NoDuplicateSubmit(expireTime = 3)
    public CheckinResultVO doCheckin(CheckinDTO checkinDTO) {
        Long userId = UserContext.getUserId();
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        String type = checkinDTO.getType();

        log.info("用户打卡: userId={}, type={}, time={}", userId, type, now);

        ShiftConfig shift = getUserShift(userId, today);
        if (shift == null) {
            shift = getDefaultShift();
        }

        if (checkinDTO.getLng() != null && checkinDTO.getLat() != null) {
            validateLocation(checkinDTO.getLng(), checkinDTO.getLat());
        }

        CheckinRecord record = getByUserIdAndDate(userId, today);
        if (record == null) {
            record = new CheckinRecord();
            record.setUserId(userId);
            record.setCheckinDate(today);
            record.setIsWeekend(isWeekend(today) ? 1 : 0);
        }

        CheckinResultVO result = new CheckinResultVO();
        result.setType(type);
        result.setTime(now.format(DateTimeFormatter.ofPattern("HH:mm")));

        if (Constants.APPLY_TYPE_CHECKIN.equals(type)) {
            if (record.getCheckinTime() != null) {
                throw new BusinessException("今日已打卡上班");
            }

            record.setCheckinTime(now);
            record.setCheckinStatus(calculateCheckinStatus(now, shift));

            if (checkinDTO.getLng() != null && checkinDTO.getLat() != null) {
                record.setCheckinLng(checkinDTO.getLng());
                record.setCheckinLat(checkinDTO.getLat());
                String address = baiduMapUtils.getAddress(checkinDTO.getLng(), checkinDTO.getLat());
                record.setCheckinLocation(address);
                result.setLocation(address);
            } else {
                record.setCheckinLocation("未知位置");
                result.setLocation("未知位置");
            }

            String status = record.getCheckinStatus();
            result.setStatus(status);
            if (Constants.CHECKIN_STATUS_NORMAL.equals(status)) {
                result.setMessage("打卡成功");
            } else if (Constants.CHECKIN_STATUS_LATE.equals(status)) {
                result.setMessage("打卡成功（迟到）");
            } else {
                result.setMessage("打卡异常");
            }

        } else if (Constants.APPLY_TYPE_CHECKOUT.equals(type)) {
            if (record.getCheckoutTime() != null) {
                throw new BusinessException("今日已打卡下班");
            }

            if (record.getCheckinTime() == null) {
                throw new BusinessException("请先打卡上班");
            }

            record.setCheckoutTime(now);
            record.setCheckoutStatus(calculateCheckoutStatus(now, shift));

            if (checkinDTO.getLng() != null && checkinDTO.getLat() != null) {
                record.setCheckoutLng(checkinDTO.getLng());
                record.setCheckoutLat(checkinDTO.getLat());
                String address = baiduMapUtils.getAddress(checkinDTO.getLng(), checkinDTO.getLat());
                record.setCheckoutLocation(address);
                result.setLocation(address);
            } else {
                record.setCheckoutLocation("未知位置");
                result.setLocation("未知位置");
            }

            Duration duration = Duration.between(record.getCheckinTime(), now);
            long totalMinutes = duration.toMinutes();
            double hours = totalMinutes / 60.0;
            record.setWorkDuration(BigDecimal.valueOf(hours).setScale(2, RoundingMode.HALF_UP));

            String status = record.getCheckoutStatus();
            result.setStatus(status);
            if (Constants.CHECKIN_STATUS_NORMAL.equals(status)) {
                result.setMessage("打卡成功");
            } else if (Constants.CHECKIN_STATUS_EARLY.equals(status)) {
                result.setMessage("打卡成功（早退）");
            } else {
                result.setMessage("打卡异常");
            }
        } else {
            throw new BusinessException("无效的打卡类型");
        }

        if (record.getId() == null) {
            checkinRecordMapper.insert(record);
        } else {
            checkinRecordMapper.updateById(record);
        }

        log.info("用户打卡完成: userId={}, type={}, status={}", userId, type, result.getStatus());
        return result;
    }

    @Override
    public Page<CheckinRecord> getCheckinList(Long userId, String userName, String department,
                                                 LocalDate startDate, LocalDate endDate,
                                                 Integer page, Integer pageSize) {
        String currentRole = UserContext.getRole();
        Long currentUserId = UserContext.getUserId();

        LambdaQueryWrapper<CheckinRecord> wrapper = new LambdaQueryWrapper<>();

        if (!Constants.ROLE_ADMIN.equals(currentRole)) {
            if (Constants.ROLE_MANAGER.equals(currentRole)) {
                User currentUser = userMapper.selectById(currentUserId);
                if (currentUser != null && currentUser.getDeptId() != null) {
                    List<User> deptUsers = userMapper.selectList(
                            new LambdaQueryWrapper<User>()
                                    .eq(User::getDeptId, currentUser.getDeptId())
                                    .eq(User::getDeleted, 0)
                    );
                    List<Long> userIds = deptUsers.stream().map(User::getId).collect(Collectors.toList());
                    if (!userIds.isEmpty()) {
                        wrapper.in(CheckinRecord::getUserId, userIds);
                    }
                }
            } else {
                wrapper.eq(CheckinRecord::getUserId, currentUserId);
            }
        }

        if (userId != null) {
            wrapper.eq(CheckinRecord::getUserId, userId);
        }

        if (startDate != null) {
            wrapper.ge(CheckinRecord::getCheckinDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(CheckinRecord::getCheckinDate, endDate);
        }

        wrapper.orderByDesc(CheckinRecord::getCheckinDate);

        return checkinRecordMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public CheckinRecord getByUserIdAndDate(Long userId, LocalDate date) {
        return checkinRecordMapper.selectOne(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
                        .eq(CheckinRecord::getCheckinDate, date)
                        .eq(CheckinRecord::getDeleted, 0)
                        .last("LIMIT 1")
        );
    }

    private ShiftConfig getUserShift(Long userId, LocalDate date) {
        UserSchedule schedule = userScheduleMapper.selectOne(
                new LambdaQueryWrapper<UserSchedule>()
                        .eq(UserSchedule::getUserId, userId)
                        .le(UserSchedule::getStartDate, date)
                        .ge(UserSchedule::getEndDate, date)
                        .eq(UserSchedule::getStatus, 1)
                        .eq(UserSchedule::getDeleted, 0)
                        .last("LIMIT 1")
        );

        if (schedule != null) {
            return shiftConfigMapper.selectById(schedule.getShiftId());
        }
        return null;
    }

    private ShiftConfig getDefaultShift() {
        String cacheKey = Constants.REDIS_KEY_SHIFT_CONFIG + ":default";
        Object cached = redisUtils.get(cacheKey);
        if (cached != null) {
            return (ShiftConfig) cached;
        }

        ShiftConfig shift = shiftConfigMapper.selectOne(
                new LambdaQueryWrapper<ShiftConfig>()
                        .eq(ShiftConfig::getIsDefault, 1)
                        .eq(ShiftConfig::getStatus, 1)
                        .eq(ShiftConfig::getDeleted, 0)
                        .last("LIMIT 1")
        );

        if (shift == null) {
            shift = new ShiftConfig();
            shift.setCheckinTime(LocalTime.parse(defaultCheckinTime));
            shift.setCheckoutTime(LocalTime.parse(defaultCheckoutTime));
            shift.setLateMinutes(lateMinutes);
            shift.setEarlyMinutes(earlyMinutes);
        } else {
            redisUtils.set(cacheKey, shift, 1, TimeUnit.HOURS);
        }

        return shift;
    }

    private void validateLocation(BigDecimal lng, BigDecimal lat) {
        List<CheckinLocation> locations = checkinLocationMapper.selectList(
                new LambdaQueryWrapper<CheckinLocation>()
                        .eq(CheckinLocation::getStatus, 1)
                        .eq(CheckinLocation::getDeleted, 0)
        );

        if (locations.isEmpty()) {
            return;
        }

        for (CheckinLocation location : locations) {
            boolean valid = baiduMapUtils.isWithinAllowedRange(
                    lng, lat, location.getLng(), location.getLat(), location.getAllowedDistance()
            );
            if (valid) {
                return;
            }
        }

        throw new BusinessException("当前位置不在允许的打卡范围内");
    }

    private String calculateCheckinStatus(LocalDateTime checkinTime, ShiftConfig shift) {
        LocalTime shiftTime = shift.getCheckinTime();
        LocalTime actualTime = checkinTime.toLocalTime();

        if (actualTime.isBefore(shiftTime.plusMinutes(shift.getLateMinutes()))) {
            return Constants.CHECKIN_STATUS_NORMAL;
        }

        LocalTime latestTime = shiftTime.plusMinutes(shift.getLateMinutes() * 2);
        if (actualTime.isBefore(latestTime)) {
            return Constants.CHECKIN_STATUS_LATE;
        }

        return Constants.CHECKIN_STATUS_ABSENT;
    }

    private String calculateCheckoutStatus(LocalDateTime checkoutTime, ShiftConfig shift) {
        LocalTime shiftTime = shift.getCheckoutTime();
        LocalTime actualTime = checkoutTime.toLocalTime();

        if (actualTime.isAfter(shiftTime) || actualTime.equals(shiftTime)) {
            return Constants.CHECKIN_STATUS_NORMAL;
        }

        LocalTime earliestTime = shiftTime.minusMinutes(shift.getEarlyMinutes());
        if (actualTime.isAfter(earliestTime)) {
            return Constants.CHECKIN_STATUS_EARLY;
        }

        return Constants.CHECKIN_STATUS_ABSENT;
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }
}
