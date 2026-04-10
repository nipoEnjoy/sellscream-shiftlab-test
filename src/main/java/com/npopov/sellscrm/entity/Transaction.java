package com.npopov.sellscrm.entity;

import com.npopov.sellscrm.enums.PaymentType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "transaction")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "sellerId",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_transaction_seller",
                    value = ConstraintMode.CONSTRAINT
            )
    )
    private Seller seller;

    @Column(nullable = false)
    private Long amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PaymentType paymentType;

    @Column(nullable = false)
    private LocalDateTime transactionDate;

    public Transaction(Long id, Seller seller, Long amount, PaymentType paymentType, LocalDateTime transactionDate) {
        this.id = id;
        this.seller = seller;
        this.amount = amount;
        this.paymentType = paymentType;
        this.transactionDate = transactionDate;
    }

    public Transaction(Seller seller, Long amount, PaymentType paymentType, LocalDateTime transactionDate) {
        this.seller = seller;
        this.amount = amount;
        this.paymentType = paymentType;
        this.transactionDate = transactionDate;
    }

    public Transaction() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSellerId() {
        return seller != null ? seller.getId() : null;
    }

    public Seller getSeller() {
        return seller;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", seller=" + seller +
                ", amount=" + amount +
                ", paymentType=" + paymentType +
                ", transactionDate=" + transactionDate +
                '}';
    }
}
