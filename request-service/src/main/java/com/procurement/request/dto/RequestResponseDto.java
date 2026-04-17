package com.procurement.request.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestResponseDto {

    private Long id;
    private String title;
    private String category;
    private String status;
    private BigDecimal maxPrice;
    private LocalDateTime createdAt;
    private List<SpecificationDto> specifications = new ArrayList<>();
}
