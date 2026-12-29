package tn.esprit.autoloc.autolocapi.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);
    private static final String SERVICE_METHODS = "execution(* tn.esprit.autoloc.autolocapi.service..*(..))";

    @Around(SERVICE_METHODS)
    public Object measureDuration(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            String methodName = joinPoint.getSignature().getName();
            if (durationMs > 1000) {
                log.warn("[AOP] {} a dure {} ms (seuil : 1000 ms)", methodName, durationMs);
            } else {
                log.info("[AOP] {} a dure {} ms", methodName, durationMs);
            }
        }
    }
}

