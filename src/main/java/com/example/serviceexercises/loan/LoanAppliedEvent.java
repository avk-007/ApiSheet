package com.example.serviceexercises.loan;

public class LoanAppliedEvent {
    private final Long applicationId;

    public LoanAppliedEvent(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Long getApplicationId() {
        return applicationId;
    }
}
