package com.checkin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.LeaveDTO;
import com.checkin.entity.LeaveApply;

public interface LeaveService extends IService<LeaveApply> {

    Page<LeaveApply> getLeaveList(String userName, String status, String type,
                                    Integer page, Integer pageSize);

    void applyLeave(LeaveDTO leaveDTO);

    void approveLeave(ApproveDTO approveDTO);
}
