package tn.esprit.autoloc.autolocapi.config;

import java.util.Arrays;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    private static final String SERVICE_METHODS = "execution(* tn.esprit.autoloc.autolocapi.service..*(..))";

    @Before(SERVICE_METHODS)
    public void logBefore(JoinPoint joinPoint) {
        log.info("[AOP] Debut de {} avec arguments {}",
                joinPoint.getSignature().getName(), Arrays.toString(joinPoint.getArgs()));
    }

    @After(SERVICE_METHODS)
    public void logAfter(JoinPoint joinPoint) {
        log.info("[AOP] Fin de {}", joinPoint.getSignature().getName());
    }

    @AfterReturning(pointcut = SERVICE_METHODS, returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("[AOP] Retour de {} : {}", joinPoint.getSignature().getName(), result);
    }
}

