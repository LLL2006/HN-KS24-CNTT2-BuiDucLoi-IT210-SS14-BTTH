package com.re.ss14btth;

import jakarta.persistence.*;

@Entity
@Table(name = "transaction_history")
public class TransactionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount;
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id")
    private Wallet wallet;

    public TransactionHistory() {}

    public TransactionHistory(Double amount, String description, Wallet wallet) {
        this.amount = amount;
        this.description = description;
        this.wallet = wallet;
    }
}
