package com.procurement.matching.dto;

import java.math.BigDecimal;
import java.util.List;

public record ExternalOfferDto(
        String supplierName,
        String productName,
        String category,
        BigDecimal price,
        List<OfferSpecificationDto> specifications) {}
