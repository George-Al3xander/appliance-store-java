package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class SecurityLoggingAspect {

    @Around("execution(* org.springframework.security.authentication.AuthenticationManager.authenticate(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {

        try {
            Object result = joinPoint.proceed();

            log.info("Security event: Authentication success");

            return result;

        } catch (Throwable ex) {
            log.warn("Security event: Authentication failure: {}", ex.getMessage());

            throw ex;
        }
    }
}