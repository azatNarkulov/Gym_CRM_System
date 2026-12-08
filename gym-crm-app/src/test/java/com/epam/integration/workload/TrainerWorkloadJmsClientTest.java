package com.epam.integration.workload;

import com.epam.dto.request.WorkloadAction;
import com.epam.dto.request.WorkloadUpdateRequest;
import com.epam.filter.TransactionIdFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.jms.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;

import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

public class TrainerWorkloadJmsClientTest {

    private final JmsTemplate jmsTemplate = mock(JmsTemplate.class);
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final TrainerWorkloadJmsClient client =
            new TrainerWorkloadJmsClient(jmsTemplate, objectMapper, "trainer.workload");

    @AfterEach
    public void clearMdc() {
        MDC.clear();
    }

    @Test
    public void shouldSendJsonAndTransactionId() throws Exception {
        MDC.put(TransactionIdFilter.MDC_KEY, "transaction-123");
        client.updateWorkload(request());

        ArgumentCaptor<Object> body = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<MessagePostProcessor> processor = ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(jmsTemplate).convertAndSend(eq("trainer.workload"), body.capture(), processor.capture());
        var json = objectMapper.readTree((String) body.getValue());
        assertEquals("ADD", json.get("actionType").asText());
        assertEquals("PT1H30M", json.get("trainingDuration").asText());
        assertEquals("2026-11-20", json.get("trainingDate").asText());
        Message message = mock(Message.class);
        processor.getValue().postProcessMessage(message);
        verify(message).setStringProperty("JMSXGroupID", "trainer.username");
        verify(message).setStringProperty("transactionId", "transaction-123");
    }

    @Test
    public void shouldLogBrokerFailureAndNotPropagateIt() {
        doThrow(new JmsException("broker unavailable") {})
                .when(jmsTemplate).convertAndSend(eq("trainer.workload"), any(), any(MessagePostProcessor.class));
        assertDoesNotThrow(() -> client.updateWorkload(request()));
    }

    @Test
    public void shouldLogSerializationFailureAndNotPropagateIt() {
        var clientWithoutDateSupport =
                new TrainerWorkloadJmsClient(jmsTemplate, new ObjectMapper(), "trainer.workload");
        assertDoesNotThrow(() -> clientWithoutDateSupport.updateWorkload(request()));
        verifyNoInteractions(jmsTemplate);
    }

    private WorkloadUpdateRequest request() {
        return new WorkloadUpdateRequest("trainer.username", "First", "Last", true,
                LocalDate.of(2026, 11, 20), Duration.ofMinutes(90), WorkloadAction.ADD);
    }
}
