package com.epam.component;

import com.epam.integration.workload.TrainerWorkloadJmsClient;
import io.cucumber.java.Before;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class ScenarioResetSteps {

    private static final String SEEDED_TABLE = "TRAINING_TYPES";

    private final JdbcTemplate jdbcTemplate;
    private final TrainerWorkloadJmsClient workloadJmsClient;

    public ScenarioResetSteps(JdbcTemplate jdbcTemplate, TrainerWorkloadJmsClient workloadJmsClient) {
        this.jdbcTemplate = jdbcTemplate;
        this.workloadJmsClient = workloadJmsClient;
    }

    @Before
    public void startFromCleanState() {
        Mockito.reset(workloadJmsClient);
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES "
                        + "WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_TYPE = 'BASE TABLE' AND TABLE_NAME <> ?",
                String.class, SEEDED_TABLE);
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY FALSE");
        tables.forEach(table -> jdbcTemplate.execute("DELETE FROM " + table));
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY TRUE");
    }
}
