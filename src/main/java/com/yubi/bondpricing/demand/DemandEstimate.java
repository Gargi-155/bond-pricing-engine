
package com.yubi.bondpricing.demand;

import java.math.BigDecimal;
import java.util.Objects;

public record DemandEstimate(
        BigDecimal referenceDemand,
        BigDecimal estimatedDemand,
        BigDecimal percentageChange
) {

    public DemandEstimate {
        Objects.requireNonNull(
                referenceDemand,
                "Reference demand cannot be null"
        );
        Objects.requireNonNull(
                estimatedDemand,
                "Estimated demand cannot be null"
        );
        Objects.requireNonNull(
                percentageChange,
                "Percentage change cannot be null"
        );
    }
}
