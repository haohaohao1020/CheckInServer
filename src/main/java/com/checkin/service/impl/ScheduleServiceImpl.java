package com.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.checkin.common.Constants;
import com.checkin.common.UserContext;
import com.checkin.dto.ScheduleDTO;
import com.checkin.entity.Department;
import com.checkin.entity.ShiftConfig;
import com.checkin.entity.User;
import com.checkin.entity.UserSchedule;
import com.checkin.exception.BusinessException;
import com.checkin.mapper.DepartmentMapper;
import com.checkin.mapper.ShiftConfigMapper;
import com.checkin.mapper.UserMapper;
import com.checkin.mapper.UserScheduleMapper;
import com.checkin.service.ScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScheduleServiceImpl extends ServiceImpl<UserScheduleMapper, UserSchedule> implements ScheduleService {

    @Resource
    private UserScheduleMapper userScheduleMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
    private ShiftConfigMapper shiftConfigMapper;

    @Override
    public Page<UserSchedule> getScheduleList(String userName, String department,
                                                 Integer page, Integer pageSize) {
        String currentRole = UserContext.getRole();
        Long currentUserId = UserContext.getUserId();

        LambdaQueryWrapper<UserSchedule> wrapper = new LambdaQueryWrapper<>();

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
                        wrapper.in(UserSchedule::getUserId, userIds);
                    }
                }
            } else {
                wrapper.eq(UserSchedule::getUserId, currentUserId);
            }
        }

        wrapper.orderByDesc(UserSchedule::getCreateTime);

        return userScheduleMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSchedule(ScheduleDTO scheduleDTO) {
        Long currentUserId = UserContext.getUserId();
        String currentRole = UserContext.getRole();
        
        log.info("添加排班: operatorId={}, userId={}, shiftId={}", currentUserId, scheduleDTO.getUserId(), scheduleDTO.getShiftId());

        if (scheduleDTO.getEndDate().isBefore(scheduleDTO.getStartDate())) {
            throw new BusinessException("结束日期不能早于开始日期");
        }

        if (scheduleDTO.getEndDate().isBefore(LocalDate.now())) {
            throw new BusinessException("结束日期不能早于今天");
        }

        User targetUser = userMapper.selectById(scheduleDTO.getUserId());
        if (targetUser == null || targetUser.getDeleted() == 1) {
            throw new BusinessException("用户不存在");
        }

        boolean canSchedule = false;
        if (Constants.ROLE_ADMIN.equals(currentRole)) {
            canSchedule = true;
        } else if (Constants.ROLE_MANAGER.equals(currentRole)) {
            User currentUser = userMapper.selectById(currentUserId);
            if (currentUser != null && currentUser.getDeptId() != null 
                    && currentUser.getDeptId().equals(targetUser.getDeptId())) {
                canSchedule = true;
            }
        }

        if (!canSchedule) {
            throw new BusinessException("无权为该用户排班");
        }

        ShiftConfig shift = shiftConfigMapper.selectById(scheduleDTO.getShiftId());
        if (shift == null || shift.getDeleted() == 1) {
            throw new BusinessException("班次不存在");
        }

        UserSchedule existing = userScheduleMapper.selectOne(
                new LambdaQueryWrapper<UserSchedule>()
                        .eq(UserSchedule::getUserId, scheduleDTO.getUserId())
                        .eq(UserSchedule::getStatus, 1)
                        .eq(UserSchedule::getDeleted, 0)
                        .last("LIMIT 1")
        );

        if (existing != null) {
            existing.setStatus(0);
            userScheduleMapper.updateById(existing);
        }

        UserSchedule schedule = new UserSchedule();
        BeanUtils.copyProperties(scheduleDTO, schedule);
        schedule.setStatus(1);

        userScheduleMapper.insert(schedule);

        log.info("排班添加成功: userId={}, scheduleId={}", scheduleDTO.getUserId(), schedule.getId());
    }
}
