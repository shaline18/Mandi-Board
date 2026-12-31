package com.example.mandi.controller;

import com.example.mandi.exception.BidRejectedException;
import com.example.mandi.model.*;
import com.example.mandi.repository.*;
import com.example.mandi.service.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final ListingsRepository listings;
    private final BidService bidService;
    private final PriceService priceService;

    public ApiController(ListingsRepository listings, BidService bidService,
                         PriceService priceService) {
        this.listings = listings;
        this.bidService = bidService;
        this.priceService = priceService;
    }

    public record BidRequest(Long buyerId, double amount) {}

    @PostMapping("/listings")
    public Listings create(@RequestBody Listings listing) {
        listing.setId(null);
        listing.setClosed(false);
        return listings.save(listing);
    }

    @GetMapping("/listings")
    public List<Listings> search(@RequestParam String crop, @RequestParam String district) {
        return listings.findByCropIgnoreCaseAndDistrictIgnoreCase(crop, district);
    }

    @PostMapping("/listings/{id}/bids")
    public Bid placeBid(@PathVariable Long id, @RequestBody BidRequest request) {
        return bidService.placeBid(id, request.buyerId(), request.amount());
    }

    @PostMapping("/bids/{id}/accept")
    public Bid accept(@PathVariable Long id) {
        return bidService.acceptBid(id);
    }

    @GetMapping("/prices/{crop}/summary")
    public Map<String, Object> summary(@PathVariable String crop) {
        return priceService.summary(crop);
    }

    @ExceptionHandler(BidRejectedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> rejected(BidRejectedException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(NoSuchElementException e) {
        return Map.of("error", e.getMessage());
    }
}