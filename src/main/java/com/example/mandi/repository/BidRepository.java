package com.example.mandi.repository;

import com.example.mandi.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(exported = false)
public interface BidRepository extends JpaRepository<Bid, Long> {
}