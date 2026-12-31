package com.example.mandi.repository;

import com.example.mandi.model.Listings;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(exported = false)
public interface ListingsRepository extends JpaRepository<Listings, Long> {
    List<Listings> findByCropIgnoreCaseAndDistrictIgnoreCase(String crop, String district);
}