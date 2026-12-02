package com.epam.workload.service.impl;

import com.epam.workload.domain.MonthlySummary;
import com.epam.workload.domain.TrainerWorkload;
import com.epam.workload.domain.WorkloadChange;
import com.epam.workload.exception.InvalidWorkloadChangeException;
import com.epam.workload.exception.TrainerWorkloadNotFoundException;
import com.epam.workload.service.TrainerWorkloadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.YearMonth;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class TrainerWorkloadServiceImpl implements TrainerWorkloadService {
    private static final Logger LOG = LoggerFactory.getLogger(TrainerWorkloadServiceImpl.class);
    private final Map<String, TrainerWorkload> trainers = new ConcurrentHashMap<>();

    @Override
    public void updateWorkload(WorkloadChange change) {
        YearMonth month = YearMonth.from(change.trainingDate());
        trainers.compute(change.trainerUsername(), (username, trainer) -> {
            Duration previous = trainer == null ? Duration.ZERO : trainer.duration(month);
            if (change.action() == WorkloadChange.Action.DELETE
                    && (trainer == null || previous.compareTo(change.trainingDuration()) < 0)) {
                throw new InvalidWorkloadChangeException();
            }
            Duration updated = change.action() == WorkloadChange.Action.ADD
                    ? previous.plus(change.trainingDuration()) : previous.minus(change.trainingDuration());
            if (trainer == null) {
                trainer = new TrainerWorkload(username, change.trainerFirstName(),
                        change.trainerLastName(), change.active());
            }
            trainer.updateProfile(change.trainerFirstName(), change.trainerLastName(), change.active());
            trainer.setDuration(month, updated);
            return trainer;
        });
        LOG.info("Applied workload action={} period={} duration={}", change.action(), month, change.trainingDuration());
    }

    @Override
    public MonthlySummary getMonthlyWorkload(String username, int year, int month) {
        YearMonth period = YearMonth.of(year, month);
        AtomicReference<MonthlySummary> result = new AtomicReference<>();
        trainers.computeIfPresent(username, (key, trainer) -> {
            result.set(new MonthlySummary(trainer.username(), trainer.firstName(), trainer.lastName(),
                    trainer.active(), period, trainer.duration(period)));
            return trainer;
        });
        MonthlySummary summary = result.get();
        if (summary == null) {
            throw new TrainerWorkloadNotFoundException(username);
        }
        LOG.info("Returning monthly workload period={}", period);
        return summary;
    }
}
