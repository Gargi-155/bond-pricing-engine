
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.cashflow.CashFlowGenerator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import com.yubi.bondpricing.schedule.CouponScheduleGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BondPricingCalculatorTest {

    private BondPricingCalculator calculator;

    @BeforeEach
    void setUp() {
        CouponScheduleGenerator scheduleGenerator =
                new CouponScheduleGenerator();

        DayCountCalculator dayCountCalculator =
                new DayCountCalculator();

        CashFlowGenerator cashFlowGenerator =
                new CashFlowGenerator(
                        scheduleGenerator,
                        dayCountCalculator
                );

        calculator = new BondPricingCalculator(
                cashFlowGenerator,
                scheduleGenerator,
                dayCountCalculator
        );
    }

    @Test
    void shouldCalculatePriceAtIssueDate() {
        Bond bond = createSemiannualBond();

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.05")
                )
        );

        assertTrue(result.dirtyPrice().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(
                0,
                result.accruedInterest().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldCalculateZeroAccruedInterestOnCouponDate() {
        Bond bond = createSemiannualBond();

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("0.05")
                )
        );

        assertEquals(
                0,
                result.accruedInterest().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldCalculateAccruedInterestBeforeCouponDate() {
        Bond bond = createSemiannualBond();

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 4, 1),
                        new BigDecimal("0.05")
                )
        );

        assertTrue(
                result.accruedInterest().compareTo(BigDecimal.ZERO) > 0
        );

        assertEquals(
                0,
                result.accruedInterest().compareTo(new BigDecimal("15"))
        );
    }

    @Test
    void shouldCalculateZeroAccruedInterestForZeroCouponBond() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 4, 1),
                        new BigDecimal("0.05")
                )
        );

        assertEquals(
                0,
                result.accruedInterest().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldMaintainCleanDirtyPriceInvariant() {
        Bond bond = createSemiannualBond();

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 4, 1),
                        new BigDecimal("0.05")
                )
        );

        BigDecimal expectedCleanPrice =
                result.dirtyPrice().subtract(result.accruedInterest());

        assertEquals(
                0,
                expectedCleanPrice.compareTo(result.cleanPrice())
        );
    }

    @Test
    void shouldRejectSettlementBeforeIssueDate() {
        Bond bond = createSemiannualBond();

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.price(
                        bond,
                        new BondPricingRequest(
                                LocalDate.of(2025, 12, 31),
                                new BigDecimal("0.05")
                        )
                )
        );
    }

    @Test
    void shouldRejectSettlementOnMaturityDate() {
        Bond bond = createSemiannualBond();

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.price(
                        bond,
                        new BondPricingRequest(
                                LocalDate.of(2028, 1, 1),
                                new BigDecimal("0.05")
                        )
                )
        );
    }

    @Test
    void shouldRejectNullBond() {
        assertThrows(
                NullPointerException.class,
                () -> calculator.price(
                        null,
                        new BondPricingRequest(
                                LocalDate.of(2026, 1, 1),
                                new BigDecimal("0.05")
                        )
                )
        );
    }

    @Test
    void shouldRejectNullPricingRequest() {
        assertThrows(
                NullPointerException.class,
                () -> calculator.price(
                        createSemiannualBond(),
                        null
                )
        );
    }

    private Bond createSemiannualBond() {
        return new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );
    }
}
