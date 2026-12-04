package com.epam.workload.messaging;

import com.epam.workload.domain.WorkloadChange;
import com.epam.workload.service.TrainerWorkloadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class TrainerWorkloadListenerTest {

    private final TrainerWorkloadService service = mock(TrainerWorkloadService.class);
    private final LocalValidatorFactoryBean validator = validator();
    private final TrainerWorkloadListener listener = new TrainerWorkloadListener(
            new ObjectMapper().registerModule(new JavaTimeModule()), validator, service);

    @Test
    public void shouldApplyValidMessage() {
        listener.receive(json("ADD", "trainer.username"), "message-1", "2c28f849-ddb1-42b8-b470-aa5f49339ff9");
        ArgumentCaptor<WorkloadChange> change = ArgumentCaptor.forClass(WorkloadChange.class);
        verify(service).updateWorkload(change.capture());
        assertEquals(WorkloadChange.Action.ADD, change.getValue().action());
        assertEquals(Duration.ofMinutes(90), change.getValue().trainingDuration());
        assertEquals(LocalDate.of(2026, 11, 20), change.getValue().trainingDate());
        assertNull(MDC.get("transactionId"));
    }

    @Test
    public void shouldRejectInvalidMessage() {
        assertThrows(ConstraintViolationException.class, () -> listener.receive(json("DELETE", ""), "message-1", null));
        verify(service, never()).updateWorkload(any());
    }

    @Test
    public void shouldRejectInvalidJson() {
        assertThrows(IllegalArgumentException.class,
                () -> listener.receive("{", "message-1", "2c28f849-ddb1-42b8-b470-aa5f49339ff9"));
        assertNull(MDC.get("transactionId"));
        verify(service, never()).updateWorkload(any());
    }

    @Test
    public void shouldRejectInvalidTransactionId() {
        assertThrows(IllegalArgumentException.class,
                () -> listener.receive(json("ADD", "trainer.username"), "message-1", "bad-id"));
        assertNull(MDC.get("transactionId"));
        verify(service, never()).updateWorkload(any());
    }

    @Test
    public void shouldApplyRedeliveredMessageOnlyOnce() {
        listener.receive(json("ADD", "trainer.username"), "message-1", null);
        listener.receive(json("ADD", "trainer.username"), "message-1", null);
        verify(service, times(1)).updateWorkload(any());
    }

    @Test
    public void shouldApplyDifferentMessagesWithSameContent() {
        listener.receive(json("ADD", "trainer.username"), "message-1", null);
        listener.receive(json("ADD", "trainer.username"), "message-2", null);
        verify(service, times(2)).updateWorkload(any());
    }

    @Test
    public void shouldRetryIfServiceFailsBeforeCompletion() {
        doThrow(new IllegalStateException("temporary failure")).doNothing()
                .when(service).updateWorkload(any());
        assertThrows(IllegalStateException.class,
                () -> listener.receive(json("ADD", "trainer.username"), "message-1", null));
        listener.receive(json("ADD", "trainer.username"), "message-1", null);
        verify(service, times(2)).updateWorkload(any());
    }

    @Test
    public void shouldRejectMissingMessageId() {
        assertThrows(IllegalArgumentException.class, () -> listener.receive(json("ADD", "trainer.username"), "", null));
        verify(service, never()).updateWorkload(any());
    }

    @Test
    public void shouldApplyConcurrentDuplicatesOnlyOnce() throws Exception {
        var executor = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> results = new ArrayList<>();
        try {
            for (int i = 0; i < 8; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    listener.receive(json("ADD", "trainer.username"), "message-1", null);
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> result : results) {
                result.get(10, TimeUnit.SECONDS);
            }
            verify(service, times(1)).updateWorkload(any());
        } finally {
            executor.shutdownNow();
        }
    }

    private LocalValidatorFactoryBean validator() {
        LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
        bean.afterPropertiesSet();
        return bean;
    }

    private String json(String action, String username) {
        return """
                {
                  "trainerUsername": "%s",
                  "trainerFirstName": "First",
                  "trainerLastName": "Last",
                  "isActive": true,
                  "trainingDate": "2026-11-20",
                  "trainingDuration": "PT1H30M",
                  "actionType": "%s"
                }
                """.formatted(username, action);
    }
}
