package com.epam.workload.component;

import com.epam.workload.domain.TrainerSummary;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class InMemoryTrainerStorage {

    private final Map<String, TrainerSummary> trainersByUsername = new HashMap<>();

    Optional<TrainerSummary> findByUsername(String username) {
        return Optional.ofNullable(trainersByUsername.get(username));
    }

    TrainerSummary save(TrainerSummary trainer) {
        trainersByUsername.put(trainer.getUsername(), trainer);
        return trainer;
    }
}
