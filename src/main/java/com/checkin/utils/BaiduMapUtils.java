package com.checkin.utils;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class BaiduMapUtils {

    @Value("${baidu.map.ak}")
    private String ak;

    @Value("${baidu.map.allowed-distance:500}")
    private Integer allowedDistance;

    private static final String GEOCODER_API = "https://api.map.baidu.com/reverse_geocoding/v3/";
    private static final String DISTANCE_API = "https://api.map.baidu.com/routematrix/v2/driving";

    public String getAddress(BigDecimal lng, BigDecimal lat) {
        try {
            String url = GEOCODER_API + "?ak=" + ak
                    + "&output=json"
                    + "&coordtype=wgs84ll"
                    + "&location=" + lat + "," + lng;

            String response = HttpUtil.get(url);
            JSONObject result = JSON.parseObject(response);

            if (result.getIntValue("status") == 0) {
                JSONObject resultObj = result.getJSONObject("result");
                return resultObj.getString("formatted_address");
            }
            log.error("百度地图地址解析失败: {}", result.getString("message"));
        } catch (Exception e) {
            log.error("调用百度地图API异常", e);
        }
        return "未知位置";
    }

    public double calculateDistance(BigDecimal lng1, BigDecimal lat1, BigDecimal lng2, BigDecimal lat2) {
        try {
            double radLat1 = Math.toRadians(lat1.doubleValue());
            double radLat2 = Math.toRadians(lat2.doubleValue());
            double a = radLat1 - radLat2;
            double b = Math.toRadians(lng1.doubleValue() - lng2.doubleValue());
            double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2)
                    + Math.cos(radLat1) * Math.cos(radLat2)
                    * Math.pow(Math.sin(b / 2), 2)));
            s = s * 6378137.0;
            s = Math.round(s * 10000d) / 10000d;
            return s;
        } catch (Exception e) {
            log.error("计算距离异常", e);
            return -1;
        }
    }

    public boolean isWithinAllowedRange(BigDecimal userLng, BigDecimal userLat,
                                          BigDecimal centerLng, BigDecimal centerLat) {
        double distance = calculateDistance(userLng, userLat, centerLng, centerLat);
        return distance >= 0 && distance <= allowedDistance;
    }

    public boolean isWithinAllowedRange(BigDecimal userLng, BigDecimal userLat,
                                          BigDecimal centerLng, BigDecimal centerLat, int range) {
        double distance = calculateDistance(userLng, userLat, centerLng, centerLat);
        return distance >= 0 && distance <= range;
    }
}
