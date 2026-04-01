package com.music.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.music.annotation.Log;
import com.music.entity.OperationLog;
import com.music.mapper.OperationLogMapper;
import com.music.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Aspect
@Component
public class OperationLogAspect {
    
    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);
    
    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;
    
    public OperationLogAspect(OperationLogMapper operationLogMapper, ObjectMapper objectMapper) {
        this.operationLogMapper = operationLogMapper;
        this.objectMapper = objectMapper;
    }
    
    @Around("@annotation(com.music.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = point.proceed();
        long endTime = System.currentTimeMillis();
        
        try {
            saveLog(point, endTime - startTime);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
        
        return result;
    }
    
    private void saveLog(ProceedingJoinPoint point, long time) throws Exception {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);
        
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(UserContext.getUserId());
        operationLog.setUsername(UserContext.getUsername());
        operationLog.setModule(logAnnotation.module());
        operationLog.setAction(logAnnotation.action());
        operationLog.setMethod(point.getTarget().getClass().getName() + "." + method.getName());
        
        Object[] args = point.getArgs();
        if (args != null && args.length > 0) {
            String params = objectMapper.writeValueAsString(args);
            operationLog.setParams(params.length() > 2000 ? params.substring(0, 2000) : params);
        }
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setIp(getIpAddress(request));
        }
        
        operationLogMapper.insert(operationLog);
        
        log.info("[{}] {} - {} ({}ms)", operationLog.getUsername(), 
                operationLog.getModule(), operationLog.getAction(), time);
    }
    
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
