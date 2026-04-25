package com.checkin.controller;

import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.service.StatisticsService;
import com.checkin.vo.StatisticsOverviewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Slf4j
@Api(tags = "统计接口")
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Resource
    private StatisticsService statisticsService;

    @ApiOperation("获取统计概览")
    @GetMapping("/overview")
    public Result<StatisticsOverviewVO> getOverview() {
        log.info("获取统计概览: userId={}", UserContext.getUserId());
        StatisticsOverviewVO vo = statisticsService.getOverview();
        return Result.success(vo);
    }

    @ApiOperation("获取图表数据")
    @GetMapping("/chart")
    public Result<Map<String, Object>> getChartData(
            @RequestParam(defaultValue = "daily") String type) {
        log.info("获取图表数据: userId={}, type={}", UserContext.getUserId(), type);
        Map<String, Object> data = statisticsService.getChartData(type);
        return Result.success(data);
    }
}
