package com.npopov.sellscrm.repository;

import com.npopov.sellscrm.entity.Seller;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerRepository extends JpaRepository<Seller, Long> {
}
