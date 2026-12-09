package com.epam.workload.controller;

import com.epam.workload.domain.MonthlySummary;
import com.epam.workload.dto.response.WorkloadSummaryResponse;
import com.epam.workload.service.TrainerWorkloadService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadControllerTest {

    @Mock
    private TrainerWorkloadService service;

    @InjectMocks
    private TrainerWorkloadController controller;

    @Test
    void returnsMonthlyWorkloadInHours() {
        when(service.getMonthlyWorkload("trainer.username", 2026, 11)).thenReturn(summary(Duration.ofMinutes(90)));

        ResponseEntity<WorkloadSummaryResponse> response = controller.getMonthlyWorkload("trainer.username", 2026, 11);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        WorkloadSummaryResponse body = response.getBody();
        assertEquals("trainer.username", body.trainerUsername());
        assertEquals("First", body.trainerFirstName());
        assertEquals("Last", body.trainerLastName());
        assertTrue(body.trainerStatus());
        assertEquals(2026, body.years().getFirst().year());
        assertEquals(11, body.years().getFirst().months().getFirst().month());
        assertEquals(0, new BigDecimal("1.5")
                .compareTo(body.years().getFirst().months().getFirst().trainingSummaryDurationHours()));
    }

    @Test
    void returnsZeroHoursForMonthWithoutTrainings() {
        when(service.getMonthlyWorkload("trainer.username", 2026, 12)).thenReturn(summary(Duration.ZERO));

        WorkloadSummaryResponse body = controller.getMonthlyWorkload("trainer.username", 2026, 12).getBody();

        assertEquals(0, BigDecimal.ZERO.compareTo(body.years().getFirst().months().getFirst().trainingSummaryDurationHours()));
    }

    private MonthlySummary summary(Duration duration) {
        return new MonthlySummary("trainer.username", "First", "Last", true, YearMonth.of(2026, 11), duration);
    }
}
