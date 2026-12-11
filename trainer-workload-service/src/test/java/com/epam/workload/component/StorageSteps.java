package com.epam.workload.component;

import com.epam.workload.domain.TrainerSummary;
import com.epam.workload.repository.TrainerSummaryRepository;
import io.cucumber.java.Before;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class StorageSteps {

    private final TrainerSummaryRepository repository;
    private final InMemoryTrainerStorage storage = new InMemoryTrainerStorage();

    public StorageSteps(TrainerSummaryRepository repository) {
        this.repository = repository;
    }

    @Before
    public void connectRepositoryToStorage() {
        Mockito.reset(repository);
        when(repository.findByUsername(anyString()))
                .thenAnswer(invocation -> storage.findByUsername(invocation.getArgument(0)));
        when(repository.save(any(TrainerSummary.class)))
                .thenAnswer(invocation -> storage.save(invocation.getArgument(0)));
    }
}
