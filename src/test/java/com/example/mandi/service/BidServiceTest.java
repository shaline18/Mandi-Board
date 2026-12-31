package com.example.mandi.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.mandi.exception.BidRejectedException;
import com.example.mandi.model.*;
import com.example.mandi.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BidServiceTest {

    @Mock BidRepository bids;
    @Mock ListingsRepository listings;
    @Mock BuyerRepository buyers;
    @Mock EntityManager entityManager;

    private BidService service;
    private Listings listing;
    private Buyer buyer;

    @BeforeEach
    void setUp() {
        service = new BidService(bids, listings, buyers, entityManager);

        Farmer farmer = new Farmer();
        farmer.setPhone("9000000001");

        listing = new Listings();
        listing.setId(1L);
        listing.setFarmer(farmer);
        listing.setClosed(false);

        buyer = new Buyer();
        buyer.setId(1L);
        buyer.setPhone("9000000002");
    }

    private void stubLookups() {
        when(listings.findById(1L)).thenReturn(Optional.of(listing));
        when(buyers.findById(1L)).thenReturn(Optional.of(buyer));
    }

    @Test
    void placeBid_onOpenListing_savesBid() {
        stubLookups();
        when(bids.save(any(Bid.class))).thenAnswer(inv -> inv.getArgument(0));

        Bid bid = service.placeBid(1L, 1L, 2400);

        assertEquals(2400, bid.getAmount());
        assertFalse(bid.isAccepted());
        verify(bids).save(any(Bid.class));
    }

    @Test
    void placeBid_onClosedListing_isRejected() {
        stubLookups();
        listing.setClosed(true);

        BidRejectedException e = assertThrows(BidRejectedException.class,
                () -> service.placeBid(1L, 1L, 2400));

        assertEquals("Listing is closed", e.getMessage());
        verify(bids, never()).save(any());
    }

    @Test
    void placeBid_byListingsOwnFarmer_isRejected() {
        stubLookups();
        buyer.setPhone("9000000001"); // same phone as the farmer

        BidRejectedException e = assertThrows(BidRejectedException.class,
                () -> service.placeBid(1L, 1L, 2400));

        assertEquals("Farmer cannot bid on own listing", e.getMessage());
        verify(bids, never()).save(any());
    }

    @Test
    void placeBid_withZeroAmount_isRejected() {
        stubLookups();

        assertThrows(BidRejectedException.class,
                () -> service.placeBid(1L, 1L, 0));
        verify(bids, never()).save(any());
    }

    @Test
    void acceptBid_marksBidAcceptedAndClosesListing() {
        Bid bid = new Bid();
        bid.setListing(listing);
        when(bids.findById(5L)).thenReturn(Optional.of(bid));

        Bid result = service.acceptBid(5L);

        assertTrue(result.isAccepted());
        assertTrue(listing.isClosed());
        verify(entityManager).refresh(listing, LockModeType.PESSIMISTIC_WRITE);
    }

    @Test
    void acceptBid_onAlreadyClosedListing_isRejected() {
        listing.setClosed(true);
        Bid bid = new Bid();
        bid.setListing(listing);
        when(bids.findById(5L)).thenReturn(Optional.of(bid));

        assertThrows(BidRejectedException.class, () -> service.acceptBid(5L));
        assertFalse(bid.isAccepted());
    }
}