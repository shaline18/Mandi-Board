package com.example.mandi.config;

import com.example.mandi.model.MandiPrice;
import com.example.mandi.repository.MandiPriceRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SampleDataLoader implements CommandLineRunner {
    private final MandiPriceRepository prices;

    public SampleDataLoader(MandiPriceRepository prices) {
        this.prices = prices;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();

        // skip if recent prices already exist
        if (!prices.findByCropIgnoreCaseAndPriceDateBetween(
                "Rice", today.minusDays(6), today).isEmpty()) {
            return;
        }

        String[] crops = {"Rice", "Wheat", "Maize", "Tomato", "Onion"};
        double[] basePrice = {2400, 2200, 2000, 1800, 1500};
        String[] districts = {"Koppal", "Raichur", "Ballari"};

        List<MandiPrice> rows = new ArrayList<>();
        for (int c = 0; c < crops.length; c++) {
            for (int d = 0; d < districts.length; d++) {
                for (int day = 0; day < 7; day++) {
                    MandiPrice p = new MandiPrice();
                    p.setCrop(crops[c]);
                    p.setDistrict(districts[d]);
                    p.setPrice(basePrice[c] + d * 40 + (day * 37) % 100);
                    p.setPriceDate(today.minusDays(day));
                    rows.add(p);
                }
            }
        }
        prices.saveAll(rows);
    }
}