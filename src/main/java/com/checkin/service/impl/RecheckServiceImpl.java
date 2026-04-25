package com.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.checkin.annotation.NoDuplicateSubmit;
import com.checkin.common.Constants;
import com.checkin.common.UserContext;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.RecheckDTO;
import com.checkin.entity.*;
import com.checkin.exception.BusinessException;
import com.checkin.mapper.*;
import com.checkin.service.RecheckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecheckServiceImpl extends ServiceImpl<RecheckApplyMapper, RecheckApply> implements RecheckService {

    @Resource
    private RecheckApplyMapper recheckApplyMapper;

    @Resource
    private CheckinRecordMapper checkinRecordMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
    private ApprovalRecordMapper approvalRecordMapper;

    @Override
    public Page<RecheckApply> getRecheckList(String userName, String status,
                                                Integer page, Integer pageSize) {
        String currentRole = UserContext.getRole();
        Long currentUserId = UserContext.getUserId();

        LambdaQueryWrapper<RecheckApply> wrapper = new LambdaQueryWrapper<>();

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
                        wrapper.in(RecheckApply::getUserId, userIds);
                    }
                }
            } else {
                wrapper.eq(RecheckApply::getUserId, currentUserId);
            }
        }

        if (status != null && !status.isEmpty()) {
            wrapper.eq(RecheckApply::getStatus, status);
        }

        wrapper.orderByDesc(RecheckApply::getCreateTime);

        return recheckApplyMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @NoDuplicateSubmit(expireTime = 3)
    public void applyRecheck(RecheckDTO recheckDTO) {
        Long userId = UserContext.getUserId();

        log.info("用户申请补卡: userId={}, date={}, type={}", userId, recheckDTO.getCheckinDate(), recheckDTO.getApplyType());

        LocalDate today = LocalDate.now();
        if (recheckDTO.getCheckinDate().isAfter(today)) {
            throw new BusinessException("补卡日期不能晚于今天");
        }

        CheckinRecord record = checkinRecordMapper.selectOne(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
                        .eq(CheckinRecord::getCheckinDate, recheckDTO.getCheckinDate())
                        .eq(CheckinRecord::getDeleted, 0)
                        .last("LIMIT 1")
        );

        if (record == null) {
            throw new BusinessException("该日期没有打卡记录");
        }

        RecheckApply existing = recheckApplyMapper.selectOne(
                new LambdaQueryWrapper<RecheckApply>()
                        .eq(RecheckApply::getUserId, userId)
                        .eq(RecheckApply::getCheckinDate, recheckDTO.getCheckinDate())
                        .eq(RecheckApply::getApplyType, recheckDTO.getApplyType())
                        .eq(RecheckApply::getStatus, Constants.APPLY_STATUS_PENDING)
                        .eq(RecheckApply::getDeleted, 0)
                        .last("LIMIT 1")
        );

        if (existing != null) {
            throw new BusinessException("该日期已有待审批的补卡申请");
        }

        RecheckApply apply = new RecheckApply();
        BeanUtils.copyProperties(recheckDTO, apply);
        apply.setUserId(userId);
        apply.setStatus(Constants.APPLY_STATUS_PENDING);
        apply.setApprovalLevel(1);
        apply.setMaxApprovalLevel(2);

        if (Constants.APPLY_TYPE_CHECKIN.equals(recheckDTO.getApplyType())) {
            apply.setOriginalTime(record.getCheckinTime());
        } else {
            apply.setOriginalTime(record.getCheckoutTime());
        }

        Long approverId = getFirstApprover(userId);
        apply.setCurrentApproverId(approverId);

        recheckApplyMapper.insert(apply);

        log.info("补卡申请创建成功: userId={}, applyId={}", userId, apply.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRecheck(ApproveDTO approveDTO) {
        Long userId = UserContext.getUserId();
        String userRole = UserContext.getRole();

        log.info("用户审批补卡: userId={}, applyId={}, status={}", userId, approveDTO.getId(), approveDTO.getStatus());

        RecheckApply apply = recheckApplyMapper.selectById(approveDTO.getId());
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
        record.setApplyType("recheck");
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

                updateCheckinRecord(apply);
            } else {
                apply.setApprovalLevel(apply.getApprovalLevel() + 1);
                Long nextApprover = getNextApprover(apply.getUserId(), apply.getApprovalLevel());
                apply.setCurrentApproverId(nextApprover);
            }
        }

        recheckApplyMapper.updateById(apply);

        log.info("补卡申请审批完成: applyId={}, status={}", apply.getId(), apply.getStatus());
    }

    private void updateCheckinRecord(RecheckApply apply) {
        CheckinRecord record = checkinRecordMapper.selectOne(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, apply.getUserId())
                        .eq(CheckinRecord::getCheckinDate, apply.getCheckinDate())
                        .eq(CheckinRecord::getDeleted, 0)
                        .last("LIMIT 1")
        );

        if (record == null) {
            return;
        }

        if (Constants.APPLY_TYPE_CHECKIN.equals(apply.getApplyType())) {
            record.setCheckinTime(apply.getRequestTime());
            record.setCheckinStatus(Constants.CHECKIN_STATUS_NORMAL);
        } else {
            record.setCheckoutTime(apply.getRequestTime());
            record.setCheckoutStatus(Constants.CHECKIN_STATUS_NORMAL);
        }

        checkinRecordMapper.updateById(record);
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
