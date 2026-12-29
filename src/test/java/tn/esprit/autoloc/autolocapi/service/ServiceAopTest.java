package tn.esprit.autoloc.autolocapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(tn.esprit.autoloc.autolocapi.AopTestConfiguration.class)
class ServiceAopTest {

    @Autowired
    private AopTestSubject service;

    @Test
    void advicesAreTriggeredForSuccessSlowCallAndException() throws InterruptedException {
        assertEquals("ok-client-1", service.success("client-1"));
        assertEquals("slow", service.slow());
        IllegalStateException exception = assertThrows(IllegalStateException.class, service::fail);
        assertEquals("test exception", exception.getMessage());
    }
}



