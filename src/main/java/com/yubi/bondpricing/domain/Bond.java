package com.yubi.bondpricing.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record Bond(
        BigDecimal faceValue,
        BigDecimal couponRate,
        LocalDate issueDate,
        LocalDate maturityDate,
        CouponFrequency couponFrequency,
        DayCountConvention dayCountConvention,
        CouponConvention couponConvention
) {

    public Bond {
        Objects.requireNonNull(faceValue, "Face value cannot be null");
        Objects.requireNonNull(couponRate, "Coupon rate cannot be null");
        Objects.requireNonNull(issueDate, "Issue date cannot be null");
        Objects.requireNonNull(maturityDate, "Maturity date cannot be null");
        Objects.requireNonNull(couponFrequency, "Coupon frequency cannot be null");
        Objects.requireNonNull(dayCountConvention, "Day-count convention cannot be null");
        Objects.requireNonNull(couponConvention, "Coupon convention cannot be null");

        if (faceValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Face value must be greater than zero");
        }

        if (couponRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Coupon rate cannot be negative");
        }

        if (!issueDate.isBefore(maturityDate)) {
            throw new IllegalArgumentException("Issue date must be before maturity date");
        }
    }
}