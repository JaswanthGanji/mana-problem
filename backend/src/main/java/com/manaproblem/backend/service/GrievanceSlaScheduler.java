package com.manaproblem.backend.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class GrievanceSlaScheduler {

    private final GrievanceSlaService slaService;

    public GrievanceSlaScheduler(GrievanceSlaService slaService) {
        this.slaService = slaService;
    }

    @Scheduled(fixedRate = 60000)
    public void checkOverdueGrievances() {

        slaService.getOverdueSla();

        slaService.processEscalations();
    }
}