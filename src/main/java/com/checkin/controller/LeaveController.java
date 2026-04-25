package com.checkin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.LeaveDTO;
import com.checkin.entity.LeaveApply;
import com.checkin.service.LeaveService;
import com.checkin.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@Api(tags = "请假接口")
@RestController
@RequestMapping("/leave")
public class LeaveController {

    @Resource
    private LeaveService leaveService;

    @ApiOperation("获取请假列表")
    @GetMapping("/list")
    public Result<PageVO<LeaveApply>> getLeaveList(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        log.info("获取请假列表: userId={}, userName={}", UserContext.getUserId(), userName);

        Page<LeaveApply> pageResult = leaveService.getLeaveList(
                userName, status, type, page, pageSize
        );

        PageVO<LeaveApply> vo = new PageVO<>();
        vo.setList(pageResult.getRecords());
        vo.setTotal(pageResult.getTotal());
        vo.setPage(page);
        vo.setPageSize(pageSize);

        return Result.success(vo);
    }

    @ApiOperation("申请请假")
    @PostMapping("/apply")
    public Result<Void> applyLeave(@Validated @RequestBody LeaveDTO leaveDTO) {
        log.info("申请请假: userId={}", UserContext.getUserId());
        leaveService.applyLeave(leaveDTO);
        return Result.successMessage("申请成功");
    }

    @ApiOperation("审批请假")
    @PostMapping("/approve")
    public Result<Void> approveLeave(@Validated @RequestBody ApproveDTO approveDTO) {
        log.info("审批请假: userId={}, applyId={}", UserContext.getUserId(), approveDTO.getId());
        leaveService.approveLeave(approveDTO);
        return Result.successMessage("审批成功");
    }
}
