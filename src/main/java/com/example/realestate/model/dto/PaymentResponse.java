package com.example.realestate.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentResponse {
    private Long id;
    private BigDecimal amount;
    private LocalDate dueDate;
    private LocalDate paymentDate;
    private String status;
    private Long leaseId; // Только ID lease для избежания циклических ссылок

    public PaymentResponse() {}

    public PaymentResponse(Long id, BigDecimal amount, LocalDate dueDate,
                           LocalDate paymentDate, String status, Long leaseId) {
        this.id = id;
        this.amount = amount;
        this.dueDate = dueDate;
        this.paymentDate = paymentDate;
        this.status = status;
        this.leaseId = leaseId;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getLeaseId() { return leaseId; }
    public void setLeaseId(Long leaseId) { this.leaseId = leaseId; }
}