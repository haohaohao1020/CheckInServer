package com.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.checkin.annotation.NoDuplicateSubmit;
import com.checkin.common.Constants;
import com.checkin.common.UserContext;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.OvertimeDTO;
import com.checkin.entity.*;
import com.checkin.exception.BusinessException;
import com.checkin.mapper.*;
import com.checkin.service.OvertimeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OvertimeServiceImpl extends ServiceImpl<OvertimeApplyMapper, OvertimeApply> implements OvertimeService {

    @Resource
    private OvertimeApplyMapper overtimeApplyMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
    private ApprovalRecordMapper approvalRecordMapper;

    @Override
    public Page<OvertimeApply> getOvertimeList(String userName, String status,
                                                  Integer page, Integer pageSize) {
        String currentRole = UserContext.getRole();
        Long currentUserId = UserContext.getUserId();

        LambdaQueryWrapper<OvertimeApply> wrapper = new LambdaQueryWrapper<>();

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
                        wrapper.in(OvertimeApply::getUserId, userIds);
                    }
                }
            } else {
                wrapper.eq(OvertimeApply::getUserId, currentUserId);
            }
        }

        if (status != null && !status.isEmpty()) {
            wrapper.eq(OvertimeApply::getStatus, status);
        }

        wrapper.orderByDesc(OvertimeApply::getCreateTime);

        return overtimeApplyMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @NoDuplicateSubmit(expireTime = 3)
    public void applyOvertime(OvertimeDTO overtimeDTO) {
        Long userId = UserContext.getUserId();

        log.info("用户申请加班: userId={}, date={}", userId, overtimeDTO.getOvertimeDate());

        validateOvertimeTime(overtimeDTO);

        OvertimeApply apply = new OvertimeApply();
        BeanUtils.copyProperties(overtimeDTO, apply);
        apply.setUserId(userId);
        apply.setOvertimeHours(calculateOvertimeHours(overtimeDTO));
        apply.setOvertimeType(determineOvertimeType(overtimeDTO.getOvertimeDate()));
        apply.setStatus(Constants.APPLY_STATUS_PENDING);
        apply.setApprovalLevel(1);
        apply.setMaxApprovalLevel(2);

        Long approverId = getFirstApprover(userId);
        apply.setCurrentApproverId(approverId);

        overtimeApplyMapper.insert(apply);

        log.info("加班申请创建成功: userId={}, applyId={}", userId, apply.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveOvertime(ApproveDTO approveDTO) {
        Long userId = UserContext.getUserId();
        String userRole = UserContext.getRole();

        log.info("用户审批加班: userId={}, applyId={}, status={}", userId, approveDTO.getId(), approveDTO.getStatus());

        OvertimeApply apply = overtimeApplyMapper.selectById(approveDTO.getId());
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        if (!Constants.APPLY_STATUS_PENDING.equals(apply.getStatus())) {
            throw new BusinessException("该申请已处理");
        }

        boolean canApprove = false;
        if (Constants.ROLE_ADMIN.equals(userRole)) {
            canApprove = true;
        } else if (Constants.ROLE_MANAGER.equals(userRole)) {
            User currentUser = userMapper.selectById(userId);
            User applicant = userMapper.selectById(apply.getUserId());
            if (currentUser != null && applicant != null 
                    && currentUser.getDeptId() != null 
                    && currentUser.getDeptId().equals(applicant.getDeptId())) {
                canApprove = true;
            }
        } else if (userId.equals(apply.getCurrentApproverId())) {
            canApprove = true;
        }

        if (!canApprove) {
            throw new BusinessException("无权审批该申请");
        }

        ApprovalRecord record = new ApprovalRecord();
        record.setApplyId(apply.getId());
        record.setApplyType("overtime");
        record.setApproverId(userId);
        record.setApprovalLevel(apply.getApprovalLevel());
        record.setApprovalAction(approveDTO.getStatus());
        record.setComment(approveDTO.getComment());
        record.setCreateTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);

        if (Constants.APPLY_STATUS_REJECTED.equals(approveDTO.getStatus())) {
            apply.setStatus(Constants.APPLY_STATUS_REJECTED);
            apply.setCurrentApproverId(null);
        } else if (Constants.APPLY_STATUS_APPROVED.equals(approveDTO.getStatus())) {
            if (apply.getApprovalLevel() >= apply.getMaxApprovalLevel()) {
                apply.setStatus(Constants.APPLY_STATUS_APPROVED);
                apply.setCurrentApproverId(null);
            } else {
                apply.setApprovalLevel(apply.getApprovalLevel() + 1);
                Long nextApprover = getNextApprover(apply.getUserId(), apply.getApprovalLevel());
                apply.setCurrentApproverId(nextApprover);
            }
        }

        overtimeApplyMapper.updateById(apply);

        log.info("加班申请审批完成: applyId={}, status={}", apply.getId(), apply.getStatus());
    }

    private void validateOvertimeTime(OvertimeDTO dto) {
        LocalDate today = LocalDate.now();

        if (dto.getOvertimeDate().isBefore(today)) {
            throw new BusinessException("加班日期不能早于今天");
        }

        if (dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new BusinessException("结束时间不能早于开始时间");
        }

        Duration duration = Duration.between(dto.getStartTime(), dto.getEndTime());
        if (duration.toMinutes() < 30) {
            throw new BusinessException("加班时长不能少于30分钟");
        }
    }

    private BigDecimal calculateOvertimeHours(OvertimeDTO dto) {
        Duration duration = Duration.between(dto.getStartTime(), dto.getEndTime());
        long minutes = duration.toMinutes();
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
    }

    private String determineOvertimeType(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return Constants.OVERTIME_TYPE_WEEKEND;
        }
        return Constants.OVERTIME_TYPE_NORMAL;
    }

    private Long getFirstApprover(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getDeptId() == null) {
            return null;
        }

        Department dept = departmentMapper.selectById(user.getDeptId());
        if (dept != null && dept.getLeaderId() != null) {
            return dept.getLeaderId();
        }

        List<User> managers = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRoleId, 2)
                        .eq(User::getDeleted, 0)
        );

        if (!managers.isEmpty()) {
            return managers.get(0).getId();
        }

        return null;
    }

    private Long getNextApprover(Long userId, int level) {
        List<User> admins = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRoleId, 1)
                        .eq(User::getDeleted, 0)
        );

        if (!admins.isEmpty()) {
            return admins.get(0).getId();
        }

        return null;
    }
}
