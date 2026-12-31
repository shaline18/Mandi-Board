package com.example.mandi.service;

import com.example.mandi.model.MandiPrice;
import com.example.mandi.repository.MandiPriceRepository;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class PriceService {
    private final MandiPriceRepository prices;

    public PriceService(MandiPriceRepository prices) {
        this.prices = prices;
    }

    public Map<String, Object> summary(String crop) {
        LocalDate today = LocalDate.now();
        DoubleSummaryStatistics stats = prices
                .findByCropIgnoreCaseAndPriceDateBetween(crop, today.minusDays(6), today)
                .stream()
                .mapToDouble(MandiPrice::getPrice)
                .summaryStatistics();

        if (stats.getCount() == 0) {
            throw new NoSuchElementException("No prices in the last 7 days");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("crop", crop);
        result.put("average", stats.getAverage());
        result.put("highest", stats.getMax());
        result.put("lowest", stats.getMin());
        return result;
    }
}