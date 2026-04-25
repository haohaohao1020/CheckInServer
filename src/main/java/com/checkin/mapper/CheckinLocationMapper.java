package com.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.checkin.entity.CheckinLocation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CheckinLocationMapper extends BaseMapper<CheckinLocation> {
}
