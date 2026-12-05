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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BondPricingBehaviourTest {

    private static final BigDecimal PRICE_TOLERANCE =
            new BigDecimal("0.0000000001");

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
    void pricesBondAtParWhenCouponRateEqualsYield() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.06")
                )
        );

        assertClose(
                new BigDecimal("1000"),
                result.dirtyPrice(),
                PRICE_TOLERANCE
        );
    }

    @Test
    void bondPriceDecreasesAsMarketYieldIncreases() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        LocalDate settlementDate = LocalDate.of(2026, 1, 1);

        BigDecimal priceAtFourPercent = calculator.price(
                bond,
                new BondPricingRequest(
                        settlementDate,
                        new BigDecimal("0.04")
                )
        ).dirtyPrice();

        BigDecimal priceAtSixPercent = calculator.price(
                bond,
                new BondPricingRequest(
                        settlementDate,
                        new BigDecimal("0.06")
                )
        ).dirtyPrice();

        BigDecimal priceAtEightPercent = calculator.price(
                bond,
                new BondPricingRequest(
                        settlementDate,
                        new BigDecimal("0.08")
                )
        ).dirtyPrice();

        assertTrue(priceAtFourPercent.compareTo(priceAtSixPercent) > 0);
        assertTrue(priceAtSixPercent.compareTo(priceAtEightPercent) > 0);
    }

    @Test
    void accruedInterestIsZeroOnCouponDate() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("0.05")
                )
        );

        assertClose(
                BigDecimal.ZERO,
                result.accruedInterest(),
                PRICE_TOLERANCE
        );
    }

    @Test
    void dirtyPriceEqualsCleanPricePlusAccruedInterest() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        BondPrice result = calculator.price(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 4, 1),
                        new BigDecimal("0.05")
                )
        );

        BigDecimal reconstructedDirtyPrice = result.cleanPrice()
                .add(result.accruedInterest());

        assertClose(
                result.dirtyPrice(),
                reconstructedDirtyPrice,
                PRICE_TOLERANCE
        );
    }

    @Test
    void rejectsSettlementOnMaturityDate() {
        Bond bond = createBond(
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        BondPricingRequest request = new BondPricingRequest(
                LocalDate.of(2028, 1, 1),
                new BigDecimal("0.05")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.price(bond, request)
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
            BigDecimal actual,
            BigDecimal tolerance
    ) {
        BigDecimal difference = expected.subtract(actual).abs();

        assertTrue(
                difference.compareTo(tolerance) < 0,
                () -> "Expected " + expected
                        + " but got " + actual
                        + ". Difference: " + difference
        );
    }
}