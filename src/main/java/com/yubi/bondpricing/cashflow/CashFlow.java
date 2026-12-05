
package com.yubi.bondpricing.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record CashFlow(
        LocalDate paymentDate,
        BigDecimal couponAmount,
        BigDecimal principalAmount
) {

    public CashFlow {
        Objects.requireNonNull(paymentDate, "Payment date cannot be null");
        Objects.requireNonNull(couponAmount, "Coupon amount cannot be null");
        Objects.requireNonNull(principalAmount, "Principal amount cannot be null");

        if (couponAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Coupon amount cannot be negative"
            );
        }

        if (principalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Principal amount cannot be negative"
            );
        }
    }

    public BigDecimal totalAmount() {
        return couponAmount.add(principalAmount);
    }
}
