package tn.esprit.autoloc.autolocapi.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExceptionHandlingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlingAspect.class);
    private static final String SERVICE_METHODS = "execution(* tn.esprit.autoloc.autolocapi.service..*(..))";

    @AfterThrowing(pointcut = SERVICE_METHODS, throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        log.error("[AOP] Exception dans {} : {}",
                joinPoint.getSignature().getName(), exception.getMessage(), exception);
    }
}
