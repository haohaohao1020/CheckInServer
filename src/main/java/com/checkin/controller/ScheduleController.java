package com.checkin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.dto.ScheduleDTO;
import com.checkin.entity.UserSchedule;
import com.checkin.service.ScheduleService;
import com.checkin.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@Api(tags = "排班接口")
@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    @Resource
    private ScheduleService scheduleService;

    @ApiOperation("获取排班列表")
    @GetMapping("/list")
    public Result<PageVO<UserSchedule>> getScheduleList(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        log.info("获取排班列表: userId={}, userName={}", UserContext.getUserId(), userName);

        Page<UserSchedule> pageResult = scheduleService.getScheduleList(
                userName, department, page, pageSize
        );

        PageVO<UserSchedule> vo = new PageVO<>();
        vo.setList(pageResult.getRecords());
        vo.setTotal(pageResult.getTotal());
        vo.setPage(page);
        vo.setPageSize(pageSize);

        return Result.success(vo);
    }

    @ApiOperation("添加排班")
    @PostMapping("/add")
    public Result<Void> addSchedule(@Validated @RequestBody ScheduleDTO scheduleDTO) {
        log.info("添加排班: userId={}, targetUserId={}", UserContext.getUserId(), scheduleDTO.getUserId());
        scheduleService.addSchedule(scheduleDTO);
        return Result.successMessage("添加成功");
    }
}
