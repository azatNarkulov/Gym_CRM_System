package com.epam.workload.domain;

public class MonthSummary {
    private int month;
    private long trainingsSummaryDuration;

    public MonthSummary(int month, long trainingsSummaryDuration) {
        this.month = month;
        this.trainingsSummaryDuration = trainingsSummaryDuration;
    }

    void setTrainingsSummaryDuration(long trainingsSummaryDuration) {
        this.trainingsSummaryDuration = trainingsSummaryDuration;
    }

    public int getMonth() {
        return month;
    }

    public long getTrainingsSummaryDuration() {
        return trainingsSummaryDuration;
    }
}
