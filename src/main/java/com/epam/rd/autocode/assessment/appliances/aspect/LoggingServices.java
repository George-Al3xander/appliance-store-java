package com.epam.rd.autocode.assessment.appliances.aspect;


import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingServices {
    @Pointcut("execution(public * com.epam.rd.autocode.assessment.appliances.service..*(..))")
    private void serviceLayer() {

    }

    @Around("serviceLayer()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();

        log.debug("→ Enter {} args={}", methodName, Arrays.toString(args));
        try {
            Object result = joinPoint.proceed();
            log.debug("← Exit {} result={}", methodName, result);
            return result;
        } catch (Throwable ex) {
            log.error("✖ Exception in {}: {}", methodName, ex.getMessage(), ex);
            throw ex;
        }
    }
}
