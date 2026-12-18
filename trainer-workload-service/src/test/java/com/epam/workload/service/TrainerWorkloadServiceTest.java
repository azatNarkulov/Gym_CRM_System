package com.epam.workload.service;

import com.epam.workload.domain.MonthSummary;
import com.epam.workload.domain.MonthlySummary;
import com.epam.workload.domain.TrainerSummary;
import com.epam.workload.domain.WorkloadChange;
import com.epam.workload.domain.YearSummary;
import com.epam.workload.exception.InvalidWorkloadChangeException;
import com.epam.workload.exception.TrainerWorkloadNotFoundException;
import com.epam.workload.repository.TrainerSummaryRepository;
import com.epam.workload.service.impl.TrainerWorkloadServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadServiceTest {
    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    @Mock
    private TrainerSummaryRepository repository;

    @InjectMocks
    private TrainerWorkloadServiceImpl service;

    @Test
    void createsNewTrainerWhenNoneExists() {
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.empty());

        service.updateWorkload(change(WorkloadChange.Action.ADD, Duration.ofMinutes(90)));

        TrainerSummary saved = savedTrainer();
        assertEquals("trainer.username", saved.getUsername());
        assertEquals("First", saved.getFirstName());
        assertEquals("Last", saved.getLastName());
        assertTrue(saved.isActive());
        assertEquals(5400, durationOf(saved, NOVEMBER));
    }

    @Test
    void addsDurationToExistingMonth() {
        TrainerSummary existing = trainerWith(NOVEMBER, 3600);
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.of(existing));

        service.updateWorkload(change(WorkloadChange.Action.ADD, Duration.ofMinutes(30)));

        assertEquals(5400, durationOf(savedTrainer(), NOVEMBER));
    }

    @Test
    void addsNewMonthAndKeepsOtherMonths() {
        TrainerSummary existing = trainerWith(YearMonth.of(2025, 12), 7200);
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.of(existing));

        service.updateWorkload(change(WorkloadChange.Action.ADD, Duration.ofHours(1)));

        TrainerSummary saved = savedTrainer();
        assertEquals(3600, durationOf(saved, NOVEMBER));
        assertEquals(7200, durationOf(saved, YearMonth.of(2025, 12)));
        assertEquals(2, saved.getYears().size());
    }

    @Test
    void subtractsDurationOnDelete() {
        TrainerSummary existing = trainerWith(NOVEMBER, 5400);
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.of(existing));

        service.updateWorkload(change(WorkloadChange.Action.DELETE, Duration.ofHours(1)));

        assertEquals(1800, durationOf(savedTrainer(), NOVEMBER));
    }

    @Test
    void keepsSecondsOfShortTrainings() {
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.empty());

        service.updateWorkload(change(WorkloadChange.Action.ADD, Duration.ofSeconds(45)));

        assertEquals(45, durationOf(savedTrainer(), NOVEMBER));
    }

    @Test
    void updatesTrainerProfileFromEvent() {
        TrainerSummary existing = trainerWith(NOVEMBER, 3600);
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.of(existing));
        WorkloadChange renamed = new WorkloadChange("trainer.username", "NewFirst", "NewLast", false,
                LocalDate.of(2026, 11, 20), Duration.ofHours(1), WorkloadChange.Action.ADD);

        service.updateWorkload(renamed);

        TrainerSummary saved = savedTrainer();
        assertEquals("NewFirst", saved.getFirstName());
        assertEquals("NewLast", saved.getLastName());
        assertFalse(saved.isActive());
    }

    @Test
    void rejectsDeleteBiggerThanRecordedWithoutSaving() {
        TrainerSummary existing = trainerWith(NOVEMBER, 3600);
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.of(existing));

        assertThrows(InvalidWorkloadChangeException.class,
                () -> service.updateWorkload(change(WorkloadChange.Action.DELETE, Duration.ofHours(2))));

        verify(repository, never()).save(any());
        assertEquals(3600, durationOf(existing, NOVEMBER));
    }

    @Test
    void rejectsDeleteForUnknownTrainerWithoutSaving() {
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.empty());

        assertThrows(InvalidWorkloadChangeException.class,
                () -> service.updateWorkload(change(WorkloadChange.Action.DELETE, Duration.ofHours(1))));

        verify(repository, never()).save(any());
    }

    @Test
    void returnsMonthlyWorkload() {
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.of(trainerWith(NOVEMBER, 5400)));

        MonthlySummary summary = service.getMonthlyWorkload("trainer.username", 2026, 11);

        assertEquals("trainer.username", summary.username());
        assertEquals(Duration.ofMinutes(90), summary.duration());
        assertEquals(NOVEMBER, summary.month());
    }

    @Test
    void returnsZeroForMonthWithoutTrainings() {
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.of(trainerWith(NOVEMBER, 5400)));

        assertEquals(Duration.ZERO, service.getMonthlyWorkload("trainer.username", 2026, 12).duration());
    }

    @Test
    void rejectsMonthlyWorkloadForUnknownTrainer() {
        when(repository.findByUsername("trainer.username")).thenReturn(Optional.empty());

        assertThrows(TrainerWorkloadNotFoundException.class,
                () -> service.getMonthlyWorkload("trainer.username", 2026, 11));
    }

    private TrainerSummary savedTrainer() {
        ArgumentCaptor<TrainerSummary> captor = ArgumentCaptor.forClass(TrainerSummary.class);
        verify(repository).save(captor.capture());
        return captor.getValue();
    }

    private TrainerSummary trainerWith(YearMonth period, long seconds) {
        TrainerSummary trainer = new TrainerSummary();
        trainer.setUsername("trainer.username");
        trainer.setFirstName("First");
        trainer.setLastName("Last");
        trainer.setActive(true);
        MonthSummary month = new MonthSummary();
        month.setMonth(period.getMonthValue());
        month.setTrainingsSummaryDuration(seconds);
        YearSummary year = new YearSummary();
        year.setYear(period.getYear());
        year.getMonths().add(month);
        trainer.getYears().add(year);
        return trainer;
    }

    private long durationOf(TrainerSummary trainer, YearMonth period) {
        return trainer.getYears().stream()
                .filter(year -> year.getYear() == period.getYear())
                .flatMap(year -> year.getMonths().stream())
                .filter(month -> month.getMonth() == period.getMonthValue())
                .mapToLong(MonthSummary::getTrainingsSummaryDuration)
                .findFirst()
                .orElse(0L);
    }

    private WorkloadChange change(WorkloadChange.Action action, Duration duration) {
        return new WorkloadChange("trainer.username", "First", "Last", true,
                LocalDate.of(2026, 11, 20), duration, action);
    }
}
