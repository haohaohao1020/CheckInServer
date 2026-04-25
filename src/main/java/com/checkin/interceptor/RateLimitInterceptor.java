package com.checkin.interceptor;

import com.checkin.common.Constants;
import com.checkin.exception.BusinessException;
import com.checkin.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Resource
    private RedisUtils redisUtils;

    private static final int RATE_LIMIT_COUNT = 60;
    private static final int RATE_LIMIT_WINDOW = 60;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String ip = getClientIp(request);
        String uri = request.getRequestURI();
        String key = Constants.REDIS_KEY_RATE_LIMIT + ip + ":" + uri;

        Object countObj = redisUtils.get(key);
        long count = 0;
        if (countObj != null) {
            count = Long.parseLong(countObj.toString());
        }

        if (count >= RATE_LIMIT_COUNT) {
            log.warn("请求频率超限: ip={}, uri={}, count={}", ip, uri, count);
            throw new BusinessException(429, "请求频率过高，请稍后再试");
        }

        if (count == 0) {
            redisUtils.set(key, 1L, RATE_LIMIT_WINDOW, TimeUnit.SECONDS);
        } else {
            redisUtils.increment(key, 1L);
        }

        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip.split(",")[0].trim();
    }
}
