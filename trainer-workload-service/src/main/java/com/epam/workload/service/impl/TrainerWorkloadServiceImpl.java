package com.epam.workload.service.impl;

import com.epam.workload.domain.MonthlySummary;
import com.epam.workload.domain.TrainerSummary;
import com.epam.workload.domain.WorkloadChange;
import com.epam.workload.exception.InvalidWorkloadChangeException;
import com.epam.workload.exception.TrainerWorkloadNotFoundException;
import com.epam.workload.repository.TrainerSummaryRepository;
import com.epam.workload.service.TrainerWorkloadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.YearMonth;

@Service
public class TrainerWorkloadServiceImpl implements TrainerWorkloadService {
    private static final Logger LOG = LoggerFactory.getLogger(TrainerWorkloadServiceImpl.class);
    private final TrainerSummaryRepository repository;

    public TrainerWorkloadServiceImpl(TrainerSummaryRepository repository) {
        this.repository = repository;
    }

    @Override
    public void updateWorkload(WorkloadChange change) {
        YearMonth month = YearMonth.from(change.trainingDate());
        LOG.debug("Searching trainer summary document: action={} period={}", change.action(), month);
        TrainerSummary trainer = repository.findByUsername(change.trainerUsername())
                .orElseGet(() -> {
                    LOG.debug("Trainer summary document not found, creating a new one: period={}", month);
                    return new TrainerSummary(change.trainerUsername(), change.trainerFirstName(),
                            change.trainerLastName(), change.active());
                });
        long delta = change.trainingDuration().getSeconds();
        long previous = trainer.getDurationSeconds(month);
        long updated = change.action() == WorkloadChange.Action.ADD ? previous + delta : previous - delta;
        if (updated < 0) {
            LOG.warn("Rejected workload change: action={} period={} requestedSeconds={} recordedSeconds={}",
                    change.action(), month, delta, previous);
            throw new InvalidWorkloadChangeException();
        }
        trainer.updateProfile(change.trainerFirstName(), change.trainerLastName(), change.active());
        trainer.setDurationSeconds(month, updated);
        LOG.debug("Saving trainer summary document: period={} previousSeconds={} updatedSeconds={}",
                month, previous, updated);
        repository.save(trainer);
        LOG.debug("Trainer summary document saved: period={}", month);
    }

    @Override
    public MonthlySummary getMonthlyWorkload(String username, int year, int month) {
        YearMonth period = YearMonth.of(year, month);
        LOG.debug("Searching trainer summary document for monthly workload: period={}", period);
        TrainerSummary trainer = repository.findByUsername(username)
                .orElseThrow(() -> {
                    LOG.warn("Trainer summary document not found: period={}", period);
                    return new TrainerWorkloadNotFoundException(username);
                });
        LOG.debug("Monthly workload found: period={}", period);
        return new MonthlySummary(trainer.getUsername(), trainer.getFirstName(), trainer.getLastName(),
                trainer.isStatus(), period, Duration.ofSeconds(trainer.getDurationSeconds(period)));
    }
}
