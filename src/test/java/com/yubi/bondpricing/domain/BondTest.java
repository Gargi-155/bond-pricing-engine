package com.yubi.bondpricing.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BondTest {

    @Test
    void shouldCreateBondWithValidInputs() {
        Bond bond = createValidBond();

        assertEquals(new BigDecimal("1000"), bond.faceValue());
        assertEquals(new BigDecimal("0.06"), bond.couponRate());
        assertEquals(CouponFrequency.SEMIANNUAL, bond.couponFrequency());
        assertEquals(CouponConvention.FIXED_PERIODIC, bond.couponConvention());
    }

    @Test
    void shouldRejectNonPositiveFaceValue() {
        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        BigDecimal.ZERO,
                        new BigDecimal("0.06"),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2030, 1, 1),
                        CouponFrequency.SEMIANNUAL,
                        DayCountConvention.ACT_ACT_ISDA,
                        CouponConvention.FIXED_PERIODIC
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {
        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("1000"),
                        new BigDecimal("-0.01"),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2030, 1, 1),
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED,
                        CouponConvention.FIXED_PERIODIC
                )
        );
    }

    @Test
    void shouldRejectIssueDateAfterMaturityDate() {
        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("1000"),
                        new BigDecimal("0.06"),
                        LocalDate.of(2030, 1, 1),
                        LocalDate.of(2025, 1, 1),
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED,
                        CouponConvention.FIXED_PERIODIC
                )
        );
    }

    @Test
    void shouldRejectIssueDateEqualToMaturityDate() {
        LocalDate date = LocalDate.of(2025, 1, 1);

        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("1000"),
                        new BigDecimal("0.06"),
                        date,
                        date,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED,
                        CouponConvention.FIXED_PERIODIC
                )
        );
    }

    @Test
    void shouldRejectNullCouponConvention() {
        assertThrows(NullPointerException.class, () ->
                new Bond(
                        new BigDecimal("1000"),
                        new BigDecimal("0.06"),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2030, 1, 1),
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED,
                        null
                )
        );
    }

    private Bond createValidBond() {
        return new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2030, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_ACT_ISDA,
                CouponConvention.FIXED_PERIODIC
        );
    }
}