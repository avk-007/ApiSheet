package com.example.serviceexercises.wallet;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Wallet entity - holds owner's balance.
 */
@Entity
@Table(name = "wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String owner;
    @Column(nullable = false)
    private BigDecimal balance;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void debit(java.math.BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
    }

    public void credit(java.math.BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }
}
