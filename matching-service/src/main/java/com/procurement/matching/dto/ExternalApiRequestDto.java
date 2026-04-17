package com.procurement.matching.dto;

import java.math.BigDecimal;
import java.util.List;

public record ExternalApiRequestDto(
        Long requestId, String category, BigDecimal maxPrice, List<RequestSpecificationDto> specifications) {}
