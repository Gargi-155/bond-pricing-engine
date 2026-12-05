
package com.yubi.bondpricing.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record BondPrice(
        LocalDate settlementDate,
        BigDecimal dirtyPrice,
        BigDecimal accruedInterest,
        BigDecimal cleanPrice
) {

    public BondPrice {
        Objects.requireNonNull(settlementDate, "Settlement date cannot be null");
        Objects.requireNonNull(dirtyPrice, "Dirty price cannot be null");
        Objects.requireNonNull(accruedInterest, "Accrued interest cannot be null");
        Objects.requireNonNull(cleanPrice, "Clean price cannot be null");

        if (dirtyPrice.subtract(accruedInterest).compareTo(cleanPrice) != 0) {
            throw new IllegalArgumentException(
                    "Clean price must equal dirty price minus accrued interest"
            );
        }
    }
}
