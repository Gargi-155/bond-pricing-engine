
package com.yubi.bondpricing.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BondPricingApiResponse(
        LocalDate settlementDate,
        BigDecimal dirtyPrice,
        BigDecimal accruedInterest,
        BigDecimal cleanPrice
) {
}
