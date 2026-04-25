package com.checkin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.OvertimeDTO;
import com.checkin.entity.OvertimeApply;

public interface OvertimeService extends IService<OvertimeApply> {

    Page<OvertimeApply> getOvertimeList(String userName, String status,
                                           Integer page, Integer pageSize);

    void applyOvertime(OvertimeDTO overtimeDTO);

    void approveOvertime(ApproveDTO approveDTO);
}
