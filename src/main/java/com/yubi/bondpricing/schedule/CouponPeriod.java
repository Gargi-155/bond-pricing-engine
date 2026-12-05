
package com.yubi.bondpricing.schedule;

import java.time.LocalDate;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

public record CouponPeriod(
        LocalDate accrualStartDate,
        LocalDate accrualEndDate,
        LocalDate paymentDate
) {

    public CouponPeriod {
        Objects.requireNonNull(accrualStartDate, "Accrual start date cannot be null");
        Objects.requireNonNull(accrualEndDate, "Accrual end date cannot be null");
        Objects.requireNonNull(paymentDate, "Payment date cannot be null");

        if (!accrualStartDate.isBefore(accrualEndDate)) {
            throw new IllegalArgumentException(
                    "Accrual start date must be before accrual end date"
            );
        }
    }
}
