package com.procurement.request.repository;

import com.procurement.request.entity.Offer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findAllByRequestId(Long requestId);
}
