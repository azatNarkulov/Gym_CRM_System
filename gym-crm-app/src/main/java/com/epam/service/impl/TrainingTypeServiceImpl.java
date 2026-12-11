package com.epam.service.impl;

import com.epam.domain.TrainingType;
import com.epam.domain.TrainingTypeName;
import com.epam.exception.TrainingTypeNotFoundException;
import com.epam.exception.ValidationException;
import com.epam.repository.TrainingTypeDao;
import com.epam.service.TrainingTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TrainingTypeServiceImpl implements TrainingTypeService {

    private static final Logger LOG = LoggerFactory.getLogger(TrainingTypeServiceImpl.class);

    private final TrainingTypeDao trainingTypeDao;

    public TrainingTypeServiceImpl(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    public List<TrainingType> getAll() {
        return trainingTypeDao.findAll();
    }

    @Override
    public TrainingType findByName(String name) {
        TrainingTypeName typeName = toTrainingTypeName(name);
        return trainingTypeDao.findByName(typeName)
                .orElseThrow(() -> new TrainingTypeNotFoundException("Training type with name " + typeName + " not found"));
    }

    private TrainingTypeName toTrainingTypeName(String name) {
        try {
            return TrainingTypeName.valueOf(name);
        } catch (IllegalArgumentException e) {
            LOG.error("Unknown training type: {}", name, e);
            throw new ValidationException("Unknown training type: " + name);
        }
    }
}
