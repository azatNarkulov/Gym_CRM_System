package com.epam.workload.domain;

import org.junit.jupiter.api.Test;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TrainerSummaryTest {
    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    private final TrainerSummary trainer = new TrainerSummary("trainer.username", "First", "Last", true);

    @Test
    void returnsZeroWhenMonthIsUnknown() {
        assertEquals(0, trainer.getDurationSeconds(NOVEMBER));
    }

    @Test
    void storesDurationInYearAndMonthStructure() {
        trainer.setDurationSeconds(NOVEMBER, 5400);

        assertEquals(1, trainer.getYears().size());
        assertEquals(2026, trainer.getYears().getFirst().getYear());
        assertEquals(11, trainer.getYears().getFirst().getMonths().getFirst().getMonth());
        assertEquals(5400, trainer.getYears().getFirst().getMonths().getFirst().getTrainingsSummaryDuration());
    }

    @Test
    void replacesDurationOfExistingMonth() {
        trainer.setDurationSeconds(NOVEMBER, 3600);
        trainer.setDurationSeconds(NOVEMBER, 7200);

        assertEquals(7200, trainer.getDurationSeconds(NOVEMBER));
        assertEquals(1, trainer.getYears().getFirst().getMonths().size());
    }

    @Test
    void keepsMonthsOfTheSameYearAndOtherYearsSeparate() {
        trainer.setDurationSeconds(NOVEMBER, 3600);
        trainer.setDurationSeconds(YearMonth.of(2026, 12), 1800);
        trainer.setDurationSeconds(YearMonth.of(2027, 1), 900);

        assertEquals(2, trainer.getYears().size());
        assertEquals(2, trainer.getYears().getFirst().getMonths().size());
        assertEquals(3600, trainer.getDurationSeconds(NOVEMBER));
        assertEquals(1800, trainer.getDurationSeconds(YearMonth.of(2026, 12)));
        assertEquals(900, trainer.getDurationSeconds(YearMonth.of(2027, 1)));
    }

    @Test
    void updatesProfileFields() {
        trainer.updateProfile("NewFirst", "NewLast", false);

        assertEquals("NewFirst", trainer.getFirstName());
        assertEquals("NewLast", trainer.getLastName());
        assertFalse(trainer.isStatus());
        assertEquals("trainer.username", trainer.getUsername());
    }
}
