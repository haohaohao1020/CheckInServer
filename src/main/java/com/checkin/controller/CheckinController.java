package com.checkin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.dto.CheckinDTO;
import com.checkin.entity.CheckinRecord;
import com.checkin.service.CheckinService;
import com.checkin.vo.CheckinResultVO;
import com.checkin.vo.PageVO;
import com.checkin.vo.TodayCheckinVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;

@Slf4j
@Api(tags = "打卡接口")
@RestController
@RequestMapping("/checkin")
public class CheckinController {

    @Resource
    private CheckinService checkinService;

    @ApiOperation("获取今日打卡状态")
    @GetMapping("/today")
    public Result<TodayCheckinVO> getTodayCheckin() {
        log.info("获取今日打卡状态: userId={}", UserContext.getUserId());
        TodayCheckinVO vo = checkinService.getTodayCheckin();
        return Result.success(vo);
    }

    @ApiOperation("打卡")
    @PostMapping("/do")
    public Result<CheckinResultVO> doCheckin(@Validated @RequestBody CheckinDTO checkinDTO) {
        log.info("打卡请求: userId={}, type={}", UserContext.getUserId(), checkinDTO.getType());
        CheckinResultVO result = checkinService.doCheckin(checkinDTO);
        return Result.success(result.getMessage(), result);
    }

    @ApiOperation("获取打卡记录列表")
    @GetMapping("/list")
    public Result<PageVO<CheckinRecord>> getCheckinList(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        log.info("获取打卡记录列表: userId={}, userName={}", userId, userName);

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

        Page<CheckinRecord> pageResult = checkinService.getCheckinList(
                userId, userName, department, start, end, page, pageSize
        );

        PageVO<CheckinRecord> vo = new PageVO<>();
        vo.setList(pageResult.getRecords());
        vo.setTotal(pageResult.getTotal());
        vo.setPage(page);
        vo.setPageSize(pageSize);

        return Result.success(vo);
    }
}
