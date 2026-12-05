
package com.yubi.bondpricing.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record BondPricingRequest(
        LocalDate settlementDate,
        BigDecimal marketYield
) {

    public BondPricingRequest {
        Objects.requireNonNull(settlementDate, "Settlement date cannot be null");
        Objects.requireNonNull(marketYield, "Market yield cannot be null");

        if (marketYield.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException(
                    "Market yield must be greater than -100%"
            );
        }
    }
}
