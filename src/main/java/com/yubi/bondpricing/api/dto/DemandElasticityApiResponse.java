
package com.yubi.bondpricing.api.dto;

import java.math.BigDecimal;

public record DemandElasticityApiResponse(
        BigDecimal referenceDemand,
        BigDecimal estimatedDemand,
        BigDecimal percentageChange
) {
}
