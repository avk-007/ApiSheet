package com.example.serviceexercises.wallet.dto;

import java.math.BigDecimal;

public class TransferResponse {
    private String message;
    private BigDecimal fromBalance;
    private BigDecimal toBalance;

    public TransferResponse() {
    }

    public TransferResponse(String m, BigDecimal f, BigDecimal t) {
        this.message = m;
        this.fromBalance = f;
        this.toBalance = t;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String m) {
        this.message = m;
    }

    public BigDecimal getFromBalance() {
        return fromBalance;
    }

    public void setFromBalance(BigDecimal b) {
        this.fromBalance = b;
    }

    public BigDecimal getToBalance() {
        return toBalance;
    }

    public void setToBalance(BigDecimal b) {
        this.toBalance = b;
    }
}
