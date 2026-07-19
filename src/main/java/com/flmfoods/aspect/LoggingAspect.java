package com.flmfoods.aspect;



import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.flmfoods.dto.ItemResponseDTO;

@Aspect
@Component
public class LoggingAspect {

	private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
	
	@Before("execution(* com.flmfoods.controller.ItemController.*(..))")
	public void logBefore(JoinPoint joinPoint) {
		
		log.info("Entering into the method: {}", joinPoint.getSignature().getName());
	}
	
	@After("execution(* com.flmfoods.controller.ItemController.*(..))")
	public void logAfter(JoinPoint joinPoint) {
		
		log.info("returning from the method: {}", joinPoint.getSignature().getName());
	}
	
	@AfterThrowing(
			pointcut = "execution(* com.flmfoods.serviceimpl.*.*(..))",
			throwing = "ex"
			)
	public void handleException(Exception ex) {
		
		log.error("Encountered exception: {}", ex.getMessage());
		
	}

	@Around("execution(* com.flmfoods.serviceimpl.ItemServiceImpl.getItemById(..))")
	public ItemResponseDTO logAroundMethod(ProceedingJoinPoint pjp) throws Throwable {
		
		log.info("Entering into a method");
		
		Object result = pjp.proceed();
		
		log.info("Returning from method");
		
		return (ItemResponseDTO)result;
	}
	
}
