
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

import static org.junit.jupiter.api.Assertions.*;

class YieldToMaturityCalculatorTest {

    private static final BigDecimal YIELD_TOLERANCE =
            new BigDecimal("0.0000000001");

    private BondPricingCalculator pricingCalculator;
    private YieldToMaturityCalculator yieldCalculator;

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

        pricingCalculator = new BondPricingCalculator(
                cashFlowGenerator,
                scheduleGenerator,
                dayCountCalculator
        );

        yieldCalculator = new YieldToMaturityCalculator(
                pricingCalculator
        );
    }

    @Test
    void calculatesYieldForZeroCouponBond() {
        Bond bond = createBond(
                BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1)
        );

        BigDecimal yield = yieldCalculator.calculate(
                bond,
                LocalDate.of(2026, 1, 1),
                new BigDecimal(
                        "951.8143961927424152290303390838786436645"
                )
        );

        assertClose(new BigDecimal("0.05"), yield);
    }

    @Test
    void calculatesNegativeYield() {
        Bond bond = createBond(
                BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1)
        );

        BigDecimal yield = yieldCalculator.calculate(
                bond,
                LocalDate.of(2026, 1, 1),
                new BigDecimal(
                        "1020.304050607080910111213141516171819202122232"
                )
        );

        assertClose(new BigDecimal("-0.02"), yield);
    }

    @Test
    void calculatesYieldForParBond() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        BigDecimal yield = yieldCalculator.calculate(
                bond,
                LocalDate.of(2026, 1, 1),
                new BigDecimal("1000")
        );

        assertClose(new BigDecimal("0.06"), yield);
    }

    @Test
    void calculatesYieldForPremiumBondUsingReferencePrice() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        BigDecimal yield = yieldCalculator.calculate(
                bond,
                LocalDate.of(2026, 1, 1),
                new BigDecimal(
                        "1038.077286986742892044153603122804481345"
                )
        );

        assertClose(new BigDecimal("0.04"), yield);
    }

    @Test
    void calculatesYieldForDiscountBondUsingReferencePrice() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        BigDecimal yield = yieldCalculator.calculate(
                bond,
                LocalDate.of(2026, 1, 1),
                new BigDecimal(
                        "963.701047757431462483806589405132873499"
                )
        );

        assertClose(new BigDecimal("0.08"), yield);
    }

    @Test
    void rejectsZeroOrNegativeTargetPrice() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        LocalDate settlementDate = LocalDate.of(2026, 1, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCalculator.calculate(
                        bond,
                        settlementDate,
                        BigDecimal.ZERO
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCalculator.calculate(
                        bond,
                        settlementDate,
                        new BigDecimal("-100")
                )
        );
    }

    @Test
    void rejectsTargetPriceBelowSupportedYieldRange() {
        Bond bond = createBond(
                BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCalculator.calculate(
                        bond,
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.001")
                )
        );
    }

    @Test
    void rejectsTargetPriceAboveSupportedYieldRange() {
        Bond bond = createBond(
                BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCalculator.calculate(
                        bond,
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("5000")
                )
        );
    }

    @Test
    void rejectsSettlementDateBeforeIssueDate() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCalculator.calculate(
                        bond,
                        LocalDate.of(2025, 12, 31),
                        new BigDecimal("1000")
                )
        );
    }

    @Test
    void rejectsSettlementDateOnMaturityDate() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCalculator.calculate(
                        bond,
                        LocalDate.of(2028, 1, 1),
                        new BigDecimal("1000")
                )
        );
    }

    private Bond createBond(
            BigDecimal couponRate,
            LocalDate issueDate,
            LocalDate maturityDate
    ) {
        return new Bond(
                new BigDecimal("1000"),
                couponRate,
                issueDate,
                maturityDate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );
    }

    private void assertClose(
            BigDecimal expected,
            BigDecimal actual
    ) {
        BigDecimal difference = expected.subtract(actual).abs();

        assertTrue(
                difference.compareTo(YIELD_TOLERANCE) < 0,
                () -> "Expected yield " + expected
                        + " but got " + actual
                        + ". Difference: " + difference
        );
    }
}
