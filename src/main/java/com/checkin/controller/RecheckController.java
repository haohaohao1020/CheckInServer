package com.checkin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.dto.ApproveDTO;
import com.checkin.dto.RecheckDTO;
import com.checkin.entity.RecheckApply;
import com.checkin.service.RecheckService;
import com.checkin.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@Api(tags = "补卡接口")
@RestController
@RequestMapping("/recheck")
public class RecheckController {

    @Resource
    private RecheckService recheckService;

    @ApiOperation("获取补卡列表")
    @GetMapping("/list")
    public Result<PageVO<RecheckApply>> getRecheckList(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        log.info("获取补卡列表: userId={}, userName={}", UserContext.getUserId(), userName);

        Page<RecheckApply> pageResult = recheckService.getRecheckList(
                userName, status, page, pageSize
        );

        PageVO<RecheckApply> vo = new PageVO<>();
        vo.setList(pageResult.getRecords());
        vo.setTotal(pageResult.getTotal());
        vo.setPage(page);
        vo.setPageSize(pageSize);

        return Result.success(vo);
    }

    @ApiOperation("申请补卡")
    @PostMapping("/apply")
    public Result<Void> applyRecheck(@Validated @RequestBody RecheckDTO recheckDTO) {
        log.info("申请补卡: userId={}", UserContext.getUserId());
        recheckService.applyRecheck(recheckDTO);
        return Result.successMessage("申请成功");
    }

    @ApiOperation("审批补卡")
    @PostMapping("/approve")
    public Result<Void> approveRecheck(@Validated @RequestBody ApproveDTO approveDTO) {
        log.info("审批补卡: userId={}, applyId={}", UserContext.getUserId(), approveDTO.getId());
        recheckService.approveRecheck(approveDTO);
        return Result.successMessage("审批成功");
    }
}
