package com.jpmc.midascore.entity;

import jakarta.persistence.*;

@Entity
public class TransactionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private UserRecord sender;

    @ManyToOne
    private UserRecord recipient;

    private float amount;

    // --- ADD THIS LINE HERE ---
    private float incentive;

    // 1. Mandatory no-argument constructor for JPA
    public TransactionRecord() {}

    // 2. The constructor now works because 'incentive' is declared above
    public TransactionRecord(UserRecord sender, UserRecord recipient, float amount, float incentive) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.incentive = incentive;
    }

    // Add your getters and setters for all fields below...
}