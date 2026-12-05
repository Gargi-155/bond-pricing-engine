
package com.yubi.bondpricing.pricing;

import java.math.BigDecimal;
import java.util.Objects;

public record BondRiskMetrics(
        BigDecimal dirtyPrice,
        BigDecimal macaulayDurationYears,
        BigDecimal modifiedDurationYears,
        BigDecimal dv01,
        BigDecimal convexity
) {

    public BondRiskMetrics {
        Objects.requireNonNull(dirtyPrice, "Dirty price cannot be null");
        Objects.requireNonNull(
                macaulayDurationYears,
                "Macaulay duration cannot be null"
        );
        Objects.requireNonNull(
                modifiedDurationYears,
                "Modified duration cannot be null"
        );
        Objects.requireNonNull(dv01, "DV01 cannot be null");
        Objects.requireNonNull(convexity, "Convexity cannot be null");
    }
}
