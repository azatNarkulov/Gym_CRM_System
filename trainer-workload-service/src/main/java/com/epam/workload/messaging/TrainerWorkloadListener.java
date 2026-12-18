package com.epam.workload.messaging;

import com.epam.workload.domain.WorkloadChange;
import com.epam.workload.dto.request.WorkloadUpdateRequest;
import com.epam.workload.filter.WorkloadTransactionIdFilter;
import com.epam.workload.service.TrainerWorkloadService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.support.JmsHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class TrainerWorkloadListener {

    private static final Logger LOG = LoggerFactory.getLogger(TrainerWorkloadListener.class);
    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final TrainerWorkloadService service;
    private final ConcurrentMap<String, Boolean> processedMessages = new ConcurrentHashMap<>();

    public TrainerWorkloadListener(ObjectMapper objectMapper, Validator validator, TrainerWorkloadService service) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.service = service;
    }

    @JmsListener(destination = "${trainer.workload.queue}",
            containerFactory = "workloadListenerContainerFactory")
    public void receive(String json, @Header(JmsHeaders.MESSAGE_ID) String messageId,
            @Header(value = "transactionId", required = false) String transactionId) {
        if (messageId == null || messageId.isBlank()) {
            throw new IllegalArgumentException("Workload message ID is required");
        }
        if (transactionId != null) {
            MDC.put(WorkloadTransactionIdFilter.MDC_KEY, UUID.fromString(transactionId).toString());
        }
        try {
            LOG.info("Received workload message: messageId={}", messageId);
            WorkloadUpdateRequest request = objectMapper.readValue(json, WorkloadUpdateRequest.class);
            var violations = validator.validate(request);
            if (!violations.isEmpty()) {
                throw new ConstraintViolationException(violations);
            }
            WorkloadChange.Action action = switch (request.actionType()) {
                case ADD -> WorkloadChange.Action.ADD;
                case DELETE -> WorkloadChange.Action.DELETE;
            };
            AtomicBoolean applied = new AtomicBoolean(false);
            processedMessages.computeIfAbsent(messageId, id -> {
                service.updateWorkload(new WorkloadChange(request.trainerUsername(), request.trainerFirstName(),
                        request.trainerLastName(), request.isActive(), request.trainingDate(),
                        request.trainingDuration(), action));
                applied.set(true);
                return Boolean.TRUE;
            });
            if (applied.get()) {
                LOG.info("Processed workload message: action={}", action);
            } else {
                LOG.info("Skipped already processed workload message");
            }
        } catch (JsonProcessingException e) {
            LOG.error("Invalid workload message JSON messageId={} transactionId={}", messageId, transactionId, e);
            throw new IllegalArgumentException("Invalid workload message JSON", e);
        } catch (RuntimeException e) {
            LOG.error("Failed to process workload message messageId={} transactionId={}", messageId, transactionId, e);
            throw e;
        } finally {
            MDC.remove(WorkloadTransactionIdFilter.MDC_KEY);
        }
    }
}
