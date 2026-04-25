package com.checkin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.checkin.common.Constants;
import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.entity.CheckinRecord;
import com.checkin.mapper.CheckinRecordMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Api(tags = "导出接口")
@RestController
@RequestMapping("/export")
public class ExportController {

    @Resource
    private CheckinRecordMapper checkinRecordMapper;

    @ApiOperation("导出打卡记录")
    @GetMapping("/checkin")
    public Result<List<CheckinRecord>> exportCheckin(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        log.info("导出打卡记录: userId={}", UserContext.getUserId());

        LambdaQueryWrapper<CheckinRecord> wrapper = new LambdaQueryWrapper<>();

        String currentRole = UserContext.getRole();
        Long currentUserId = UserContext.getUserId();

        if (!Constants.ROLE_ADMIN.equals(currentRole)) {
            wrapper.eq(CheckinRecord::getUserId, currentUserId);
        }

        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(CheckinRecord::getCheckinDate, LocalDate.parse(startDate));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(CheckinRecord::getCheckinDate, LocalDate.parse(endDate));
        }

        wrapper.orderByDesc(CheckinRecord::getCheckinDate);

        List<CheckinRecord> records = checkinRecordMapper.selectList(wrapper);

        return Result.success(records);
    }
}
