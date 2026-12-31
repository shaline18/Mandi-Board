package com.example.mandi.model;

import jakarta.persistence.*;

@Entity
public class Listings {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Farmer farmer;
    private String crop;
    private double quantity;
    private String district;
    private double askingPrice;
    private boolean closed;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Farmer getFarmer() { return farmer; }
    public void setFarmer(Farmer farmer) { this.farmer = farmer; }
    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public double getAskingPrice() { return askingPrice; }
    public void setAskingPrice(double askingPrice) { this.askingPrice = askingPrice; }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }
}