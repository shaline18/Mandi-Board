package com.example.mandi.service;

import com.example.mandi.exception.BidRejectedException;
import com.example.mandi.model.*;
import com.example.mandi.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BidService {
    private final BidRepository bids;
    private final ListingsRepository listings;
    private final BuyerRepository buyers;
    private final EntityManager entityManager;

    public BidService(BidRepository bids, ListingsRepository listings,
                      BuyerRepository buyers, EntityManager entityManager) {
        this.bids = bids;
        this.listings = listings;
        this.buyers = buyers;
        this.entityManager = entityManager;
    }

    @Transactional
    public Bid placeBid(Long listingId, Long buyerId, double amount) {
        Listings listing = listings.findById(listingId)
                .orElseThrow(() -> new BidRejectedException("Listing not found"));
        Buyer buyer = buyers.findById(buyerId)
                .orElseThrow(() -> new BidRejectedException("Buyer not found"));

        if (listing.isClosed()) {
            throw new BidRejectedException("Listing is closed");
        }
        if (listing.getFarmer().getPhone().equals(buyer.getPhone())) {
            throw new BidRejectedException("Farmer cannot bid on own listing");
        }
        if (amount <= 0) {
            throw new BidRejectedException("Amount must be more than zero");
        }

        Bid bid = new Bid();
        bid.setListing(listing);
        bid.setBuyer(buyer);
        bid.setAmount(amount);
        return bids.save(bid);
    }

    @Transactional
    public Bid acceptBid(Long bidId) {
        Bid bid = bids.findById(bidId)
                .orElseThrow(() -> new BidRejectedException("Bid not found"));
        Listings listing = bid.getListing();
        // lock the row so two bids cannot be accepted together
        entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);

        if (listing.isClosed()) {
            throw new BidRejectedException("Listing is already closed");
        }
        bid.setAccepted(true);
        listing.setClosed(true);
        return bid;
    }
}