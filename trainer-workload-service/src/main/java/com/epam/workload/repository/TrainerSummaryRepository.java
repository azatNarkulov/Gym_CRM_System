package com.epam.workload.repository;

import com.epam.workload.domain.TrainerSummary;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TrainerSummaryRepository extends MongoRepository<TrainerSummary, String> {

    Optional<TrainerSummary> findByUsername(String username);

    List<TrainerSummary> findByFirstNameAndLastName(String firstName, String lastName);
}
