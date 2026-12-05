
package com.yubi.bondpricing.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DemandElasticityApiRequest(

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal referencePrice,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal proposedPrice,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal referenceDemand,

        @NotNull
        @DecimalMax("0.0")
        BigDecimal elasticity
) {
}
