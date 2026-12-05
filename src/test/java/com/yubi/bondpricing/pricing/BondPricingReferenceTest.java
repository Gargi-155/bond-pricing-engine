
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
import static org.junit.jupiter.api.Assertions.assertTrue;

class BondPricingReferenceTest {

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.000000000001");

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
    void matchesIndependentSemiannualCouponBondPrice() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.05")
                )
        );

        BigDecimal expected = new BigDecimal(
                "1018.809871040049034578649786730017152901466189"
        );

        assertClose(expected, result.dirtyPrice());
    }

    @Test
    void correctlyPricesZeroCouponBondWithNegativeYield() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("-0.02")
                )
        );

        BigDecimal expected = new BigDecimal(
                "1020.304050607080910111213141516171819202122232"
        );

        assertClose(expected, result.dirtyPrice());
    }

    @Test
    void calculatesExactAccruedInterestForRegularCouponPeriod() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 4, 1),
                        new BigDecimal("0.05")
                )
        );

        assertClose(
                new BigDecimal("15"),
                result.accruedInterest()
        );
    }

    @Test
    void matchesIndependentPriceForSettlementBetweenCouponDates() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 4, 1),
                        new BigDecimal("0.05")
                )
        );

        assertClose(
                new BigDecimal(
                        "1031.466379559633236870917707858284993864106670"
                ),
                result.dirtyPrice()
        );

        assertClose(
                new BigDecimal("15"),
                result.accruedInterest()
        );

        assertClose(
                new BigDecimal(
                        "1016.466379559633236870917707858284993864106670"
                ),
                result.cleanPrice()
        );
    }

    @Test
    void matchesIndependentLeapYearBondPrice() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_ACT_ISDA,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2024, 1, 1),
                        new BigDecimal("0.05")
                )
        );

        assertClose(
                new BigDecimal(
                        "1009.641070266222555994455024132328466340147508"
                ),
                result.dirtyPrice()
        );
    }

    @Test
    void matchesIndependentFinalShortStubBondPrice() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 10, 15),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 15),
                        new BigDecimal("0.05")
                )
        );

        assertClose(
                new BigDecimal(
                        "1016.643905317063606712470568283715437131052800"
                ),
                result.dirtyPrice()
        );
    }

    @Test
    void maintainsCleanPriceDirtyPriceAndAccruedInterestInvariant() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 4, 1),
                        new BigDecimal("0.05")
                )
        );

        BigDecimal reconstructedCleanPrice =
                result.dirtyPrice().subtract(result.accruedInterest());

        assertClose(
                reconstructedCleanPrice,
                result.cleanPrice()
        );
    }

    private void assertClose(
            BigDecimal expected,
            BigDecimal actual
    ) {
        BigDecimal difference = expected.subtract(actual).abs();

        assertTrue(
                difference.compareTo(TOLERANCE) < 0,
                () -> "Expected " + expected
                        + " but got " + actual
                        + ". Difference: " + difference
        );
    }
}
