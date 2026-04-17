package com.procurement.matching.repository;

import com.procurement.matching.entity.Offer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findAllByRequestId(Long requestId);

    void deleteByRequestId(Long requestId);
}
