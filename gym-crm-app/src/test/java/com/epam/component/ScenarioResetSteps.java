package com.epam.component;

import com.epam.integration.workload.TrainerWorkloadJmsClient;
import io.cucumber.java.Before;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class ScenarioResetSteps {

    private static final String SEEDED_TABLE = "training_types";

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
                "SELECT table_name FROM information_schema.tables "
                        + "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' AND table_name <> ?",
                String.class, SEEDED_TABLE);
        jdbcTemplate.execute("TRUNCATE TABLE " + String.join(", ", tables) + " CASCADE");
    }
}
