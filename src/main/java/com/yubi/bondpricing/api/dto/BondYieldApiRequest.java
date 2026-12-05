package com.yubi.bondpricing.api.dto;

import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BondYieldApiRequest(

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal faceValue,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal couponRate,

        @NotNull
        LocalDate issueDate,

        @NotNull
        LocalDate maturityDate,

        @NotNull
        CouponFrequency couponFrequency,

        @NotNull
        DayCountConvention dayCountConvention,

        @NotNull
        CouponConvention couponConvention,

        @NotNull
        LocalDate settlementDate,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal targetDirtyPrice
) {
}