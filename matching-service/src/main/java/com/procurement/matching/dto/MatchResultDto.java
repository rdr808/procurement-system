package com.procurement.matching.dto;

public record MatchResultDto(Long requestId, int matchesFound, String processedAt) {}
