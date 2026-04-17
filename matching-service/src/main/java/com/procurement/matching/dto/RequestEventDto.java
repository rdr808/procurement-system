package com.procurement.matching.dto;

import java.math.BigDecimal;
import java.util.List;

public record RequestEventDto(
        Long requestId,
        String title,
        String category,
        BigDecimal maxPrice,
        List<RequestSpecificationDto> specifications) {}
