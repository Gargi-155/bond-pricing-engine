
package com.yubi.bondpricing.demand;

import java.math.BigDecimal;
import java.util.Objects;

public record DemandElasticityRequest(
        BigDecimal referencePrice,
        BigDecimal proposedPrice,
        BigDecimal referenceDemand,
        BigDecimal elasticity
) {

    public DemandElasticityRequest {
        Objects.requireNonNull(referencePrice, "Reference price cannot be null");
        Objects.requireNonNull(proposedPrice, "Proposed price cannot be null");
        Objects.requireNonNull(referenceDemand, "Reference demand cannot be null");
        Objects.requireNonNull(elasticity, "Elasticity cannot be null");

        if (referencePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Reference price must be greater than zero"
            );
        }

        if (proposedPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Proposed price must be greater than zero"
            );
        }

        if (referenceDemand.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Reference demand must be greater than zero"
            );
        }

        if (elasticity.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException(
                    "Elasticity cannot be positive in this demand model"
            );
        }
    }
}
