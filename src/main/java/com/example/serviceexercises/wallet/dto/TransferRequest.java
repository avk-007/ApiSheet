package com.example.serviceexercises.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransferRequest {
    @NotNull
    private Long fromWalletId;
    @NotNull
    private Long toWalletId;
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    public Long getFromWalletId() {
        return fromWalletId;
    }

    public void setFromWalletId(Long id) {
        this.fromWalletId = id;
    }

    public Long getToWalletId() {
        return toWalletId;
    }

    public void setToWalletId(Long id) {
        this.toWalletId = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal a) {
        this.amount = a;
    }
}
