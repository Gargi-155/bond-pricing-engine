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

class BondRiskCalculatorTest {

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.00000000001");

    private BondPricingCalculator pricingCalculator;
    private BondRiskCalculator riskCalculator;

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

        riskCalculator = new BondRiskCalculator(
                pricingCalculator,
                cashFlowGenerator,
                dayCountCalculator
        );
    }

    @Test
    void calculatesRiskMetricsForOneYearZeroCouponBond() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                BigDecimal.ZERO,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        BondPricingRequest request = new BondPricingRequest(
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.05")
        );

        BondRiskMetrics result = riskCalculator.calculate(
                bond,
                request
        );

        assertClose(
                new BigDecimal(
                        "951.8143961927424152290303390838786436645"
                ),
                result.dirtyPrice()
        );

        assertClose(
                BigDecimal.ONE,
                result.macaulayDurationYears()
        );

        assertClose(
                new BigDecimal(
                        "0.9756097560975609756097560975609756097561"
                ),
                result.modifiedDurationYears()
        );

        assertClose(
                new BigDecimal(
                        "0.0928531469040390702222184217852861148195"
                ),
                result.dv01()
        );

        assertClose(
                new BigDecimal(
                        "1.4277215942891136228435455086258179654967"
                ),
                result.convexity()
        );
    }

    @Test
    void modifiedDurationIsLowerThanMacaulayDurationAtPositiveYield() {
        Bond bond = createCouponBond();

        BondRiskMetrics result = riskCalculator.calculate(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.05")
                )
        );

        assertTrue(
                result.modifiedDurationYears()
                        .compareTo(result.macaulayDurationYears()) < 0
        );
    }

    @Test
    void dv01IsPositiveForConventionalPositiveYieldBond() {
        Bond bond = createCouponBond();

        BondRiskMetrics result = riskCalculator.calculate(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.05")
                )
        );

        assertTrue(result.dv01().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void convexityIsPositiveForConventionalPositiveYieldBond() {
        Bond bond = createCouponBond();

        BondRiskMetrics result = riskCalculator.calculate(
                bond,
                new BondPricingRequest(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.05")
                )
        );

        assertTrue(result.convexity().compareTo(BigDecimal.ZERO) > 0);
    }

    private Bond createCouponBond() {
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