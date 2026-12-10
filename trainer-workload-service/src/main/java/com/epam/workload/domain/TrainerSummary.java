package com.epam.workload.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Document(collection = "trainer_summaries")
@CompoundIndex(name = "first_name_last_name_idx", def = "{'firstName': 1, 'lastName': 1}")
public class TrainerSummary {
    @Id
    private String id;
    @Indexed(unique = true)
    private String username;
    private String firstName;
    private String lastName;
    private boolean status;
    @Version
    private Long version;
    private List<YearSummary> years = new ArrayList<>();

    public TrainerSummary(String username, String firstName, String lastName, boolean status) {
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
    }

    public void updateProfile(String firstName, String lastName, boolean status) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
    }

    public long getDurationSeconds(YearMonth month) {
        return findMonth(month).map(MonthSummary::getTrainingsSummaryDuration).orElse(0L);
    }

    public void setDurationSeconds(YearMonth month, long seconds) {
        YearSummary year = years.stream().filter(item -> item.getYear() == month.getYear()).findFirst()
                .orElseGet(() -> {
                    YearSummary created = new YearSummary(month.getYear());
                    years.add(created);
                    return created;
                });
        year.setMonthDuration(month.getMonthValue(), seconds);
    }

    private Optional<MonthSummary> findMonth(YearMonth month) {
        return years.stream().filter(item -> item.getYear() == month.getYear()).findFirst()
                .flatMap(year -> year.findMonth(month.getMonthValue()));
    }

    public String getUsername() {
        return username;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public boolean isStatus() {
        return status;
    }

    public List<YearSummary> getYears() {
        return years;
    }
}
