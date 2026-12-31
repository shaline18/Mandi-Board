package com.example.mandi.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class MandiPrice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String crop;
    private String district;
    private double price;
    private LocalDate priceDate;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getCrop() {
		return crop;
	}
	public void setCrop(String crop) {
		this.crop = crop;
	}
	public String getDistrict() {
		return district;
	}
	public void setDistrict(String district) {
		this.district = district;
	}
	public double getPrice() {
		return price;
	}
	public void setPrice(double price) {
		this.price = price;
	}
	public LocalDate getPriceDate() {
		return priceDate;
	}
	public void setPriceDate(LocalDate priceDate) {
		this.priceDate = priceDate;
	}
    
}