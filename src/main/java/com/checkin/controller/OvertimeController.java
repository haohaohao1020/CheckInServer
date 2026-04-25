package com.checkin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.OvertimeDTO;
import com.checkin.entity.OvertimeApply;
import com.checkin.service.OvertimeService;
import com.checkin.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@Api(tags = "加班接口")
@RestController
@RequestMapping("/overtime")
public class OvertimeController {

    @Resource
    private OvertimeService overtimeService;

    @ApiOperation("获取加班列表")
    @GetMapping("/list")
    public Result<PageVO<OvertimeApply>> getOvertimeList(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        log.info("获取加班列表: userId={}, userName={}", UserContext.getUserId(), userName);

        Page<OvertimeApply> pageResult = overtimeService.getOvertimeList(
                userName, status, page, pageSize
        );

        PageVO<OvertimeApply> vo = new PageVO<>();
        vo.setList(pageResult.getRecords());
        vo.setTotal(pageResult.getTotal());
        vo.setPage(page);
        vo.setPageSize(pageSize);

        return Result.success(vo);
    }

    @ApiOperation("申请加班")
    @PostMapping("/apply")
    public Result<Void> applyOvertime(@Validated @RequestBody OvertimeDTO overtimeDTO) {
        log.info("申请加班: userId={}", UserContext.getUserId());
        overtimeService.applyOvertime(overtimeDTO);
        return Result.successMessage("申请成功");
    }

    @ApiOperation("审批加班")
    @PostMapping("/approve")
    public Result<Void> approveOvertime(@Validated @RequestBody ApproveDTO approveDTO) {
        log.info("审批加班: userId={}, applyId={}", UserContext.getUserId(), approveDTO.getId());
        overtimeService.approveOvertime(approveDTO);
        return Result.successMessage("审批成功");
    }
}
