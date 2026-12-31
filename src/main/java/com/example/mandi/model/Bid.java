package com.example.mandi.model;

import jakarta.persistence.*;

@Entity
public class Bid {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Listings listing;
    @ManyToOne(optional = false)
    private Buyer buyer;
    private double amount;
    private boolean accepted;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Listings getListing() { return listing; }
    public void setListing(Listings listing) { this.listing = listing; }
    public Buyer getBuyer() { return buyer; }
    public void setBuyer(Buyer buyer) { this.buyer = buyer; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public boolean isAccepted() { return accepted; }
    public void setAccepted(boolean accepted) { this.accepted = accepted; }
}