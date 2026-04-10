package com.npopov.sellscrm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seller_name_history")
public class SellerNameHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "seller_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_seller_name_history_seller",
                    value = ConstraintMode.CONSTRAINT
            )
    )
    private Seller seller;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private LocalDateTime changeDate;

    @Column(nullable = false)
    private LocalDateTime validFrom;

    @Column
    private LocalDateTime validTo;

    public SellerNameHistory(Long id, Seller seller, String name, LocalDateTime changeDate, LocalDateTime validFrom, LocalDateTime validTo) {
        this.id = id;
        this.seller = seller;
        this.name = name;
        this.changeDate = changeDate;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public SellerNameHistory(Seller seller, String name, LocalDateTime changeDate, LocalDateTime validFrom, LocalDateTime validTo) {
        this.seller = seller;
        this.name = name;
        this.changeDate = changeDate;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public SellerNameHistory() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Seller getSeller() {
        return seller;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getChangeDate() {
        return changeDate;
    }

    public void setChangeDate(LocalDateTime changeDate) {
        this.changeDate = changeDate;
    }

    public LocalDateTime getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDateTime validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDateTime getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDateTime validTo) {
        this.validTo = validTo;
    }

    @Override
    public String toString() {
        return "SellerNameHistory{" +
                "id=" + id +
                ", seller=" + seller +
                ", name='" + name + '\'' +
                ", changeDate=" + changeDate +
                ", validFrom=" + validFrom +
                ", validTo=" + validTo +
                '}';
    }
}
