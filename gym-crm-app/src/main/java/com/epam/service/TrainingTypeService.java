package com.epam.service;

import com.epam.domain.TrainingType;

import java.util.List;

public interface TrainingTypeService {
    List<TrainingType> getAll();
    TrainingType findByName(String name);
}
