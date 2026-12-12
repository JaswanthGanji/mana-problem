
package com.manaproblem.backend.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ServiceRequestSlaScheduler {

    private final ServiceRequestSlaService slaService;

    public ServiceRequestSlaScheduler(
            ServiceRequestSlaService slaService) {
        this.slaService = slaService;
    }

    @Scheduled(fixedDelay = 60000)
    public void checkOverdueRequests() {
        slaService.processOverdueRequests();
        slaService.processEscalations();
    }
}
