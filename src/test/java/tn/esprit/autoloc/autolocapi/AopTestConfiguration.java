package tn.esprit.autoloc.autolocapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import tn.esprit.autoloc.autolocapi.config.ExceptionHandlingAspect;
import tn.esprit.autoloc.autolocapi.config.LoggingAspect;
import tn.esprit.autoloc.autolocapi.config.PerformanceAspect;
import tn.esprit.autoloc.autolocapi.service.AopTestSubject;

@Configuration
@EnableAspectJAutoProxy
@Import({LoggingAspect.class, PerformanceAspect.class, ExceptionHandlingAspect.class})
public class AopTestConfiguration {
    @Bean
    AopTestSubject aopTestSubject() {
        return new AopTestSubject();
    }
}
