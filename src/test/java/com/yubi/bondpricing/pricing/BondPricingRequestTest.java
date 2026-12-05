
package com.yubi.bondpricing.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BondPricingRequestTest {

    @Test
    void shouldRejectNullSettlementDate() {
        assertThrows(
                NullPointerException.class,
                () -> new BondPricingRequest(
                        null,
                        new BigDecimal("0.05")
                )
        );
    }

    @Test
    void shouldRejectNullMarketYield() {
        assertThrows(
                NullPointerException.class,
                () -> new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        null
                )
        );
    }

    @Test
    void shouldRejectMarketYieldOfNegativeOneHundredPercent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("-1.0")
                )
        );
    }

    @Test
    void shouldRejectMarketYieldBelowNegativeOneHundredPercent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("-1.01")
                )
        );
    }

    @Test
    void shouldAcceptMarketYieldJustAboveNegativeOneHundredPercent() {
        assertDoesNotThrow(
                () -> new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("-0.999")
                )
        );
    }

    @Test
    void shouldAcceptZeroMarketYield() {
        assertDoesNotThrow(
                () -> new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        BigDecimal.ZERO
                )
        );
    }
}
