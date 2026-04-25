package com.checkin.aspect;

import com.checkin.annotation.NoDuplicateSubmit;
import com.checkin.common.Constants;
import com.checkin.common.UserContext;
import com.checkin.exception.BusinessException;
import com.checkin.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
public class NoDuplicateSubmitAspect {

    @Resource
    private RedisUtils redisUtils;

    @Around("@annotation(com.checkin.annotation.NoDuplicateSubmit)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        Long userId = UserContext.getUserId();
        String uri = request.getRequestURI();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        NoDuplicateSubmit annotation = method.getAnnotation(NoDuplicateSubmit.class);
        int expireTime = annotation.expireTime();

        String key = Constants.REDIS_KEY_DUPLICATE_SUBMIT + userId + ":" + uri;

        Boolean success = redisUtils.setIfAbsent(key, System.currentTimeMillis(), expireTime, TimeUnit.SECONDS);
        if (!success) {
            log.warn("重复提交检测: userId={}, uri={}", userId, uri);
            throw new BusinessException("请勿重复提交");
        }

        try {
            return joinPoint.proceed();
        } finally {
            redisUtils.delete(key);
        }
    }
}
