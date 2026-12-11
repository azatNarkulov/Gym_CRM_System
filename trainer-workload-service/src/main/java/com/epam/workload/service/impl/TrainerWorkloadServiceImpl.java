package com.epam.workload.service.impl;

import com.epam.workload.domain.MonthSummary;
import com.epam.workload.domain.MonthlySummary;
import com.epam.workload.domain.TrainerSummary;
import com.epam.workload.domain.WorkloadChange;
import com.epam.workload.domain.YearSummary;
import com.epam.workload.exception.InvalidWorkloadChangeException;
import com.epam.workload.exception.TrainerWorkloadNotFoundException;
import com.epam.workload.repository.TrainerSummaryRepository;
import com.epam.workload.service.TrainerWorkloadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.YearMonth;
import java.util.Optional;

@Service
public class TrainerWorkloadServiceImpl implements TrainerWorkloadService {
    private static final Logger LOG = LoggerFactory.getLogger(TrainerWorkloadServiceImpl.class);
    private final TrainerSummaryRepository repository;

    public TrainerWorkloadServiceImpl(TrainerSummaryRepository repository) {
        this.repository = repository;
    }

    @Override
    public void updateWorkload(WorkloadChange change) {
        String username = change.trainerUsername();
        YearMonth month = YearMonth.from(change.trainingDate());
        LOG.debug("Searching trainer summary document: username={} action={} period={}",
                username, change.action(), month);
        TrainerSummary trainer = repository.findByUsername(username)
                .orElseGet(() -> {
                    LOG.debug("Trainer summary document not found, creating a new one: username={} period={}",
                            username, month);
                    return createTrainer(change);
                });
        long deltaSeconds = change.trainingDuration().getSeconds();
        long previousDurationSeconds = findDurationSeconds(trainer, month);
        long updatedDurationSeconds = change.action() == WorkloadChange.Action.ADD
                ? previousDurationSeconds + deltaSeconds
                : previousDurationSeconds - deltaSeconds;
        if (updatedDurationSeconds < 0) {
            LOG.error("Rejected workload change: username={} action={} period={} requestedSeconds={} recordedSeconds={}",
                    username, change.action(), month, deltaSeconds, previousDurationSeconds);
            throw new InvalidWorkloadChangeException();
        }
        trainer.setFirstName(change.trainerFirstName());
        trainer.setLastName(change.trainerLastName());
        trainer.setActive(change.active());
        updateDurationSeconds(trainer, month, updatedDurationSeconds);
        LOG.debug("Saving trainer summary document: username={} period={} previousDurationSeconds={} updatedDurationSeconds={}",
                username, month, previousDurationSeconds, updatedDurationSeconds);
        repository.save(trainer);
        LOG.info("Trainer summary document saved: username={} action={} period={} updatedDurationSeconds={}",
                username, change.action(), month, updatedDurationSeconds);
    }

    @Override
    public MonthlySummary getMonthlyWorkload(String username, int year, int month) {
        YearMonth period = YearMonth.of(year, month);
        LOG.debug("Searching trainer summary document for monthly workload: username={} period={}", username, period);
        TrainerSummary trainer = repository.findByUsername(username)
                .orElseThrow(() -> {
                    LOG.error("Trainer summary document not found: username={} period={}", username, period);
                    return new TrainerWorkloadNotFoundException(username);
                });
        LOG.debug("Monthly workload found: username={} period={}", username, period);
        return new MonthlySummary(trainer.getUsername(), trainer.getFirstName(), trainer.getLastName(),
                trainer.isActive(), period, Duration.ofSeconds(findDurationSeconds(trainer, period)));
    }

    private TrainerSummary createTrainer(WorkloadChange change) {
        TrainerSummary trainer = new TrainerSummary();
        trainer.setUsername(change.trainerUsername());
        return trainer;
    }

    private long findDurationSeconds(TrainerSummary trainer, YearMonth period) {
        return findYear(trainer, period)
                .flatMap(year -> findMonth(year, period))
                .map(MonthSummary::getTrainingsSummaryDuration)
                .orElse(0L);
    }

    private void updateDurationSeconds(TrainerSummary trainer, YearMonth period, long durationSeconds) {
        YearSummary year = findYear(trainer, period).orElseGet(() -> addYear(trainer, period));
        MonthSummary month = findMonth(year, period).orElseGet(() -> addMonth(year, period));
        month.setTrainingsSummaryDuration(durationSeconds);
    }

    private Optional<YearSummary> findYear(TrainerSummary trainer, YearMonth period) {
        return trainer.getYears().stream()
                .filter(year -> year.getYear() == period.getYear())
                .findFirst();
    }

    private Optional<MonthSummary> findMonth(YearSummary year, YearMonth period) {
        return year.getMonths().stream()
                .filter(month -> month.getMonth() == period.getMonthValue())
                .findFirst();
    }

    private YearSummary addYear(TrainerSummary trainer, YearMonth period) {
        YearSummary year = new YearSummary();
        year.setYear(period.getYear());
        trainer.getYears().add(year);
        return year;
    }

    private MonthSummary addMonth(YearSummary year, YearMonth period) {
        MonthSummary month = new MonthSummary();
        month.setMonth(period.getMonthValue());
        year.getMonths().add(month);
        return month;
    }
}
