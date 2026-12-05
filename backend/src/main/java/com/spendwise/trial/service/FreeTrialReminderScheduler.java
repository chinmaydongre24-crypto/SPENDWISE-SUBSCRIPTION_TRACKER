package com.spendwise.trial.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FreeTrialReminderScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(FreeTrialReminderScheduler.class);

    private final FreeTrialService freeTrialService;

    public FreeTrialReminderScheduler(FreeTrialService freeTrialService) {
        this.freeTrialService = freeTrialService;
    }

    @Scheduled(fixedDelayString = "${spendwise.trials.reminder-poll-ms:3600000}")
    public void dispatchDueReminders() {
        int dispatched = freeTrialService.dispatchDueReminders();
        if (dispatched > 0) {
            LOGGER.info("Created {} free-trial expiration notifications.", dispatched);
        }
    }
}
