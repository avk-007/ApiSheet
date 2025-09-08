package com.example.serviceexercises.loan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class LoanRequest {
    @NotNull
    private Long userId;
    @Min(18)
    private int age;
    @NotNull
    private BigDecimal salary;
    @NotNull
    private BigDecimal amount;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long u) {
        this.userId = u;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int a) {
        this.age = a;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal s) {
        this.salary = s;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal a) {
        this.amount = a;
    }
}
