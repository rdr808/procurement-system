package com.procurement.request.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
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
public class CreateRequestDto {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Category is required")
    private String category;

    @NotNull(message = "Max price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Max price must be greater than zero")
    private BigDecimal maxPrice;

    @Valid
    @NotNull(message = "Specifications are required")
    private List<SpecificationDto> specifications = new ArrayList<>();
}
