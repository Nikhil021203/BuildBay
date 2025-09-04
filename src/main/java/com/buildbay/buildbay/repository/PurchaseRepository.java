package com.buildbay.buildbay.repository;

import com.buildbay.buildbay.model.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
}
