package com.example.mandi.repository;

import com.example.mandi.model.MandiPrice;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MandiPriceRepository extends JpaRepository<MandiPrice, Long> {
    List<MandiPrice> findByCropIgnoreCaseAndPriceDateBetween(String crop, LocalDate from, LocalDate to);
}