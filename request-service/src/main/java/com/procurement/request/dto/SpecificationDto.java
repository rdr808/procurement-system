package com.procurement.request.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpecificationDto {

    @NotBlank(message = "Specification name is required")
    private String name;

    @NotBlank(message = "Specification operator is required")
    @Pattern(regexp = ">=|<=|=", message = "Specification operator must be one of: >=, <=, =")
    private String operator;

    @NotBlank(message = "Specification value is required")
    private String value;
}
