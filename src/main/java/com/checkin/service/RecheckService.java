package com.checkin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.RecheckDTO;
import com.checkin.entity.RecheckApply;

public interface RecheckService extends IService<RecheckApply> {

    Page<RecheckApply> getRecheckList(String userName, String status,
                                         Integer page, Integer pageSize);

    void applyRecheck(RecheckDTO recheckDTO);

    void approveRecheck(ApproveDTO approveDTO);
}
