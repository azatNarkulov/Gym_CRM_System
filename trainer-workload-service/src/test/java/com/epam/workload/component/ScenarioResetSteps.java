package com.epam.workload.component;

import com.epam.workload.repository.TrainerSummaryRepository;
import io.cucumber.java.Before;

public class ScenarioResetSteps {

    private final TrainerSummaryRepository repository;

    public ScenarioResetSteps(TrainerSummaryRepository repository) {
        this.repository = repository;
    }

    @Before
    public void deleteAllTrainerSummaries() {
        repository.deleteAll();
    }
}
