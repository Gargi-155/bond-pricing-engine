
package com.yubi.bondpricing.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BondRiskApiResponse(
        LocalDate settlementDate,
        BigDecimal dirtyPrice,
        BigDecimal macaulayDurationYears,
        BigDecimal modifiedDurationYears,
        BigDecimal dv01,
        BigDecimal convexity
) {
}
