package com.example.banking.dto;

import com.example.banking.model.BankUser;
import java.math.BigDecimal;

public class UserResponse {

    private Long userId;
    private String fullName;
    private String email;
    private BigDecimal balance;

    public UserResponse(BankUser user) {
        this.userId = user.getUserId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.balance = user.getBalance();
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}