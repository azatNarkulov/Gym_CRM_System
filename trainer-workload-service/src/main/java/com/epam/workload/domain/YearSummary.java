package com.epam.workload.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class YearSummary {
    private int year;
    private List<MonthSummary> months = new ArrayList<>();

    public YearSummary(int year) {
        this.year = year;
    }

    Optional<MonthSummary> findMonth(int month) {
        return months.stream().filter(item -> item.getMonth() == month).findFirst();
    }

    void setMonthDuration(int month, long seconds) {
        findMonth(month).ifPresentOrElse(
                existing -> existing.setTrainingsSummaryDuration(seconds),
                () -> months.add(new MonthSummary(month, seconds)));
    }

    public int getYear() {
        return year;
    }

    public List<MonthSummary> getMonths() {
        return months;
    }
}
