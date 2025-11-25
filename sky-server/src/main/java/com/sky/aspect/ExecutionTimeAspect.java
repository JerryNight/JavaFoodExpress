package com.sky.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * ClassName: ExecutionTimeAspect
 * Description:
 *
 * @Author lyt
 * @Create 2025/11/24 11:08
 * @Version 1.0
 */
@Aspect
@Component
@Slf4j
public class ExecutionTimeAspect {

    // 定义切点
    @Pointcut("@annotation(com.sky.annotation.ExecutionTime)")
    public void executionTimePointcut(){}

    // 定义环绕通知
    @Around("executionTimePointcut()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        // 执行目标方法（被代理的方法）
        Object result = joinPoint.proceed();
        // 记录结束时间
        long endTime = System.currentTimeMillis();
        // 计算耗时
        long duration = endTime - startTime;

        // 记录日志
        log.info("方法{} 执行耗时：{} ms", joinPoint.getSignature(), duration);

        // 返回原方法的返回值
        return result;
    }
}
