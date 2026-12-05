
package com.yubi.bondpricing.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BondYieldApiResponse(
        LocalDate settlementDate,
        BigDecimal targetDirtyPrice,
        BigDecimal yieldToMaturity
) {
}
